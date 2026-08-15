package io.github.marcelogdomingues.combustiveis.model;

import com.fasterxml.jackson.annotation.JsonProperty;

/** A station-per-fuel row from {@code PesquisarPostos}. */
public class Station {
    @JsonProperty("Id") public long id;
    @JsonProperty("Nome") public String nome;
    @JsonProperty("TipoPosto") public String tipoPosto;
    @JsonProperty("Marca") public String marca;
    @JsonProperty("Combustivel") public String combustivel;
    /** Localized price string, e.g. "1,889 €". Use {@code Prices.parse(...)}. */
    @JsonProperty("Preco") public String preco;
    @JsonProperty("DataAtualizacao") public String dataAtualizacao;
    @JsonProperty("Quantidade") public Integer quantidade;
    @JsonProperty("Distrito") public String distrito;
    @JsonProperty("Municipio") public String municipio;
    @JsonProperty("Morada") public String morada;
    @JsonProperty("Localidade") public String localidade;
    @JsonProperty("CodPostal") public String codPostal;
    @JsonProperty("Latitude") public Double latitude;
    @JsonProperty("Longitude") public Double longitude;
}
