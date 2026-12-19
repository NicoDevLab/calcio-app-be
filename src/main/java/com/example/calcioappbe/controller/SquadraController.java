package com.example.calcioappbe.controller;

import com.example.calcioappbe.dto.SquadraDTO;
import com.example.calcioappbe.service.SquadraService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/squadre")
@RequiredArgsConstructor
public class SquadraController {

    private final SquadraService squadraService;

    /** Elenco squadre in ordine di classifica. */
    @GetMapping
    public List<SquadraDTO> getClassifica() {
        return squadraService.getClassifica();
    }

    @GetMapping("/{id}")
    public SquadraDTO getSquadra(@PathVariable Integer id) {
        return squadraService.getById(id);
    }
}
