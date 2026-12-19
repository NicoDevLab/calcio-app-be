# calcio-app-be

Backend dell'app calcio: Java 17, Spring Boot, MySQL.

## Configurazione

Le credenziali del database **non** stanno nel codice: arrivano da variabili
d'ambiente. Impostale nel sistema o nell'IDE prima di avviare l'app
(vedi `.env.example` per i nomi):

- `DB_URL` — es. `jdbc:mysql://localhost:3306/calcioapp`
- `DB_USERNAME` — utente MySQL
- `DB_PASSWORD` — password MySQL

## Rosa di esempio

Al primo avvio viene inserito un campionato di esempio: 8 squadre con
classifica (punti, vittorie, pareggi, sconfitte, gol fatti e subiti dopo 15
giornate) e ogni squadra con la sua rosa di calciatori. La squadra principale,
FC Dipinto, ha 16 giocatori; le altre 7 ciascuna. Se squadre e calciatori ci
sono gia non viene toccato nulla. Per disattivare l'inserimento imposta
`APP_SEED_ENABLED=false`.

## Avvio

```bash
./mvnw spring-boot:run
```

## Test

I test usano un database H2 in memoria, quindi non serve MySQL:

```bash
./mvnw test
```

## Endpoint

| Metodo | Percorso            | Descrizione              |
|--------|---------------------|--------------------------|
| GET    | `/api/calciatori`   | Lista dei calciatori     |
| GET    | `/api/calciatori/{id}` | Dettaglio di un calciatore |
| POST   | `/api/calciatori`   | Crea un calciatore       |
| PUT    | `/api/calciatori/{id}` | Aggiorna un calciatore |
| DELETE | `/api/calciatori/{id}` | Elimina un calciatore  |
| GET    | `/api/squadre`         | Classifica delle squadre |
| GET    | `/api/squadre/{id}`    | Dettaglio di una squadra |
