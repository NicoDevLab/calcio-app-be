package com.example.calcioappbe.config;

import com.example.calcioappbe.entity.Abilita;
import com.example.calcioappbe.entity.Calciatore;
import com.example.calcioappbe.entity.Partita;
import com.example.calcioappbe.entity.Squadra;
import com.example.calcioappbe.repository.CalciatoreRepository;
import com.example.calcioappbe.repository.PartitaRepository;
import com.example.calcioappbe.repository.SquadraRepository;
import com.example.calcioappbe.service.PartitaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Campionato di esempio: 8 squadre con rosa e calendario andata/ritorno,
 * prime 7 giornate gia giocate. Inserito all'avvio solo se manca, cosi
 * l'applicazione si puo provare subito. Per disattivarlo: APP_SEED_ENABLED=false
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder implements ApplicationRunner {

    private final CalciatoreRepository calciatoreRepository;
    private final SquadraRepository squadraRepository;
    private final PartitaRepository partitaRepository;
    private final PartitaService partitaService;

    @Value("${app.seed.enabled:true}")
    private boolean seedEnabled;

    @Override
    public void run(ApplicationArguments args) {
        if (!seedEnabled) {
            return;
        }
        List<Squadra> squadre = squadraRepository.findAll();
        if (squadre.isEmpty()) {
            squadre = squadraRepository.saveAll(squadreDiEsempio());
            log.info("Inserite {} squadre di esempio con classifica", squadre.size());
        }
        Squadra primaSquadra = squadre.get(0);
        if (calciatoreRepository.count() == 0) {
            List<Calciatore> rosa = rosaDiEsempio();
            rosa.forEach(c -> c.setSquadra(primaSquadra));
            calciatoreRepository.saveAll(rosa);
            log.info("Inserita rosa di esempio: {} calciatori in {}", rosa.size(), primaSquadra.getNome());
        } else {
            // Database gia popolato da una versione senza squadre: assegna gli
            // svincolati alla prima squadra senza toccare il resto.
            List<Calciatore> svincolati = calciatoreRepository.findBySquadraIsNull();
            if (!svincolati.isEmpty()) {
                svincolati.forEach(c -> c.setSquadra(primaSquadra));
                calciatoreRepository.saveAll(svincolati);
            }
        }
        for (int i = 1; i < squadre.size(); i++) {
            Squadra squadra = squadre.get(i);
            if (calciatoreRepository.countBySquadraId(squadra.getId()) == 0) {
                List<Calciatore> rosa = giocatoriDiSquadra(squadra, i);
                calciatoreRepository.saveAll(rosa);
                log.info("Inseriti {} calciatori in {}", rosa.size(), squadra.getNome());
            }
        }
        if (partitaRepository.count() == 0 && squadre.size() >= 2) {
            List<Partita> calendario = calendario(squadre);
            partitaRepository.saveAll(calendario);
            // Il campionato parte gia a meta girone di andata: prime 7 giornate
            // giocate, le altre le gioca l'utente con "Gioca giornata".
            java.util.Random random = new java.util.Random(20261219L);
            calendario.stream()
                    .filter(partita -> partita.getGiornata() <= 7)
                    .forEach(partita -> partitaService.simula(partita, random));
            partitaRepository.saveAll(calendario);
            log.info("Inserito calendario: {} partite, prime 7 giornate giocate", calendario.size());
        }
    }

    /**
     * Calendario andata e ritorno con algoritmo round-robin:
     * con 8 squadre sono 14 giornate da 4 partite.
     */
    static List<Partita> calendario(List<Squadra> squadre) {
        List<Squadra> girone = new ArrayList<>(squadre);
        if (girone.size() % 2 != 0) {
            girone.add(null);
        }
        int n = girone.size();
        List<Partita> partite = new ArrayList<>();
        List<Squadra> rotazione = new ArrayList<>(girone);
        for (int giornata = 1; giornata < n; giornata++) {
            for (int i = 0; i < n / 2; i++) {
                Squadra casa = rotazione.get(i);
                Squadra trasferta = rotazione.get(n - 1 - i);
                if (casa == null || trasferta == null) {
                    continue;
                }
                if (giornata % 2 == 0) {
                    Squadra tmp = casa;
                    casa = trasferta;
                    trasferta = tmp;
                }
                partite.add(partita(giornata, casa, trasferta));
                partite.add(partita(giornata + n - 1, trasferta, casa));
            }
            rotazione.add(1, rotazione.remove(n - 1));
        }
        partite.sort(java.util.Comparator.comparingInt(Partita::getGiornata));
        return partite;
    }

    private static Partita partita(int giornata, Squadra casa, Squadra trasferta) {
        return Partita.builder()
                .giornata(giornata)
                .squadraCasa(casa)
                .squadraTrasferta(trasferta)
                .giocata(false)
                .build();
    }

    static List<Squadra> squadreDiEsempio() {
        return List.of(
            squadra("FC Dipinto", "Napoli", "#16a34a"),
            squadra("Real Aurora", "Milano", "#eab308"),
            squadra("Atletico Verde", "Torino", "#059669"),
            squadra("Sporting Litorale", "Genova", "#0284c7"),
            squadra("Olympia Nord", "Bologna", "#dc2626"),
            squadra("Borgo United", "Firenze", "#7c3aed"),
            squadra("Villa Serena", "Verona", "#db2777"),
            squadra("Porto Vecchio", "Palermo", "#ea580c")
        );
    }

    private static Squadra squadra(String nome, String citta, String colore) {
        return Squadra.builder().nome(nome).citta(citta).colore(colore).build();
    }

    private static final String[] NOMI = {
            "Marco", "Luca", "Andrea", "Matteo", "Davide", "Simone", "Federico",
            "Alessandro", "Giovanni", "Stefano", "Paolo", "Riccardo", "Tommaso", "Lorenzo"};
    private static final String[] COGNOMI = {
            "Fontana", "Moretti", "Barbieri", "Rinaldi", "Caruso", "Ferrara", "Leone",
            "Mancini", "Villa", "Costa", "Giordano", "Mazza", "Testa", "Palumbo",
            "Sanna", "Farina", "Rizzi", "Monti", "Gatti", "Pellegrini", "Valente",
            "Donati", "Piras", "Sorrentino", "Bianco", "Longo", "Gentile", "Martini",
            "De Luca", "Morelli", "Grassi", "Marchetti", "Messina", "Sala", "Ferretti",
            "Coppola", "D'Angelo", "Marini", "Fabbri", "Silvestri", "Bernardi", "Pagano",
            "Ruggiero", "Santoro", "Amato", "Conte", "Ferraro", "Bellini", "Basile"};
    private static final String[] RUOLI = {
            "Portiere", "Difensore", "Difensore", "Centrocampista",
            "Centrocampista", "Ala", "Attaccante"};

    /** Rosa essenziale (7 giocatori) per le squadre avversarie. */
    static List<Calciatore> giocatoriDiSquadra(Squadra squadra, int indiceSquadra) {
        java.util.List<Calciatore> rosa = new java.util.ArrayList<>();
        int base = 84 - indiceSquadra * 3;
        for (int i = 0; i < RUOLI.length; i++) {
            int n = (indiceSquadra - 1) * RUOLI.length + i;
            String ruolo = RUOLI[i];
            int variazione = (n * 7) % 9 - 4;
            long valore = Math.max(1, base - 55) * 400_000L;
            Calciatore calciatore = giocatore(
                    NOMI[n % NOMI.length], COGNOMI[n % COGNOMI.length], ruolo,
                    1995 + (n % 10), "Italia",
                    300_000L + (long) (base - 60) * 40_000L, valore,
                    10 + (n % 6), ruolo.equals("Attaccante") || ruolo.equals("Ala") ? 3 + (n % 7) : n % 3,
                    n % 6, "2027-06-30", false, n % 17 == 0,
                    clamp(base + variazione), clamp(base - 4 + variazione),
                    clamp(base - 2 - variazione), clamp(base - 3 + variazione),
                    clamp(base + 2), clamp(base - 5 - variazione));
            calciatore.setSquadra(squadra);
            rosa.add(calciatore);
        }
        return rosa;
    }

    private static int clamp(int valore) {
        return Math.max(35, Math.min(95, valore));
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
