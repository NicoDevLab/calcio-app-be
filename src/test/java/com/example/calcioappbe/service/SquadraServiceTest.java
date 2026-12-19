package com.example.calcioappbe.service;

import com.example.calcioappbe.dto.SquadraDTO;
import com.example.calcioappbe.entity.Squadra;
import com.example.calcioappbe.repository.CalciatoreRepository;
import com.example.calcioappbe.repository.SquadraRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SquadraServiceTest {

    @Mock
    private SquadraRepository squadraRepository;

    @Mock
    private CalciatoreRepository calciatoreRepository;

    @InjectMocks
    private SquadraService squadraService;

    @Test
    void classificaOrdinataPerPuntiPoiDifferenzaReti() {
        Squadra prima = squadra(1, "Prima", 30, 25, 10);
        Squadra seconda = squadra(2, "Seconda", 30, 20, 12);
        Squadra terza = squadra(3, "Terza", 10, 5, 30);
        when(squadraRepository.findAll()).thenReturn(List.of(terza, seconda, prima));
        when(calciatoreRepository.countBySquadraId(1)).thenReturn(16L);

        List<SquadraDTO> classifica = squadraService.getClassifica();

        assertEquals(List.of("Prima", "Seconda", "Terza"),
                classifica.stream().map(SquadraDTO::getNome).toList());
        assertEquals(1, classifica.get(0).getPosizione());
        assertEquals(15, classifica.get(0).getDifferenzaReti());
        assertEquals(16, classifica.get(0).getNumeroCalciatori());
    }

    private Squadra squadra(int id, String nome, int punti, int golFatti, int golSubiti) {
        return Squadra.builder().id(id).nome(nome).punti(punti)
                .vittorie(9).pareggi(3).sconfitte(3)
                .golFatti(golFatti).golSubiti(golSubiti).build();
    }
}
