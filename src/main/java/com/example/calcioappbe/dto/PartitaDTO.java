package com.example.calcioappbe.dto;

import lombok.Data;

@Data
public class PartitaDTO {

    private Integer id;
    private Integer giornata;
    private Integer squadraCasaId;
    private String squadraCasaNome;
    private Integer squadraTrasfertaId;
    private String squadraTrasfertaNome;
    private Integer golCasa;
    private Integer golTrasferta;
    private Boolean giocata;
    private String marcatori;
}
