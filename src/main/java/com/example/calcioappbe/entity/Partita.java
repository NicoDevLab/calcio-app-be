package com.example.calcioappbe.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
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
@Table(name = "PARTITA")
public class Partita {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "giornata", nullable = false)
    private Integer giornata;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "squadra_casa_id")
    private Squadra squadraCasa;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "squadra_trasferta_id")
    private Squadra squadraTrasferta;

    @Column(name = "gol_casa")
    private Integer golCasa;

    @Column(name = "gol_trasferta")
    private Integer golTrasferta;

    @Column(name = "giocata", nullable = false)
    @Builder.Default
    private Boolean giocata = false;

    /** Marcatori separati da virgola, es. "Rossi, Dipinto, Santos". */
    @Column(name = "marcatori", length = 500)
    private String marcatori;
}
