package com.example.calcioappbe.service;

import com.example.calcioappbe.dto.AbilitaDTO;
import com.example.calcioappbe.dto.CalciatoreDTO;
import com.example.calcioappbe.entity.Abilita;
import com.example.calcioappbe.entity.Calciatore;
import com.example.calcioappbe.repository.CalciatoreRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CalciatoreServiceTest {

    @Mock
    private CalciatoreRepository calciatoreRepository;

    @InjectMocks
    private CalciatoreService calciatoreService;

    @Test
    void getAllRestituisceDTOConAbilita() {
        Abilita abilita = Abilita.builder().tiro(90).velocita(85).build();
        Calciatore calciatore = Calciatore.builder()
                .id(1).nome("Mario").cognome("Rossi").ruolo("Attaccante")
                .stipendio(new BigDecimal("1000000.00")).abilita(abilita).build();
        abilita.setCalciatore(calciatore);
        when(calciatoreRepository.findAll()).thenReturn(List.of(calciatore));

        List<CalciatoreDTO> result = calciatoreService.getAll();

        assertEquals(1, result.size());
        assertEquals("Mario", result.get(0).getNome());
        assertEquals(90, result.get(0).getAbilita().getTiro());
    }

    @Test
    void createCollegaAbilitaAlCalciatore() {
        CalciatoreDTO dto = new CalciatoreDTO();
        dto.setNome("Luigi");
        dto.setCognome("Verdi");
        dto.setRuolo("Centrocampista");
        AbilitaDTO abilitaDTO = new AbilitaDTO();
        abilitaDTO.setPassaggio(88);
        dto.setAbilita(abilitaDTO);
        when(calciatoreRepository.save(any(Calciatore.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        calciatoreService.create(dto);

        ArgumentCaptor<Calciatore> captor = ArgumentCaptor.forClass(Calciatore.class);
        verify(calciatoreRepository).save(captor.capture());
        assertEquals(88, captor.getValue().getAbilita().getPassaggio());
        assertSame(captor.getValue(), captor.getValue().getAbilita().getCalciatore());
    }

    @Test
    void getByIdInesistenteLancia404() {
        when(calciatoreRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class, () -> calciatoreService.getById(99));
    }
}
