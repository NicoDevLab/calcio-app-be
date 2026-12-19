package com.example.calcioappbe.service;

import com.example.calcioappbe.dto.SquadraDTO;
import com.example.calcioappbe.entity.Partita;
import com.example.calcioappbe.entity.Squadra;
import com.example.calcioappbe.repository.CalciatoreRepository;
import com.example.calcioappbe.repository.PartitaRepository;
import com.example.calcioappbe.repository.SquadraRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SquadraService {

    private final SquadraRepository squadraRepository;
    private final CalciatoreRepository calciatoreRepository;
    private final PartitaRepository partitaRepository;

    /** Classifica calcolata dai risultati: punti, differenza reti, gol fatti. */
    public List<SquadraDTO> getClassifica() {
        Map<Integer, Statistiche> statistiche = calcolaStatistiche();
        List<SquadraDTO> classifica = new ArrayList<>();
        for (Squadra squadra : squadraRepository.findAll()) {
            classifica.add(toDTO(squadra, statistiche.getOrDefault(squadra.getId(), new Statistiche())));
        }
        classifica.sort(Comparator
                .comparingInt((SquadraDTO s) -> valore(s.getPunti())).reversed()
                .thenComparing(Comparator.comparingInt((SquadraDTO s) -> valore(s.getDifferenzaReti())).reversed())
                .thenComparing(Comparator.comparingInt((SquadraDTO s) -> valore(s.getGolFatti())).reversed())
                .thenComparing(SquadraDTO::getNome));
        for (int i = 0; i < classifica.size(); i++) {
            classifica.get(i).setPosizione(i + 1);
        }
        return classifica;
    }

    public SquadraDTO getById(Integer id) {
        Squadra squadra = squadraRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Squadra non trovata: " + id));
        return toDTO(squadra, calcolaStatistiche().getOrDefault(id, new Statistiche()));
    }

    private Map<Integer, Statistiche> calcolaStatistiche() {
        Map<Integer, Statistiche> statistiche = new HashMap<>();
        for (Partita partita : partitaRepository.findByGiocataTrue()) {
            int golCasa = valore(partita.getGolCasa());
            int golTrasferta = valore(partita.getGolTrasferta());
            Statistiche casa = statistiche.computeIfAbsent(
                    partita.getSquadraCasa().getId(), id -> new Statistiche());
            Statistiche trasferta = statistiche.computeIfAbsent(
                    partita.getSquadraTrasferta().getId(), id -> new Statistiche());
            casa.giocate++;
            trasferta.giocate++;
            casa.golFatti += golCasa;
            casa.golSubiti += golTrasferta;
            trasferta.golFatti += golTrasferta;
            trasferta.golSubiti += golCasa;
            if (golCasa > golTrasferta) {
                casa.vittorie++;
                casa.punti += 3;
                trasferta.sconfitte++;
            } else if (golCasa < golTrasferta) {
                trasferta.vittorie++;
                trasferta.punti += 3;
                casa.sconfitte++;
            } else {
                casa.pareggi++;
                trasferta.pareggi++;
                casa.punti++;
                trasferta.punti++;
            }
        }
        return statistiche;
    }

    private SquadraDTO toDTO(Squadra squadra, Statistiche s) {
        SquadraDTO dto = new SquadraDTO();
        dto.setId(squadra.getId());
        dto.setNome(squadra.getNome());
        dto.setCitta(squadra.getCitta());
        dto.setColore(squadra.getColore());
        dto.setPunti(s.punti);
        dto.setPartiteGiocate(s.giocate);
        dto.setVittorie(s.vittorie);
        dto.setPareggi(s.pareggi);
        dto.setSconfitte(s.sconfitte);
        dto.setGolFatti(s.golFatti);
        dto.setGolSubiti(s.golSubiti);
        dto.setDifferenzaReti(s.golFatti - s.golSubiti);
        dto.setNumeroCalciatori(calciatoreRepository.countBySquadraId(squadra.getId()));
        return dto;
    }

    private static int valore(Integer numero) {
        return numero != null ? numero : 0;
    }

    private static class Statistiche {
        int punti;
        int giocate;
        int vittorie;
        int pareggi;
        int sconfitte;
        int golFatti;
        int golSubiti;
    }
}
