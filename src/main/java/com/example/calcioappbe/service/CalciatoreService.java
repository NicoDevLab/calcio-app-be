package com.example.calcioappbe.service;

import com.example.calcioappbe.dto.AbilitaDTO;
import com.example.calcioappbe.dto.CalciatoreDTO;
import com.example.calcioappbe.entity.Abilita;
import com.example.calcioappbe.entity.Calciatore;
import com.example.calcioappbe.repository.CalciatoreRepository;
import com.example.calcioappbe.repository.SquadraRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CalciatoreService {

    private final CalciatoreRepository calciatoreRepository;
    private final SquadraRepository squadraRepository;

    @Transactional(readOnly = true)
    public List<CalciatoreDTO> getAll() {
        return calciatoreRepository.findAll().stream()
                .map(this::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public CalciatoreDTO getById(Integer id) {
        return toDTO(findOrThrow(id));
    }

    public CalciatoreDTO create(CalciatoreDTO dto) {
        Calciatore calciatore = new Calciatore();
        applyDTO(dto, calciatore);
        return toDTO(calciatoreRepository.save(calciatore));
    }

    public CalciatoreDTO update(Integer id, CalciatoreDTO dto) {
        Calciatore calciatore = findOrThrow(id);
        applyDTO(dto, calciatore);
        return toDTO(calciatoreRepository.save(calciatore));
    }

    public void delete(Integer id) {
        calciatoreRepository.delete(findOrThrow(id));
    }

    private Calciatore findOrThrow(Integer id) {
        return calciatoreRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Calciatore non trovato: " + id));
    }

    private void applyDTO(CalciatoreDTO dto, Calciatore calciatore) {
        calciatore.setNome(dto.getNome());
        calciatore.setCognome(dto.getCognome());
        calciatore.setRuolo(dto.getRuolo());
        calciatore.setAnnoNascita(dto.getAnnoNascita());
        calciatore.setNazionalita(dto.getNazionalita());
        calciatore.setStipendio(dto.getStipendio());
        calciatore.setValoreMercato(dto.getValoreMercato());
        calciatore.setPresenze(dto.getPresenze());
        calciatore.setGoal(dto.getGoal());
        calciatore.setAssist(dto.getAssist());
        calciatore.setContrattoScadenza(dto.getContrattoScadenza());
        calciatore.setNazionale(dto.getNazionale());
        calciatore.setInfortunato(dto.getInfortunato());
        if (dto.getSquadraId() == null) {
            calciatore.setSquadra(null);
        } else {
            calciatore.setSquadra(squadraRepository.findById(dto.getSquadraId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.BAD_REQUEST, "Squadra non trovata: " + dto.getSquadraId())));
        }

        if (dto.getAbilita() == null) {
            calciatore.setAbilita(null);
        } else {
            Abilita abilita = calciatore.getAbilita() != null ? calciatore.getAbilita() : new Abilita();
            applyAbilitaDTO(dto.getAbilita(), abilita);
            abilita.setCalciatore(calciatore);
            calciatore.setAbilita(abilita);
        }
    }

    private CalciatoreDTO toDTO(Calciatore calciatore) {
        CalciatoreDTO dto = new CalciatoreDTO();
        dto.setId(calciatore.getId());
        dto.setNome(calciatore.getNome());
        dto.setCognome(calciatore.getCognome());
        dto.setRuolo(calciatore.getRuolo());
        dto.setAnnoNascita(calciatore.getAnnoNascita());
        dto.setNazionalita(calciatore.getNazionalita());
        dto.setStipendio(calciatore.getStipendio());
        dto.setValoreMercato(calciatore.getValoreMercato());
        dto.setPresenze(calciatore.getPresenze());
        dto.setGoal(calciatore.getGoal());
        dto.setAssist(calciatore.getAssist());
        dto.setContrattoScadenza(calciatore.getContrattoScadenza());
        dto.setNazionale(calciatore.getNazionale());
        dto.setInfortunato(calciatore.getInfortunato());
        if (calciatore.getSquadra() != null) {
            dto.setSquadraId(calciatore.getSquadra().getId());
            dto.setSquadraNome(calciatore.getSquadra().getNome());
        }
        if (calciatore.getAbilita() != null) {
            dto.setAbilita(toAbilitaDTO(calciatore.getAbilita()));
        }
        return dto;
    }

    private AbilitaDTO toAbilitaDTO(Abilita abilita) {
        AbilitaDTO dto = new AbilitaDTO();
        dto.setPassaggio(abilita.getPassaggio());
        dto.setTiro(abilita.getTiro());
        dto.setDribbling(abilita.getDribbling());
        dto.setControlloPalla(abilita.getControlloPalla());
        dto.setCrossing(abilita.getCrossing());
        dto.setRigori(abilita.getRigori());
        dto.setCalciPiazzati(abilita.getCalciPiazzati());
        dto.setVelocita(abilita.getVelocita());
        dto.setAccelerazione(abilita.getAccelerazione());
        dto.setResistenza(abilita.getResistenza());
        dto.setForza(abilita.getForza());
        dto.setElevazione(abilita.getElevazione());
        dto.setAgilita(abilita.getAgilita());
        dto.setContrasto(abilita.getContrasto());
        dto.setIntercetti(abilita.getIntercetti());
        dto.setPosizionamentoDifensivo(abilita.getPosizionamentoDifensivo());
        dto.setMarcatura(abilita.getMarcatura());
        dto.setVisioneDiGioco(abilita.getVisioneDiGioco());
        dto.setConcentrazione(abilita.getConcentrazione());
        dto.setLeadership(abilita.getLeadership());
        dto.setAggressivita(abilita.getAggressivita());
        dto.setCarisma(abilita.getCarisma());
        dto.setCoraggio(abilita.getCoraggio());
        dto.setTuffi(abilita.getTuffi());
        dto.setPresa(abilita.getPresa());
        dto.setRiflessi(abilita.getRiflessi());
        dto.setRinvio(abilita.getRinvio());
        dto.setPosizionamentoPortiere(abilita.getPosizionamentoPortiere());
        return dto;
    }

    private void applyAbilitaDTO(AbilitaDTO dto, Abilita abilita) {
        abilita.setPassaggio(dto.getPassaggio());
        abilita.setTiro(dto.getTiro());
        abilita.setDribbling(dto.getDribbling());
        abilita.setControlloPalla(dto.getControlloPalla());
        abilita.setCrossing(dto.getCrossing());
        abilita.setRigori(dto.getRigori());
        abilita.setCalciPiazzati(dto.getCalciPiazzati());
        abilita.setVelocita(dto.getVelocita());
        abilita.setAccelerazione(dto.getAccelerazione());
        abilita.setResistenza(dto.getResistenza());
        abilita.setForza(dto.getForza());
        abilita.setElevazione(dto.getElevazione());
        abilita.setAgilita(dto.getAgilita());
        abilita.setContrasto(dto.getContrasto());
        abilita.setIntercetti(dto.getIntercetti());
        abilita.setPosizionamentoDifensivo(dto.getPosizionamentoDifensivo());
        abilita.setMarcatura(dto.getMarcatura());
        abilita.setVisioneDiGioco(dto.getVisioneDiGioco());
        abilita.setConcentrazione(dto.getConcentrazione());
        abilita.setLeadership(dto.getLeadership());
        abilita.setAggressivita(dto.getAggressivita());
        abilita.setCarisma(dto.getCarisma());
        abilita.setCoraggio(dto.getCoraggio());
        abilita.setTuffi(dto.getTuffi());
        abilita.setPresa(dto.getPresa());
        abilita.setRiflessi(dto.getRiflessi());
        abilita.setRinvio(dto.getRinvio());
        abilita.setPosizionamentoPortiere(dto.getPosizionamentoPortiere());
    }
}
