package io.github.marcelogdomingues.combustiveis.model;

import com.fasterxml.jackson.annotation.JsonProperty;

/** A fuel type ({@code GetTiposCombustiveis}). */
public class FuelType {
    @JsonProperty("Descritivo") public String descritivo;
    @JsonProperty("UnidadeMedida") public String unidadeMedida;
    @JsonProperty("fl_ViewWebSite") public Boolean flViewWebSite;
    @JsonProperty("fl_rodoviario") public Boolean flRodoviario;
    @JsonProperty("fl_ativo") public Boolean flAtivo;
    @JsonProperty("Id") public int id;
}
