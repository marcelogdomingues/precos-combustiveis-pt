using System.Net;
using System.Text;
using PrecosCombustiveis;
using PrecosCombustiveis.Models;
using Xunit;

namespace PrecosCombustiveis.Tests;

public class DgegClientTests
{
    private sealed class StubHandler : HttpMessageHandler
    {
        private readonly Queue<(HttpStatusCode status, string body)> _responses = new();
        public Uri? LastUri { get; private set; }

        public StubHandler Enqueue(HttpStatusCode status, string body)
        {
            _responses.Enqueue((status, body));
            return this;
        }

        protected override Task<HttpResponseMessage> SendAsync(HttpRequestMessage request, CancellationToken ct)
        {
            LastUri = request.RequestUri;
            var (status, body) = _responses.Count > 0 ? _responses.Dequeue() : (HttpStatusCode.OK, "{}");
            return Task.FromResult(new HttpResponseMessage(status)
            {
                Content = new StringContent(body, Encoding.UTF8, "application/json"),
            });
        }
    }

    private static (DgegClient, StubHandler) Make()
    {
        var handler = new StubHandler();
        var client = new DgegClient(new DgegClientOptions
        {
            BaseUrl = "https://api.test/api/PrecoComb",
            HttpClient = new HttpClient(handler),
        });
        return (client, handler);
    }

    [Fact]
    public void ParsesPrice()
    {
        Assert.Equal(1.889, Prices.Parse("1,889 €"), 3);
        Assert.Equal(1.889, Prices.Parse("1,889 €/litro"), 3);
        Assert.True(double.IsNaN(Prices.Parse("")));
    }

    [Fact]
    public async Task SearchesStationsAndBuildsQuery()
    {
        var (dgeg, handler) = Make();
        handler.Enqueue(HttpStatusCode.OK,
            "{\"status\":true,\"mensagem\":\"sucesso\",\"token\":null,\"resultado\":"
            + "[{\"Id\":1,\"Nome\":\"PRIO Arroios\",\"Marca\":\"PRIO\",\"Combustivel\":\"Gasolina simples 95\",\"Preco\":\"1,889 \\u20ac\",\"Latitude\":38.7,\"Longitude\":-9.1}]}");

        var res = await dgeg.SearchStationsAsync(new SearchStationsOptions
        {
            FuelTypeIds = new[] { Prices.Gasolina95 },
            DistrictId = 11,
            PageSize = 10,
        });

        var q = handler.LastUri!.ToString();
        Assert.Contains("/PesquisarPostos?", q);
        Assert.Contains("idsTiposComb=3201", q);
        Assert.Contains("idDistrito=11", q);
        Assert.Contains("qtdPorPagina=10", q);
        Assert.Equal("PRIO", res[0].Marca);
        Assert.Equal(1.889, Prices.Parse(res[0].Preco), 3);
    }

    [Fact]
    public async Task UnwrapsEnvelopeForDistricts()
    {
        var (dgeg, handler) = Make();
        handler.Enqueue(HttpStatusCode.OK,
            "{\"status\":true,\"mensagem\":\"sucesso\",\"token\":null,\"resultado\":[{\"Descritivo\":\"Lisboa\",\"Id\":11}]}");

        var d = await dgeg.DistrictsAsync();
        Assert.Equal("Lisboa", d[0].Descritivo);
        Assert.Equal(11, d[0].Id);
    }

    [Fact]
    public async Task FetchesStationDetail()
    {
        var (dgeg, handler) = Make();
        handler.Enqueue(HttpStatusCode.OK,
            "{\"status\":true,\"mensagem\":\"sucesso\",\"token\":null,\"resultado\":"
            + "{\"Nome\":\"PRIO\",\"Marca\":\"PRIO\",\"TipoPosto\":\"Outro\",\"Morada\":{\"Latitude\":38.7,\"Longitude\":-9.1},"
            + "\"Combustiveis\":[{\"TipoCombustivel\":\"Gasolina simples 95\",\"Preco\":\"1,889 \\u20ac/litro\"}],\"DataAtualizacao\":\"14-08-2026 00:20\"}}");

        var res = await dgeg.StationDetailAsync(93198);
        Assert.Contains("/GetDadosPosto?id=93198", handler.LastUri!.ToString());
        Assert.Equal("Gasolina simples 95", res.Combustiveis[0].TipoCombustivel);
        Assert.Equal(38.7, res.Morada!.Latitude);
    }

    [Fact]
    public async Task ThrowsWhenStatusFalse()
    {
        var (dgeg, handler) = Make();
        handler.Enqueue(HttpStatusCode.OK, "{\"status\":false,\"mensagem\":\"par\\u00e2metros inv\\u00e1lidos\",\"token\":null,\"resultado\":null}");

        var err = await Assert.ThrowsAsync<DgegException>(() => dgeg.DistrictsAsync());
        Assert.Equal("parâmetros inválidos", err.ApiMessage);
    }

    [Fact]
    public async Task ThrowsOnHttpError()
    {
        var (dgeg, handler) = Make();
        handler.Enqueue(HttpStatusCode.InternalServerError, "nope");

        var err = await Assert.ThrowsAsync<DgegException>(() => dgeg.DistrictsAsync());
        Assert.Equal(500, err.Status);
    }
}
