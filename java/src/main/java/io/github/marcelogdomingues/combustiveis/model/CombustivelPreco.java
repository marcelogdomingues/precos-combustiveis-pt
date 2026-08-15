package io.github.marcelogdomingues.combustiveis.model;

import com.fasterxml.jackson.annotation.JsonProperty;

/** A fuel + price line on a station detail. */
public class CombustivelPreco {
    @JsonProperty("TipoCombustivel") public String tipoCombustivel;
    /** Localized price string, e.g. "1,889 €/litro". Use {@code Prices.parse(...)}. */
    @JsonProperty("Preco") public String preco;
}
