package com.example.calcioappbe.service;

import com.example.calcioappbe.dto.SquadraDTO;
import com.example.calcioappbe.entity.Partita;
import com.example.calcioappbe.entity.Squadra;
import com.example.calcioappbe.repository.CalciatoreRepository;
import com.example.calcioappbe.repository.PartitaRepository;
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

    @Mock
    private PartitaRepository partitaRepository;

    @InjectMocks
    private SquadraService squadraService;

    @Test
    void classificaCalcolataDaiRisultati() {
        Squadra prima = squadra(1, "Prima");
        Squadra seconda = squadra(2, "Seconda");
        Squadra terza = squadra(3, "Terza");
        when(squadraRepository.findAll()).thenReturn(List.of(terza, seconda, prima));
        when(partitaRepository.findByGiocataTrue()).thenReturn(List.of(
                partita(prima, seconda, 3, 0),
                partita(prima, terza, 2, 0),
                partita(seconda, terza, 1, 0)));
        when(calciatoreRepository.countBySquadraId(org.mockito.ArgumentMatchers.anyInt()))
                .thenAnswer(inv -> inv.getArgument(0).equals(1) ? 16L : 7L);

        List<SquadraDTO> classifica = squadraService.getClassifica();

        assertEquals(List.of("Prima", "Seconda", "Terza"),
                classifica.stream().map(SquadraDTO::getNome).toList());
        assertEquals(1, classifica.get(0).getPosizione());
        assertEquals(6, classifica.get(0).getPunti());
        assertEquals(2, classifica.get(0).getVittorie());
        assertEquals(5, classifica.get(0).getDifferenzaReti());
        assertEquals(16, classifica.get(0).getNumeroCalciatori());
        assertEquals(0, classifica.get(2).getPunti());
    }

    private Squadra squadra(int id, String nome) {
        return Squadra.builder().id(id).nome(nome).build();
    }

    private Partita partita(Squadra casa, Squadra trasferta, int golCasa, int golTrasferta) {
        return Partita.builder().giornata(1).squadraCasa(casa).squadraTrasferta(trasferta)
                .golCasa(golCasa).golTrasferta(golTrasferta).giocata(true).build();
    }
}
