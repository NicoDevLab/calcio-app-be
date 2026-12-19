package com.example.calcioappbe.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

/**
 * Valori delle abilita su scala 0-100, come nei videogiochi di calcio.
 */
@Data
public class AbilitaDTO {

    @Min(0) @Max(100)
    private Integer passaggio;

    @Min(0) @Max(100)
    private Integer tiro;

    @Min(0) @Max(100)
    private Integer dribbling;

    @Min(0) @Max(100)
    private Integer controlloPalla;

    @Min(0) @Max(100)
    private Integer crossing;

    @Min(0) @Max(100)
    private Integer rigori;

    @Min(0) @Max(100)
    private Integer calciPiazzati;

    @Min(0) @Max(100)
    private Integer velocita;

    @Min(0) @Max(100)
    private Integer accelerazione;

    @Min(0) @Max(100)
    private Integer resistenza;

    @Min(0) @Max(100)
    private Integer forza;

    @Min(0) @Max(100)
    private Integer elevazione;

    @Min(0) @Max(100)
    private Integer agilita;

    @Min(0) @Max(100)
    private Integer contrasto;

    @Min(0) @Max(100)
    private Integer intercetti;

    @Min(0) @Max(100)
    private Integer posizionamentoDifensivo;

    @Min(0) @Max(100)
    private Integer marcatura;

    @Min(0) @Max(100)
    private Integer visioneDiGioco;

    @Min(0) @Max(100)
    private Integer concentrazione;

    @Min(0) @Max(100)
    private Integer leadership;

    @Min(0) @Max(100)
    private Integer aggressivita;

    @Min(0) @Max(100)
    private Integer carisma;

    @Min(0) @Max(100)
    private Integer coraggio;

    @Min(0) @Max(100)
    private Integer tuffi;

    @Min(0) @Max(100)
    private Integer presa;

    @Min(0) @Max(100)
    private Integer riflessi;

    @Min(0) @Max(100)
    private Integer rinvio;

    @Min(0) @Max(100)
    private Integer posizionamentoPortiere;
}
