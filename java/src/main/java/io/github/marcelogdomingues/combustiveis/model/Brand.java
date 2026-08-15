package io.github.marcelogdomingues.combustiveis.model;

import com.fasterxml.jackson.annotation.JsonProperty;

/** A brand ({@code GetMarcas}). */
public class Brand {
    @JsonProperty("Descritivo") public String descritivo;
    @JsonProperty("Id") public int id;
}
