package com.example.calcioappbe.config;

import com.example.calcioappbe.entity.Calciatore;
import com.example.calcioappbe.entity.Partita;
import com.example.calcioappbe.entity.Squadra;
import com.example.calcioappbe.repository.CalciatoreRepository;
import com.example.calcioappbe.repository.PartitaRepository;
import com.example.calcioappbe.repository.SquadraRepository;
import com.example.calcioappbe.service.PartitaService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DataSeederTest {

    @Mock
    private CalciatoreRepository calciatoreRepository;

    @Mock
    private SquadraRepository squadraRepository;

    @Mock
    private PartitaRepository partitaRepository;

    @Mock
    private PartitaService partitaService;

    @InjectMocks
    private DataSeeder dataSeeder;

    @Test
    @SuppressWarnings("unchecked")
    void inserisceSquadreRoseECalendarioSeIlDatabaseEVuoto() {
        ReflectionTestUtils.setField(dataSeeder, "seedEnabled", true);
        List<Squadra> squadre = DataSeeder.squadreDiEsempio();
        for (int i = 0; i < squadre.size(); i++) {
            squadre.get(i).setId(i + 1);
        }
        when(squadraRepository.findAll()).thenReturn(List.of());
        when(squadraRepository.saveAll(any())).thenReturn(squadre);
        when(calciatoreRepository.count()).thenReturn(0L);
        when(calciatoreRepository.countBySquadraId(any())).thenReturn(0L);
        when(partitaRepository.count()).thenReturn(0L);

        dataSeeder.run(null);

        assertEquals(8, squadre.size());
        ArgumentCaptor<List<Calciatore>> captor = ArgumentCaptor.forClass(List.class);
        // 1 rosa principale (16) + 7 rose avversarie (7 ciascuna).
        verify(calciatoreRepository, times(8)).saveAll(captor.capture());
        assertEquals(16, captor.getAllValues().get(0).size());
        assertTrue(captor.getAllValues().stream().skip(1).allMatch(r -> r.size() == 7));
        // Calendario andata/ritorno: 14 giornate, 56 partite, ogni coppia due volte.
        List<Partita> calendario = DataSeeder.calendario(squadre);
        assertEquals(56, calendario.size());
        assertEquals(14, calendario.stream().mapToInt(Partita::getGiornata).max().orElse(0));
        assertTrue(calendario.stream().allMatch(p -> p.getSquadraCasa() != p.getSquadraTrasferta()));
        // Prime 7 giornate simulate dal seeder.
        verify(partitaService, times(28)).simula(any(), any());
    }

    @Test
    void nonInserisceNullaSeDisattivato() {
        ReflectionTestUtils.setField(dataSeeder, "seedEnabled", false);

        dataSeeder.run(null);

        verify(squadraRepository, never()).saveAll(any());
        verify(calciatoreRepository, never()).saveAll(any());
        verify(partitaRepository, never()).saveAll(any());
    }
}
