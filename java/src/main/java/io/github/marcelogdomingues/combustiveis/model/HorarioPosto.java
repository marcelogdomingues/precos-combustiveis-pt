package io.github.marcelogdomingues.combustiveis.model;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Opening hours block. */
public class HorarioPosto {
    @JsonProperty("DiasUteis") public String diasUteis;
    @JsonProperty("Sabado") public String sabado;
    @JsonProperty("Domingo") public String domingo;
    @JsonProperty("Feriado") public String feriado;
}
