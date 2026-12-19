package com.example.calcioappbe.service;

import com.example.calcioappbe.dto.SquadraDTO;
import com.example.calcioappbe.entity.Squadra;
import com.example.calcioappbe.repository.CalciatoreRepository;
import com.example.calcioappbe.repository.SquadraRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SquadraService {

    private final SquadraRepository squadraRepository;
    private final CalciatoreRepository calciatoreRepository;

    /** Classifica ordinata per punti, poi differenza reti, poi gol fatti. */
    public List<SquadraDTO> getClassifica() {
        List<Squadra> squadre = squadraRepository.findAll().stream()
                .sorted(Comparator
                        .comparingInt((Squadra s) -> valore(s.getPunti())).reversed()
                        .thenComparing(Comparator.comparingInt(Squadra::differenzaReti).reversed())
                        .thenComparing(Comparator.comparingInt((Squadra s) -> valore(s.getGolFatti())).reversed())
                        .thenComparing(Squadra::getNome))
                .toList();
        List<SquadraDTO> classifica = new java.util.ArrayList<>();
        for (int i = 0; i < squadre.size(); i++) {
            classifica.add(toDTO(squadre.get(i), i + 1));
        }
        return classifica;
    }

    public SquadraDTO getById(Integer id) {
        Squadra squadra = squadraRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Squadra non trovata: " + id));
        return toDTO(squadra, null);
    }

    private SquadraDTO toDTO(Squadra squadra, Integer posizione) {
        SquadraDTO dto = new SquadraDTO();
        dto.setId(squadra.getId());
        dto.setPosizione(posizione);
        dto.setNome(squadra.getNome());
        dto.setCitta(squadra.getCitta());
        dto.setPunti(squadra.getPunti());
        dto.setPartiteGiocate(squadra.partiteGiocate());
        dto.setVittorie(squadra.getVittorie());
        dto.setPareggi(squadra.getPareggi());
        dto.setSconfitte(squadra.getSconfitte());
        dto.setGolFatti(squadra.getGolFatti());
        dto.setGolSubiti(squadra.getGolSubiti());
        dto.setDifferenzaReti(squadra.differenzaReti());
        dto.setNumeroCalciatori(calciatoreRepository.countBySquadraId(squadra.getId()));
        return dto;
    }

    private static int valore(Integer numero) {
        return numero != null ? numero : 0;
    }
}
