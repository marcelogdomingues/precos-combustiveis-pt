package io.github.marcelogdomingues.combustiveis.model;

import com.fasterxml.jackson.annotation.JsonProperty;

/** The full address block on a station detail. */
public class MoradaDetalhe {
    @JsonProperty("Distrito") public String distrito;
    @JsonProperty("Municipio") public String municipio;
    @JsonProperty("Morada") public String morada;
    @JsonProperty("Localidade") public String localidade;
    @JsonProperty("CodPostal") public String codPostal;
    @JsonProperty("Latitude") public Double latitude;
    @JsonProperty("Longitude") public Double longitude;
    @JsonProperty("Sentido") public String sentido;
}
