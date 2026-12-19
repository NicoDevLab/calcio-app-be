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

Al primo avvio viene inserito un campionato di esempio: 8 squadre, ognuna con
la sua rosa (FC Dipinto 16 giocatori, le altre 7 ciascuna), calendario andata
e ritorno di 14 giornate con le prime 7 gia giocate. La classifica si calcola
dai risultati; le giornate restanti si giocano con
`POST /api/partite/simula-giornata`. Per disattivare l'inserimento imposta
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
| GET    | `/api/partite`         | Calendario (filtro `?giornata=N`) |
| POST   | `/api/partite/simula-giornata` | Gioca la prossima giornata |
