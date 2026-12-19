package com.example.calcioappbe.entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "CALCIATORE")
public class Calciatore {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column
    private Integer id;

    @Column(name = "nome")
    private String nome;

    @Column(name = "cognome")
    private String cognome;

    @Column(name = "ruolo")
    private String ruolo;

    @JsonManagedReference
    @OneToOne(mappedBy = "calciatore", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private Abilita abilita;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "squadra_id")
    private Squadra squadra;

    @Column(name = "anno_nascita")
    private Integer annoNascita;

    @Column(name = "nazionalita")
    private String nazionalita;

    @Column(name = "stipendio", precision = 19, scale = 2)
    private BigDecimal stipendio; // in euro, annuale

    @Column(name = "valore_mercato", precision = 19, scale = 2)
    private BigDecimal valoreMercato; // in euro

    @Column(name = "presenze")
    private Integer presenze;

    @Column(name = "goal")
    private Integer goal;

    @Column(name = "assist")
    private Integer assist;

    @Column(name = "contratto_scadenza")
    private LocalDate contrattoScadenza;

    @Column(name = "nazionale")
    private Boolean nazionale; // true se gioca o è convocabile

    @Column(name = "infortunato")
    private Boolean infortunato; // true se indisponibile

}
