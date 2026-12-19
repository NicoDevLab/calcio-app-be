package com.example.calcioappbe.config;

import com.example.calcioappbe.entity.Calciatore;
import com.example.calcioappbe.repository.CalciatoreRepository;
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
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DataSeederTest {

    @Mock
    private CalciatoreRepository calciatoreRepository;

    @InjectMocks
    private DataSeeder dataSeeder;

    @Test
    @SuppressWarnings("unchecked")
    void inserisceLaRosaSeIlDatabaseEVuoto() {
        ReflectionTestUtils.setField(dataSeeder, "seedEnabled", true);
        when(calciatoreRepository.count()).thenReturn(0L);

        dataSeeder.run(null);

        ArgumentCaptor<List<Calciatore>> captor = ArgumentCaptor.forClass(List.class);
        verify(calciatoreRepository).saveAll(captor.capture());
        assertEquals(16, captor.getValue().size());
        assertTrue(captor.getValue().stream()
                .allMatch(c -> c.getAbilita() != null
                        && c.getAbilita().getCalciatore() == c));
    }

    @Test
    void nonInserisceNullaSeCiSonoGiaCalciatori() {
        ReflectionTestUtils.setField(dataSeeder, "seedEnabled", true);
        when(calciatoreRepository.count()).thenReturn(5L);

        dataSeeder.run(null);

        verify(calciatoreRepository, never()).saveAll(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void nonInserisceNullaSeDisattivato() {
        ReflectionTestUtils.setField(dataSeeder, "seedEnabled", false);

        dataSeeder.run(null);

        verify(calciatoreRepository, never()).saveAll(org.mockito.ArgumentMatchers.any());
    }
}
