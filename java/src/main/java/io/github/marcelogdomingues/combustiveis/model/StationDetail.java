package io.github.marcelogdomingues.combustiveis.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/** Response of {@code GetDadosPosto} — a hydrated single station. */
public class StationDetail {
    @JsonProperty("Nome") public String nome;
    @JsonProperty("Marca") public String marca;
    @JsonProperty("Utilizacao") public String utilizacao;
    @JsonProperty("TipoPosto") public String tipoPosto;
    @JsonProperty("Morada") public MoradaDetalhe morada;
    @JsonProperty("HorarioPosto") public HorarioPosto horarioPosto;
    @JsonProperty("Combustiveis") public List<CombustivelPreco> combustiveis;
    @JsonProperty("OutrosServicos") public String outrosServicos;
    @JsonProperty("Observacoes") public String observacoes;
    @JsonProperty("DataAtualizacao") public String dataAtualizacao;
}
