using System.Text.Json.Serialization;

namespace PrecosCombustiveis.Models;

// Model keys are PascalCase (matched by default naming); the envelope keys are
// lowercase (matched via PropertyNameCaseInsensitive). Prices are localized
// strings (e.g. "1,889 €") — use Prices.Parse(...).

/// <summary>The envelope every DGEG endpoint wraps its payload in.</summary>
public class Envelope<T>
{
    public bool Status { get; set; }
    public string? Mensagem { get; set; }
    public T? Resultado { get; set; }
    public string? Token { get; set; }
}

/// <summary>A station-per-fuel row from <c>PesquisarPostos</c>.</summary>
public class Station
{
    public long Id { get; set; }
    public string? Nome { get; set; }
    public string? TipoPosto { get; set; }
    public string? Marca { get; set; }
    public string? Combustivel { get; set; }
    /// <summary>Localized price string, e.g. "1,889 €". Use <see cref="Prices.Parse"/>.</summary>
    public string? Preco { get; set; }
    public string? DataAtualizacao { get; set; }
    public int? Quantidade { get; set; }
    public string? Distrito { get; set; }
    public string? Municipio { get; set; }
    public string? Morada { get; set; }
    public string? Localidade { get; set; }
    public string? CodPostal { get; set; }
    public double? Latitude { get; set; }
    public double? Longitude { get; set; }
}

/// <summary>The full address block on a station detail.</summary>
public class MoradaDetalhe
{
    public string? Distrito { get; set; }
    public string? Municipio { get; set; }
    public string? Morada { get; set; }
    public string? Localidade { get; set; }
    public string? CodPostal { get; set; }
    public double? Latitude { get; set; }
    public double? Longitude { get; set; }
    public string? Sentido { get; set; }
}

/// <summary>Opening hours block.</summary>
public class HorarioPosto
{
    public string? DiasUteis { get; set; }
    public string? Sabado { get; set; }
    public string? Domingo { get; set; }
    public string? Feriado { get; set; }
}

/// <summary>A fuel + price line on a station detail.</summary>
public class CombustivelPreco
{
    public string? TipoCombustivel { get; set; }
    /// <summary>Localized price string, e.g. "1,889 €/litro". Use <see cref="Prices.Parse"/>.</summary>
    public string? Preco { get; set; }
}

/// <summary>Response of <c>GetDadosPosto</c> — a hydrated single station.</summary>
public class StationDetail
{
    public string? Nome { get; set; }
    public string? Marca { get; set; }
    public string? Utilizacao { get; set; }
    public string? TipoPosto { get; set; }
    public MoradaDetalhe? Morada { get; set; }
    public HorarioPosto? HorarioPosto { get; set; }
    public List<CombustivelPreco> Combustiveis { get; set; } = new();
    public string? OutrosServicos { get; set; }
    public string? Observacoes { get; set; }
    public string? DataAtualizacao { get; set; }
}

/// <summary>A district (<c>GetDistritos</c>).</summary>
public class District
{
    public string? Descritivo { get; set; }
    public int Id { get; set; }
}

/// <summary>A municipality (<c>GetMunicipios</c>).</summary>
public class Municipality
{
    public string? Descritivo { get; set; }
    public int IdDistrito { get; set; }
    public District? Distrito { get; set; }
    public int Id { get; set; }
}

/// <summary>A fuel type (<c>GetTiposCombustiveis</c>).</summary>
public class FuelType
{
    public string? Descritivo { get; set; }
    public string? UnidadeMedida { get; set; }
    [JsonPropertyName("fl_ViewWebSite")] public bool? FlViewWebSite { get; set; }
    [JsonPropertyName("fl_rodoviario")] public bool? FlRodoviario { get; set; }
    [JsonPropertyName("fl_ativo")] public bool? FlAtivo { get; set; }
    public int Id { get; set; }
}

/// <summary>A brand (<c>GetMarcas</c>).</summary>
public class Brand
{
    public string? Descritivo { get; set; }
    public int Id { get; set; }
}

/// <summary>Parameters for <c>DgegClient.SearchStationsAsync</c>.</summary>
public class SearchStationsOptions
{
    public IReadOnlyList<int>? FuelTypeIds { get; set; }
    public int? DistrictId { get; set; }
    public IReadOnlyList<int>? MunicipalityIds { get; set; }
    public int PageSize { get; set; } = 50;
    public int Page { get; set; } = 1;
}
