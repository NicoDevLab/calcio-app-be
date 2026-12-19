package com.example.calcioappbe.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class CalciatoreDTO {

    private Integer id;

    private Integer squadraId;

    private String squadraNome;

    @NotBlank(message = "Il nome e obbligatorio")
    private String nome;

    @NotBlank(message = "Il cognome e obbligatorio")
    private String cognome;

    @NotBlank(message = "Il ruolo e obbligatorio")
    private String ruolo;

    @Min(1900) @Max(2100)
    private Integer annoNascita;

    private String nazionalita;

    @PositiveOrZero
    private BigDecimal stipendio;

    @PositiveOrZero
    private BigDecimal valoreMercato;

    @PositiveOrZero
    private Integer presenze;

    @PositiveOrZero
    private Integer goal;

    @PositiveOrZero
    private Integer assist;

    private LocalDate contrattoScadenza;

    private Boolean nazionale;

    private Boolean infortunato;

    @Valid
    private AbilitaDTO abilita;
}
