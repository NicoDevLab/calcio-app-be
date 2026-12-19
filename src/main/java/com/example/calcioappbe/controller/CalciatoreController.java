package com.example.calcioappbe.controller;

import com.example.calcioappbe.dto.CalciatoreDTO;
import com.example.calcioappbe.service.CalciatoreService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/calciatori")
@RequiredArgsConstructor
public class CalciatoreController {

    private final CalciatoreService calciatoreService;

    @GetMapping
    public List<CalciatoreDTO> getAllCalciatori() {
        return calciatoreService.getAll();
    }

    @GetMapping("/{id}")
    public CalciatoreDTO getCalciatore(@PathVariable Integer id) {
        return calciatoreService.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CalciatoreDTO createCalciatore(@Valid @RequestBody CalciatoreDTO dto) {
        return calciatoreService.create(dto);
    }

    @PutMapping("/{id}")
    public CalciatoreDTO updateCalciatore(@PathVariable Integer id,
                                          @Valid @RequestBody CalciatoreDTO dto) {
        return calciatoreService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCalciatore(@PathVariable Integer id) {
        calciatoreService.delete(id);
    }
}
