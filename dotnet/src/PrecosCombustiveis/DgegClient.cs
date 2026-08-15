using System.Text;
using System.Text.Json;
using PrecosCombustiveis.Models;

namespace PrecosCombustiveis;

/// <summary>Options for constructing a <see cref="DgegClient"/>.</summary>
public sealed class DgegClientOptions
{
    /// <summary>Override the API base URL. Defaults to production.</summary>
    public string BaseUrl { get; init; } = DgegClient.DefaultBaseUrl;

    public TimeSpan Timeout { get; init; } = TimeSpan.FromSeconds(15);

    /// <summary>Inject a custom <see cref="HttpClient"/> (e.g. for testing).</summary>
    public HttpClient? HttpClient { get; init; }
}

/// <summary>
/// Client for the DGEG "Preços dos Combustíveis" API (official Portuguese fuel prices).
/// </summary>
/// <remarks>
/// Unofficial and community-maintained — not affiliated with DGEG. The API is free
/// and public; commercial use is prohibited by DGEG's terms.
/// </remarks>
public sealed class DgegClient
{
    /// <summary>Default base URL of the DGEG fuel-prices API.</summary>
    public const string DefaultBaseUrl = "https://precoscombustiveis.dgeg.gov.pt/api/PrecoComb";

    private readonly string _baseUrl;
    private readonly HttpClient _http;
    private readonly JsonSerializerOptions _json;

    public DgegClient(DgegClientOptions? options = null)
    {
        options ??= new DgegClientOptions();
        _baseUrl = options.BaseUrl.TrimEnd('/');
        _http = options.HttpClient ?? new HttpClient();
        _http.Timeout = options.Timeout;
        _json = new JsonSerializerOptions { PropertyNameCaseInsensitive = true };
    }

    /// <summary>Search fuel stations (one row per fuel at each station).</summary>
    public Task<List<Station>> SearchStationsAsync(SearchStationsOptions? options = null, CancellationToken ct = default)
    {
        options ??= new SearchStationsOptions();
        var query = new Dictionary<string, string>
        {
            ["qtdPorPagina"] = options.PageSize.ToString(),
            ["pagina"] = options.Page.ToString(),
        };
        if (options.FuelTypeIds is { Count: > 0 }) query["idsTiposComb"] = string.Join(",", options.FuelTypeIds);
        if (options.DistrictId is { } d) query["idDistrito"] = d.ToString();
        if (options.MunicipalityIds is { Count: > 0 }) query["idsMunicipios"] = string.Join(",", options.MunicipalityIds);
        return GetAsync<List<Station>>("/PesquisarPostos", query, ct);
    }

    /// <summary>Fetch the full detail of one station (schedule, services, coordinates).</summary>
    public Task<StationDetail> StationDetailAsync(long id, CancellationToken ct = default)
        => GetAsync<StationDetail>("/GetDadosPosto", new Dictionary<string, string> { ["id"] = id.ToString() }, ct);

    /// <summary>List continental districts.</summary>
    public Task<List<District>> DistrictsAsync(CancellationToken ct = default)
        => GetAsync<List<District>>("/GetDistritos", null, ct);

    /// <summary>List the municipalities of a district.</summary>
    public Task<List<Municipality>> MunicipalitiesAsync(int districtId, CancellationToken ct = default)
        => GetAsync<List<Municipality>>("/GetMunicipios", new Dictionary<string, string> { ["idDistrito"] = districtId.ToString() }, ct);

    /// <summary>List fuel types (with their ids).</summary>
    public Task<List<FuelType>> FuelTypesAsync(CancellationToken ct = default)
        => GetAsync<List<FuelType>>("/GetTiposCombustiveis", null, ct);

    /// <summary>List brands.</summary>
    public Task<List<Brand>> BrandsAsync(CancellationToken ct = default)
        => GetAsync<List<Brand>>("/GetMarcas", null, ct);

    /// <summary>Perform a raw GET, unwrap the DGEG envelope and return <c>resultado</c>.</summary>
    public async Task<T> GetAsync<T>(string path, IDictionary<string, string>? query = null, CancellationToken ct = default)
    {
        string url = _baseUrl + (path.StartsWith('/') ? path : "/" + path) + QueryString(query);

        HttpResponseMessage response;
        try
        {
            using var request = new HttpRequestMessage(HttpMethod.Get, url);
            request.Headers.Add("Accept", "application/json");
            response = await _http.SendAsync(request, ct).ConfigureAwait(false);
        }
        catch (Exception e) when (e is not DgegException)
        {
            throw new DgegException($"DGEG request failed: GET {path} ({e.Message})", 0);
        }

        using (response)
        {
            int status = (int)response.StatusCode;
            string body = await response.Content.ReadAsStringAsync(ct).ConfigureAwait(false);
            if (!response.IsSuccessStatusCode)
            {
                throw new DgegException($"DGEG request failed: GET {path} -> {status}", status, body: body);
            }

            Envelope<T>? envelope;
            try
            {
                envelope = JsonSerializer.Deserialize<Envelope<T>>(body, _json);
            }
            catch (JsonException)
            {
                throw new DgegException("Failed to parse DGEG response", 0, body: body);
            }

            if (envelope is null) throw new DgegException("DGEG returned an empty body", 0, body: body);
            if (!envelope.Status)
            {
                throw new DgegException($"DGEG API error: {envelope.Mensagem}", 0, envelope.Mensagem, body);
            }
            return envelope.Resultado!;
        }
    }

    private static string QueryString(IDictionary<string, string>? query)
    {
        if (query is null || query.Count == 0) return "";
        var sb = new StringBuilder("?");
        bool first = true;
        foreach (var (k, v) in query)
        {
            if (!first) sb.Append('&');
            sb.Append(Uri.EscapeDataString(k)).Append('=').Append(Uri.EscapeDataString(v));
            first = false;
        }
        return sb.ToString();
    }
}
