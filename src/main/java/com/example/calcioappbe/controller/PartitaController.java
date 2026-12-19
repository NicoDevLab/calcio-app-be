package com.example.calcioappbe.controller;

import com.example.calcioappbe.dto.PartitaDTO;
import com.example.calcioappbe.service.PartitaService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/partite")
@RequiredArgsConstructor
public class PartitaController {

    private final PartitaService partitaService;

    /** Calendario completo, oppure di una singola giornata con ?giornata=N. */
    @GetMapping
    public List<PartitaDTO> getPartite(@RequestParam(required = false) Integer giornata) {
        return partitaService.getAll(giornata);
    }

    /** Gioca la prossima giornata: simula i risultati e aggiorna la classifica. */
    @PostMapping("/simula-giornata")
    public List<PartitaDTO> simulaGiornata() {
        return partitaService.simulaProssimaGiornata();
    }
}
