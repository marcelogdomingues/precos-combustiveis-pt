package io.github.marcelogdomingues.combustiveis.model;

import com.fasterxml.jackson.annotation.JsonProperty;

/** A district ({@code GetDistritos}). */
public class District {
    @JsonProperty("Descritivo") public String descritivo;
    @JsonProperty("Id") public int id;
}
