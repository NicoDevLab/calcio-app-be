package com.example.calcioappbe.service;

import com.example.calcioappbe.dto.PartitaDTO;
import com.example.calcioappbe.entity.Calciatore;
import com.example.calcioappbe.entity.Partita;
import com.example.calcioappbe.entity.Squadra;
import com.example.calcioappbe.repository.CalciatoreRepository;
import com.example.calcioappbe.repository.PartitaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Service
@RequiredArgsConstructor
@Transactional
public class PartitaService {

    private final PartitaRepository partitaRepository;
    private final CalciatoreRepository calciatoreRepository;

    @Transactional(readOnly = true)
    public List<PartitaDTO> getAll(Integer giornata) {
        List<Partita> partite = giornata == null
                ? partitaRepository.findAllByOrderByGiornataAscIdAsc()
                : partitaRepository.findByGiornataOrderByIdAsc(giornata);
        return partite.stream().map(this::toDTO).toList();
    }

    /**
     * Simula tutte le partite della prossima giornata non ancora giocata:
     * risultato in base alla forza delle rose, marcatori assegnati ai
     * giocatori (goal e presenze aggiornati). La classifica si ricalcola
     * da sola dai risultati.
     */
    public List<PartitaDTO> simulaProssimaGiornata() {
        Partita prima = partitaRepository.findFirstByGiocataFalseOrderByGiornataAscIdAsc()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.CONFLICT, "Campionato finito: nessuna giornata da giocare"));
        List<Partita> giornata = partitaRepository.findByGiornataOrderByIdAsc(prima.getGiornata());
        Random random = new Random();
        for (Partita partita : giornata) {
            if (!Boolean.TRUE.equals(partita.getGiocata())) {
                simula(partita, random);
            }
        }
        return partitaRepository.saveAll(giornata).stream().map(this::toDTO).toList();
    }

    public void simula(Partita partita, Random random) {
        List<Calciatore> rosaCasa = calciatoreRepository.findBySquadraId(partita.getSquadraCasa().getId());
        List<Calciatore> rosaTrasferta = calciatoreRepository.findBySquadraId(partita.getSquadraTrasferta().getId());
        double forzaCasa = forzaRosa(rosaCasa);
        double forzaTrasferta = forzaRosa(rosaTrasferta);
        int golCasa = golAttesi(1.45 + (forzaCasa - forzaTrasferta) * 0.09, random);
        int golTrasferta = golAttesi(1.15 + (forzaTrasferta - forzaCasa) * 0.09, random);
        partita.setGolCasa(golCasa);
        partita.setGolTrasferta(golTrasferta);
        partita.setGiocata(true);
        List<String> marcatori = new ArrayList<>();
        assegnaMarcatori(rosaCasa, golCasa, random, marcatori);
        assegnaMarcatori(rosaTrasferta, golTrasferta, random, marcatori);
        partita.setMarcatori(String.join(", ", marcatori));
        rosaCasa.forEach(c -> c.setPresenze(valore(c.getPresenze()) + 1));
        rosaTrasferta.forEach(c -> c.setPresenze(valore(c.getPresenze()) + 1));
        calciatoreRepository.saveAll(rosaCasa);
        calciatoreRepository.saveAll(rosaTrasferta);
    }

    /** Forza media della rosa: media degli overall dei giocatori. */
    static double forzaRosa(List<Calciatore> rosa) {
        if (rosa.isEmpty()) {
            return 70;
        }
        return rosa.stream().mapToDouble(PartitaService::overall).average().orElse(70);
    }

    static double overall(Calciatore calciatore) {
        if (calciatore.getAbilita() == null) {
            return 70;
        }
        var a = calciatore.getAbilita();
        int[] valori = {valore(a.getVelocita()), valore(a.getTiro()), valore(a.getPassaggio()),
                valore(a.getDribbling()), valore(a.getResistenza()), valore(a.getForza())};
        double somma = 0;
        int conteggio = 0;
        for (int v : valori) {
            if (v > 0) {
                somma += v;
                conteggio++;
            }
        }
        return conteggio == 0 ? 70 : somma / conteggio;
    }

    /** Campione Poisson (algoritmo di Knuth), massimo 6 gol. */
    static int golAttesi(double lambda, Random random) {
        double atteso = Math.max(0.15, Math.min(3.2, lambda));
        double limite = Math.exp(-atteso);
        int gol = 0;
        double prodotto = 1;
        do {
            gol++;
            prodotto *= random.nextDouble();
        } while (prodotto > limite && gol <= 6);
        return Math.min(6, gol - 1);
    }

    private void assegnaMarcatori(List<Calciatore> rosa, int gol, Random random,
                                  List<String> marcatori) {
        if (rosa.isEmpty()) {
            return;
        }
        for (int i = 0; i < gol; i++) {
            Calciatore marcatore = scegliMarcatore(rosa, random);
            marcatore.setGoal(valore(marcatore.getGoal()) + 1);
            marcatori.add(marcatore.getCognome());
        }
    }

    /** Gli attaccanti segnano piu spesso: peso per ruolo e abilita di tiro. */
    private Calciatore scegliMarcatore(List<Calciatore> rosa, Random random) {
        double totale = 0;
        double[] pesi = new double[rosa.size()];
        for (int i = 0; i < rosa.size(); i++) {
            Calciatore c = rosa.get(i);
            double pesoRuolo = switch (c.getRuolo() == null ? "" : c.getRuolo()) {
                case "Attaccante", "Centravanti" -> 10;
                case "Ala" -> 7;
                case "Centrocampista" -> 4;
                case "Terzino", "Difensore" -> 1.5;
                default -> 0.1;
            };
            int tiro = c.getAbilita() != null ? valore(c.getAbilita().getTiro()) : 50;
            pesi[i] = pesoRuolo * (0.5 + tiro / 100.0);
            totale += pesi[i];
        }
        double scelta = random.nextDouble() * totale;
        for (int i = 0; i < rosa.size(); i++) {
            scelta -= pesi[i];
            if (scelta <= 0) {
                return rosa.get(i);
            }
        }
        return rosa.get(rosa.size() - 1);
    }

    private PartitaDTO toDTO(Partita partita) {
        PartitaDTO dto = new PartitaDTO();
        dto.setId(partita.getId());
        dto.setGiornata(partita.getGiornata());
        dto.setSquadraCasaId(partita.getSquadraCasa().getId());
        dto.setSquadraCasaNome(partita.getSquadraCasa().getNome());
        dto.setSquadraTrasfertaId(partita.getSquadraTrasferta().getId());
        dto.setSquadraTrasfertaNome(partita.getSquadraTrasferta().getNome());
        dto.setGolCasa(partita.getGolCasa());
        dto.setGolTrasferta(partita.getGolTrasferta());
        dto.setGiocata(partita.getGiocata());
        dto.setMarcatori(partita.getMarcatori());
        return dto;
    }

    private static int valore(Integer numero) {
        return numero != null ? numero : 0;
    }
}
