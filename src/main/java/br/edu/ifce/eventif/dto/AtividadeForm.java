package br.edu.ifce.eventif.dto;

import br.edu.ifce.eventif.model.Atividade;
import br.edu.ifce.eventif.model.TipoAtividade;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

public class AtividadeForm {

    @NotBlank(message = "O título é obrigatório")
    private String titulo;

    @NotNull(message = "Selecione o tipo")
    private TipoAtividade tipo;

    @NotBlank(message = "O ministrante é obrigatório")
    private String ministrante;

    @NotNull(message = "O início é obrigatório")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime inicio;

    @NotNull(message = "O fim é obrigatório")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime fim;

    @NotNull(message = "A carga horária é obrigatória")
    @Positive(message = "A carga horária deve ser positiva")
    private Integer cargaHoraria;

    @NotNull(message = "O número de vagas é obrigatório")
    @Positive(message = "As vagas devem ser positivas")
    private Integer vagas;

    public static AtividadeForm de(Atividade atividade) {
        AtividadeForm form = new AtividadeForm();
        form.setTitulo(atividade.getTitulo());
        form.setTipo(atividade.getTipo());
        form.setMinistrante(atividade.getMinistrante());
        form.setInicio(atividade.getInicio());
        form.setFim(atividade.getFim());
        form.setCargaHoraria(atividade.getCargaHoraria());
        form.setVagas(atividade.getVagas());
        return form;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public TipoAtividade getTipo() {
        return tipo;
    }

    public void setTipo(TipoAtividade tipo) {
        this.tipo = tipo;
    }

    public String getMinistrante() {
        return ministrante;
    }

    public void setMinistrante(String ministrante) {
        this.ministrante = ministrante;
    }

    public LocalDateTime getInicio() {
        return inicio;
    }

    public void setInicio(LocalDateTime inicio) {
        this.inicio = inicio;
    }

    public LocalDateTime getFim() {
        return fim;
    }

    public void setFim(LocalDateTime fim) {
        this.fim = fim;
    }

    public Integer getCargaHoraria() {
        return cargaHoraria;
    }

    public void setCargaHoraria(Integer cargaHoraria) {
        this.cargaHoraria = cargaHoraria;
    }

    public Integer getVagas() {
        return vagas;
    }

    public void setVagas(Integer vagas) {
        this.vagas = vagas;
    }
}