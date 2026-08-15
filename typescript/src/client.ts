import { DgegError } from "./errors.js";
import type {
  Brand,
  District,
  Envelope,
  FuelType,
  Municipality,
  SearchStationsParams,
  Station,
  StationDetail,
} from "./types.js";

/** Default base URL of the DGEG fuel-prices API. */
export const DEFAULT_BASE_URL = "https://precoscombustiveis.dgeg.gov.pt/api/PrecoComb";

export interface DgegClientOptions {
  /** Override the API base URL. Defaults to production. */
  baseUrl?: string;
  /** Request timeout in milliseconds. Default 15000. */
  timeoutMs?: number;
  /** Inject a custom fetch (for testing). Defaults to global `fetch`. */
  fetch?: typeof fetch;
}

/**
 * Client for the DGEG "Preços dos Combustíveis" API (official Portuguese fuel prices).
 *
 * Unofficial and community-maintained — not affiliated with DGEG. The API is free
 * and public; commercial use is prohibited by DGEG's terms.
 *
 * @example
 * ```ts
 * const dgeg = new DgegClient();
 * const stations = await dgeg.searchStations({
 *   fuelTypeIds: [FuelTypeId.Gasolina95],
 *   districtId: 11, // Lisboa
 * });
 * ```
 */
export class DgegClient {
  private readonly baseUrl: string;
  private readonly timeoutMs: number;
  private readonly fetchImpl: typeof fetch;

  constructor(options: DgegClientOptions = {}) {
    this.baseUrl = (options.baseUrl ?? DEFAULT_BASE_URL).replace(/\/+$/, "");
    this.timeoutMs = options.timeoutMs ?? 15_000;
    this.fetchImpl = options.fetch ?? globalThis.fetch;

    if (!this.fetchImpl) {
      throw new Error(
        "No fetch implementation available. Use Node >=18 or pass `fetch` in options.",
      );
    }
  }

  /** Search fuel stations (one row per fuel at each station). */
  searchStations(params: SearchStationsParams = {}): Promise<Station[]> {
    const query: Record<string, string> = {
      qtdPorPagina: String(params.pageSize ?? 50),
      pagina: String(params.page ?? 1),
    };
    if (params.fuelTypeIds?.length) query.idsTiposComb = params.fuelTypeIds.join(",");
    if (params.districtId !== undefined) query.idDistrito = String(params.districtId);
    if (params.municipalityIds?.length) query.idsMunicipios = params.municipalityIds.join(",");
    return this.get<Station[]>("/PesquisarPostos", query);
  }

  /** Fetch the full detail of one station (schedule, services, coordinates). */
  stationDetail(id: number): Promise<StationDetail> {
    return this.get<StationDetail>("/GetDadosPosto", { id: String(id) });
  }

  /** List continental districts. */
  districts(): Promise<District[]> {
    return this.get<District[]>("/GetDistritos");
  }

  /** List the municipalities of a district. */
  municipalities(districtId: number): Promise<Municipality[]> {
    return this.get<Municipality[]>("/GetMunicipios", { idDistrito: String(districtId) });
  }

  /** List fuel types (with their ids). */
  fuelTypes(): Promise<FuelType[]> {
    return this.get<FuelType[]>("/GetTiposCombustiveis");
  }

  /** List brands. */
  brands(): Promise<Brand[]> {
    return this.get<Brand[]>("/GetMarcas");
  }

  /** Perform a raw GET, unwrap the DGEG envelope and return `resultado`. */
  async get<T>(path: string, query: Record<string, string> = {}): Promise<T> {
    const url = new URL(`${this.baseUrl}${path.startsWith("/") ? path : `/${path}`}`);
    for (const [k, v] of Object.entries(query)) url.searchParams.set(k, v);

    const controller = new AbortController();
    const timeout = setTimeout(() => controller.abort(), this.timeoutMs);

    let response: Response;
    try {
      response = await this.fetchImpl(url.toString(), {
        headers: { Accept: "application/json", "Content-Type": "application/json" },
        signal: controller.signal,
      });
    } catch (err) {
      throw new DgegError(`DGEG request failed: GET ${path} (${(err as Error).message})`, 0);
    } finally {
      clearTimeout(timeout);
    }

    const parsed = await this.parseBody(response);
    if (!response.ok) {
      throw new DgegError(`DGEG request failed: GET ${path} → ${response.status}`, response.status, parsed);
    }

    const envelope = parsed as Envelope<T>;
    if (envelope && typeof envelope === "object" && "status" in envelope) {
      if (!envelope.status) {
        throw new DgegError(
          `DGEG API error: ${envelope.mensagem ?? "unknown"}`,
          0,
          parsed,
          envelope.mensagem,
        );
      }
      return envelope.resultado;
    }
    // Fallback: return the raw body if it isn't the expected envelope.
    return parsed as T;
  }

  private async parseBody(response: Response): Promise<unknown> {
    const text = await response.text();
    if (!text) return null;
    try {
      return JSON.parse(text);
    } catch {
      return text;
    }
  }
}
