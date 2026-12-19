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

Al primo avvio, se il database e vuoto, vengono inseriti 16 calciatori di
esempio (portieri, difensori, centrocampisti e attaccanti, con statistiche e
abilita), cosi l'app si puo provare subito. Se il database contiene gia dei
calciatori non viene toccato nulla. Per disattivare l'inserimento imposta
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
