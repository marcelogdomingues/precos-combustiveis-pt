/**
 * Type definitions for the DGEG "Preços dos Combustíveis" API.
 *
 * Field names mirror the upstream API exactly (Portuguese, PascalCase). Prices
 * arrive as localized strings (e.g. `"1,889 €"`) — use {@link parsePrice} to get
 * a number. Unofficial mapping.
 */

/** The envelope every DGEG endpoint wraps its payload in. */
export interface Envelope<T> {
  status: boolean;
  mensagem: string;
  resultado: T;
  token: string | null;
}

/** A station-per-fuel row from `PesquisarPostos` (one row per fuel at a station). */
export interface Station {
  Id: number;
  Nome: string;
  TipoPosto: string;
  Marca: string;
  Combustivel: string;
  /** Localized price string, e.g. `"1,889 €"`. See {@link parsePrice}. */
  Preco: string;
  DataAtualizacao: string;
  Quantidade?: number;
  Distrito: string;
  Municipio: string;
  Morada: string;
  /** Pipe-joined breadcrumb: `freguesia | ... | concelho`. */
  Localidade: string;
  CodPostal: string;
  Latitude: number;
  Longitude: number;
  [key: string]: unknown;
}

/** The full address block on a station detail. */
export interface MoradaDetalhe {
  Distrito?: string;
  Municipio?: string;
  Morada?: string;
  Localidade?: string;
  CodPostal?: string;
  Latitude?: number;
  Longitude?: number;
  Sentido?: string | null;
}

/** Opening hours block. */
export interface HorarioPosto {
  DiasUteis?: string;
  Sabado?: string;
  Domingo?: string;
  Feriado?: string;
}

/** A fuel + price line on a station detail. */
export interface CombustivelPreco {
  TipoCombustivel: string;
  /** Localized price string, e.g. `"1,889 €/litro"`. See {@link parsePrice}. */
  Preco: string;
}

/** Response of `GetDadosPosto` — a hydrated single station. */
export interface StationDetail {
  Nome: string;
  Marca: string;
  Utilizacao?: string | null;
  TipoPosto: string;
  Morada: MoradaDetalhe;
  HorarioPosto?: HorarioPosto;
  Combustiveis: CombustivelPreco[];
  Servicos?: unknown[];
  MeiosPagamento?: unknown[];
  OutrosServicos?: string;
  Observacoes?: string;
  DataAtualizacao: string;
  [key: string]: unknown;
}

/** A district (`GetDistritos`). */
export interface District {
  Descritivo: string;
  Id: number;
}

/** A municipality (`GetMunicipios`). */
export interface Municipality {
  Descritivo: string;
  IdDistrito: number;
  Distrito?: District;
  Id: number;
}

/** A fuel type (`GetTiposCombustiveis`). */
export interface FuelType {
  Descritivo: string;
  UnidadeMedida: string;
  fl_ViewWebSite?: boolean;
  fl_rodoviario?: boolean;
  fl_ativo?: boolean;
  BackGroundColor?: string | null;
  Id: number;
}

/** A brand (`GetMarcas`). */
export interface Brand {
  Descritivo: string;
  Id: number;
}

/** Parameters for {@link searchStations}. */
export interface SearchStationsParams {
  /** Fuel type ids (e.g. `3201` = Gasolina simples 95). */
  fuelTypeIds?: number[];
  /** District id (see {@link District}). */
  districtId?: number;
  /** Municipality ids. */
  municipalityIds?: number[];
  /** Page size. Default 50. */
  pageSize?: number;
  /** 1-based page number. Default 1. */
  page?: number;
}

/** Common fuel type ids, for convenience. */
export const FuelTypeId = {
  Gasolina95: 3201,
  Gasolina95Especial: 3205,
  Gasolina98: 3400,
  GasoleoSimples: 2101,
  GasoleoEspecial: 2105,
  GasoleoColorido: 2150,
} as const;

/**
 * Parse a DGEG localized price string into a number.
 *
 * @example
 * parsePrice("1,889 €")        // 1.889
 * parsePrice("1,889 €/litro")  // 1.889
 * @returns the price as a number, or `NaN` if it can't be parsed.
 */
export function parsePrice(price: string | null | undefined): number {
  if (!price) return NaN;
  const match = price.replace(/\s/g, "").match(/(\d+),(\d+)/);
  if (!match) return Number(price.replace(",", "."));
  return Number(`${match[1]}.${match[2]}`);
}
