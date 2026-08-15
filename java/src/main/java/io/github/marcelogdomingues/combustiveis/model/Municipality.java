package io.github.marcelogdomingues.combustiveis.model;

import com.fasterxml.jackson.annotation.JsonProperty;

/** A municipality ({@code GetMunicipios}). */
public class Municipality {
    @JsonProperty("Descritivo") public String descritivo;
    @JsonProperty("IdDistrito") public int idDistrito;
    @JsonProperty("Distrito") public District distrito;
    @JsonProperty("Id") public int id;
}
