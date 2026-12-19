package com.example.calcioappbe.config;

import com.example.calcioappbe.entity.Abilita;
import com.example.calcioappbe.entity.Calciatore;
import com.example.calcioappbe.repository.CalciatoreRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Rosa di esempio, inserita all'avvio solo se il database e vuoto.
 * Cosi l'applicazione si puo provare subito senza inserire dati a mano.
 * Per disattivarla: APP_SEED_ENABLED=false
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder implements ApplicationRunner {

    private final CalciatoreRepository calciatoreRepository;

    @Value("${app.seed.enabled:true}")
    private boolean seedEnabled;

    @Override
    public void run(ApplicationArguments args) {
        if (!seedEnabled || calciatoreRepository.count() > 0) {
            return;
        }
        List<Calciatore> rosa = rosaDiEsempio();
        calciatoreRepository.saveAll(rosa);
        log.info("Inserita rosa di esempio: {} calciatori", rosa.size());
    }

    static List<Calciatore> rosaDiEsempio() {
        return List.of(
            giocatore("Alessandro", "Neri", "Portiere", 1999, "Italia", 1200000, 15000000, 26, 0, 0, "2029-06-30", false, false, 55, 30, 70, 45, 80, 85),
            giocatore("Giovanni", "Verdi", "Difensore", 1996, "Italia", 1500000, 18000000, 22, 2, 1, "2026-06-30", false, true, 72, 55, 76, 64, 86, 90),
            giocatore("Matteo", "Ricci", "Difensore", 1998, "Italia", 1800000, 24000000, 25, 3, 2, "2028-06-30", true, false, 76, 58, 80, 68, 88, 89),
            giocatore("Simone", "Greco", "Difensore", 2001, "Italia", 900000, 14000000, 20, 1, 3, "2028-06-30", false, false, 82, 52, 78, 72, 90, 80),
            giocatore("Davide", "Marino", "Terzino", 1997, "Italia", 1100000, 12000000, 24, 1, 7, "2027-06-30", false, false, 88, 60, 82, 78, 92, 74),
            giocatore("Luca", "Bianchi", "Centrocampista", 2000, "Italia", 2200000, 30000000, 26, 5, 11, "2027-06-30", true, false, 78, 74, 92, 84, 88, 72),
            giocatore("Andrea", "Conti", "Centrocampista", 1999, "Italia", 1600000, 20000000, 25, 4, 6, "2028-06-30", false, false, 74, 72, 88, 80, 90, 78),
            giocatore("Federico", "Gallo", "Centrocampista", 2002, "Italia", 800000, 16000000, 18, 6, 4, "2029-06-30", false, false, 84, 80, 82, 86, 84, 68),
            giocatore("Tommaso", "Riva", "Ala", 2003, "Italia", 700000, 18000000, 21, 7, 8, "2029-06-30", false, false, 93, 78, 80, 90, 82, 62),
            giocatore("Marco", "Rossi", "Attaccante", 1998, "Italia", 3500000, 45000000, 24, 18, 6, "2028-06-30", true, false, 91, 89, 78, 87, 84, 76),
            giocatore("Lorenzo", "Vitale", "Centravanti", 2001, "Italia", 2000000, 28000000, 23, 14, 3, "2028-06-30", true, false, 84, 88, 72, 80, 86, 88),
            giocatore("Gabriel", "Santos", "Ala", 2000, "Brasile", 2400000, 35000000, 25, 11, 10, "2027-06-30", true, false, 94, 82, 84, 93, 80, 66),
            giocatore("Stefano", "Bruno", "Portiere", 2004, "Italia", 300000, 4000000, 4, 0, 0, "2028-06-30", false, false, 52, 25, 62, 40, 76, 78),
            giocatore("Paolo", "Ferri", "Difensore", 2002, "Italia", 500000, 7000000, 12, 0, 1, "2028-06-30", false, false, 78, 48, 72, 66, 84, 84),
            giocatore("Riccardo", "Serra", "Centrocampista", 2004, "Italia", 400000, 9000000, 10, 2, 3, "2029-06-30", false, false, 82, 70, 84, 82, 80, 64),
            giocatore("Nicola", "Dipinto", "Attaccante", 1995, "Italia", 1000000, 10000000, 15, 9, 9, "2030-06-30", false, false, 88, 90, 90, 88, 85, 80)
        );
    }

    private static Calciatore giocatore(String nome, String cognome, String ruolo,
                                        int annoNascita, String nazionalita,
                                        long stipendio, long valoreMercato,
                                        int presenze, int goal, int assist,
                                        String contrattoScadenza,
                                        boolean nazionale, boolean infortunato,
                                        int velocita, int tiro, int passaggio,
                                        int dribbling, int resistenza, int forza) {
        Calciatore calciatore = Calciatore.builder()
                .nome(nome)
                .cognome(cognome)
                .ruolo(ruolo)
                .annoNascita(annoNascita)
                .nazionalita(nazionalita)
                .stipendio(BigDecimal.valueOf(stipendio))
                .valoreMercato(BigDecimal.valueOf(valoreMercato))
                .presenze(presenze)
                .goal(goal)
                .assist(assist)
                .contrattoScadenza(LocalDate.parse(contrattoScadenza))
                .nazionale(nazionale)
                .infortunato(infortunato)
                .build();
        Abilita abilita = Abilita.builder()
                .velocita(velocita)
                .tiro(tiro)
                .passaggio(passaggio)
                .dribbling(dribbling)
                .resistenza(resistenza)
                .forza(forza)
                .calciatore(calciatore)
                .build();
        calciatore.setAbilita(abilita);
        return calciatore;
    }
}
