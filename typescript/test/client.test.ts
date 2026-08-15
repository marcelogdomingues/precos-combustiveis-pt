import { describe, it, expect, vi } from "vitest";
import { DgegClient } from "../src/client.js";
import { DgegError } from "../src/errors.js";
import { parsePrice, FuelTypeId } from "../src/types.js";

function envelope(resultado: unknown, status = true, mensagem = "sucesso"): Response {
  return new Response(JSON.stringify({ status, mensagem, resultado, token: null }), {
    status: 200,
    headers: { "Content-Type": "application/json" },
  });
}

describe("parsePrice", () => {
  it("parses localized price strings", () => {
    expect(parsePrice("1,889 €")).toBeCloseTo(1.889);
    expect(parsePrice("1,889 €/litro")).toBeCloseTo(1.889);
    expect(parsePrice("")).toBeNaN();
  });
});

describe("DgegClient", () => {
  it("searches stations and builds the query", async () => {
    const rows = [{ Id: 1, Nome: "PRIO Arroios", Marca: "PRIO", Combustivel: "Gasolina simples 95", Preco: "1,889 €", Distrito: "Lisboa", Municipio: "Lisboa", Latitude: 38.7, Longitude: -9.1 }];
    const fetchMock = vi.fn(async () => envelope(rows));
    const dgeg = new DgegClient({ fetch: fetchMock as unknown as typeof fetch });

    const res = await dgeg.searchStations({ fuelTypeIds: [FuelTypeId.Gasolina95], districtId: 11, pageSize: 10 });
    const url = fetchMock.mock.calls[0]![0] as string;
    expect(url).toContain("/PesquisarPostos?");
    expect(url).toContain("idsTiposComb=3201");
    expect(url).toContain("idDistrito=11");
    expect(url).toContain("qtdPorPagina=10");
    expect(res[0]?.Marca).toBe("PRIO");
    expect(parsePrice(res[0]!.Preco)).toBeCloseTo(1.889);
  });

  it("unwraps the envelope for districts", async () => {
    const fetchMock = vi.fn(async () => envelope([{ Descritivo: "Lisboa", Id: 11 }]));
    const dgeg = new DgegClient({ fetch: fetchMock as unknown as typeof fetch });

    const d = await dgeg.districts();
    expect(d).toEqual([{ Descritivo: "Lisboa", Id: 11 }]);
    expect(fetchMock.mock.calls[0]![0]).toContain("/GetDistritos");
  });

  it("fetches station detail by id", async () => {
    const detail = { Nome: "PRIO", Marca: "PRIO", TipoPosto: "Outro", Morada: { Latitude: 38.7, Longitude: -9.1 }, Combustiveis: [{ TipoCombustivel: "Gasolina simples 95", Preco: "1,889 €/litro" }], DataAtualizacao: "14-08-2026 00:20" };
    const fetchMock = vi.fn(async () => envelope(detail));
    const dgeg = new DgegClient({ fetch: fetchMock as unknown as typeof fetch });

    const res = await dgeg.stationDetail(93198);
    expect(fetchMock.mock.calls[0]![0]).toContain("/GetDadosPosto?id=93198");
    expect(res.Combustiveis[0]?.TipoCombustivel).toBe("Gasolina simples 95");
  });

  it("throws DgegError when the envelope status is false", async () => {
    const fetchMock = vi.fn(async () => envelope(null, false, "parâmetros inválidos"));
    const dgeg = new DgegClient({ fetch: fetchMock as unknown as typeof fetch });

    const err = await dgeg.districts().catch((e) => e);
    expect(err).toBeInstanceOf(DgegError);
    expect(err.apiMessage).toBe("parâmetros inválidos");
  });

  it("throws DgegError on HTTP error", async () => {
    const fetchMock = vi.fn(async () => new Response("nope", { status: 500 }));
    const dgeg = new DgegClient({ fetch: fetchMock as unknown as typeof fetch });

    await expect(dgeg.districts()).rejects.toMatchObject({ name: "DgegError", status: 500 });
  });
});
