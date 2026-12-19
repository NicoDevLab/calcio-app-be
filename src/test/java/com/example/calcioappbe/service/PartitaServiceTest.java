package com.example.calcioappbe.service;

import com.example.calcioappbe.dto.PartitaDTO;
import com.example.calcioappbe.entity.Abilita;
import com.example.calcioappbe.entity.Calciatore;
import com.example.calcioappbe.entity.Partita;
import com.example.calcioappbe.entity.Squadra;
import com.example.calcioappbe.repository.CalciatoreRepository;
import com.example.calcioappbe.repository.PartitaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PartitaServiceTest {

    @Mock
    private PartitaRepository partitaRepository;

    @Mock
    private CalciatoreRepository calciatoreRepository;

    @InjectMocks
    private PartitaService partitaService;

    @Test
    void simulaLaProssimaGiornataEAggiornaGiocatori() {
        Squadra casa = Squadra.builder().id(1).nome("Casa").build();
        Squadra trasferta = Squadra.builder().id(2).nome("Trasferta").build();
        Partita partita = Partita.builder().id(1).giornata(8)
                .squadraCasa(casa).squadraTrasferta(trasferta).giocata(false).build();
        Calciatore attaccante = calciatore(1, "Rossi", "Attaccante", 90);
        Calciatore portiere = calciatore(2, "Neri", "Portiere", 40);
        when(partitaRepository.findFirstByGiocataFalseOrderByGiornataAscIdAsc())
                .thenReturn(Optional.of(partita));
        when(partitaRepository.findByGiornataOrderByIdAsc(8)).thenReturn(List.of(partita));
        when(calciatoreRepository.findBySquadraId(1)).thenReturn(List.of(attaccante));
        when(calciatoreRepository.findBySquadraId(2)).thenReturn(List.of(portiere));
        when(partitaRepository.saveAll(any())).thenAnswer(inv -> inv.getArgument(0));

        List<PartitaDTO> risultati = partitaService.simulaProssimaGiornata();

        assertEquals(1, risultati.size());
        assertTrue(risultati.get(0).getGiocata());
        assertTrue(risultati.get(0).getGolCasa() >= 0 && risultati.get(0).getGolCasa() <= 6);
        assertEquals(1, attaccante.getPresenze());
        assertEquals(1, portiere.getPresenze());
        // Ogni gol segnato e attribuito a un marcatore.
        int golTotali = risultati.get(0).getGolCasa() + risultati.get(0).getGolTrasferta();
        assertEquals(golTotali, attaccante.getGoal() + portiere.getGoal());
    }

    @Test
    void campionatoFinitoDaErrore() {
        when(partitaRepository.findFirstByGiocataFalseOrderByGiornataAscIdAsc())
                .thenReturn(Optional.empty());
        assertThrows(ResponseStatusException.class, partitaService::simulaProssimaGiornata);
    }

    @Test
    void golAttesiLimitati() {
        Random random = new Random(1);
        for (int i = 0; i < 200; i++) {
            int gol = PartitaService.golAttesi(3.2, random);
            assertTrue(gol >= 0 && gol <= 6);
        }
    }

    private Calciatore calciatore(int id, String cognome, String ruolo, int tiro) {
        Calciatore calciatore = Calciatore.builder().id(id).nome("Test").cognome(cognome)
                .ruolo(ruolo).presenze(0).goal(0).build();
        calciatore.setAbilita(Abilita.builder().velocita(80).tiro(tiro).passaggio(80)
                .dribbling(80).resistenza(80).forza(80).calciatore(calciatore).build());
        return calciatore;
    }
}
