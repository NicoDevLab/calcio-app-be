package com.example.calcioappbe.repository;

import com.example.calcioappbe.entity.Squadra;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SquadraRepository extends JpaRepository<Squadra, Integer> {

    // Ordine di classifica: punti, differenza reti (gol fatti - gol subiti), gol fatti.
    List<Squadra> findAllByOrderByPuntiDescGolFattiDesc();
}
