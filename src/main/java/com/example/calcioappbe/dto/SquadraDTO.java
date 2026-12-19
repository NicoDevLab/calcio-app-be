package com.example.calcioappbe.dto;

import lombok.Data;

@Data
public class SquadraDTO {

    private Integer id;
    private Integer posizione;
    private String nome;
    private String citta;
    private String colore;
    private Integer punti;
    private Integer partiteGiocate;
    private Integer vittorie;
    private Integer pareggi;
    private Integer sconfitte;
    private Integer golFatti;
    private Integer golSubiti;
    private Integer differenzaReti;
    private long numeroCalciatori;
}
