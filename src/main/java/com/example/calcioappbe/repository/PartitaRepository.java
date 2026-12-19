package com.example.calcioappbe.repository;

import com.example.calcioappbe.entity.Partita;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PartitaRepository extends JpaRepository<Partita, Integer> {

    List<Partita> findAllByOrderByGiornataAscIdAsc();

    List<Partita> findByGiornataOrderByIdAsc(Integer giornata);

    List<Partita> findByGiocataTrue();

    Optional<Partita> findFirstByGiocataFalseOrderByGiornataAscIdAsc();
}
