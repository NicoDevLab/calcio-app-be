package com.example.calcioappbe.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "SQUADRA")
public class Squadra {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "nome", nullable = false, unique = true)
    private String nome;

    @Column(name = "citta")
    private String citta;

    @Column(name = "punti")
    private Integer punti;

    @Column(name = "vittorie")
    private Integer vittorie;

    @Column(name = "pareggi")
    private Integer pareggi;

    @Column(name = "sconfitte")
    private Integer sconfitte;

    @Column(name = "gol_fatti")
    private Integer golFatti;

    @Column(name = "gol_subiti")
    private Integer golSubiti;

    public int partiteGiocate() {
        return valore(vittorie) + valore(pareggi) + valore(sconfitte);
    }

    public int differenzaReti() {
        return valore(golFatti) - valore(golSubiti);
    }

    private static int valore(Integer numero) {
        return numero != null ? numero : 0;
    }
}
