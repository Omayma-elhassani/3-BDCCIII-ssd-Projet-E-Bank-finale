# E-Bank : demande de crédit

Travail complémentaire, Pr. Mohamed YOUSSFI. Groupe : _à compléter_. Membres : _à compléter_.

## Avancement

- [x] Étape 1 : Eureka, gateway, Keycloak, Kafka, microservice de crédit
- [ ] Étape 2 : notifications (consommateur Kafka sans doublon)
- [ ] Étape 3 : interface Angular (client, conseiller, tableau de bord)
- [ ] Étape 4 : liaison Telegram, outils MCP, chatbot
- [ ] Étape 5 : extension, captures d'écran, schéma d'architecture

## Lancement (Windows, Java 21 et Docker Desktop)

```
docker compose up -d
mvnw.cmd test
mvnw.cmd -pl discovery-service spring-boot:run
mvnw.cmd -pl gateway-service spring-boot:run
mvnw.cmd -pl credit-service spring-boot:run
```

Les trois dernières commandes se lancent chacune dans un terminal séparé.

| Service | Port |
|---|---|
| Eureka | 8761 |
| Gateway | 9999 |
| Crédit | 8058 |
| Keycloak | 8180 |
| Kafka | 9092 |

## Comptes de démonstration

`client1`, `client2` (rôle CLIENT) et `conseiller1` (rôle CONSEILLER). Mot de passe local : `demo1234`.

## API de crédit (via la gateway)

| Méthode | Chemin | Rôle |
|---|---|---|
| POST | `/api/credits` | CLIENT |
| GET | `/api/credits/mes-demandes` | CLIENT |
| GET | `/api/credits/{reference}` | propriétaire ou CONSEILLER |
| GET | `/api/credits?statut=EN_ATTENTE` | CONSEILLER |
| POST | `/api/credits/{reference}/decision` | CONSEILLER |
| GET | `/api/credits/tableau-de-bord?du=2026-12-01&au=2026-12-31` | CONSEILLER |

## Kafka

Topics `credit.depots` et `credit.decisions`. La clé est la référence de la demande et chaque
événement possède un `eventId` unique. L'envoi a lieu après le commit en base.

## Essai rapide (PowerShell)

```powershell
$jeton = (Invoke-RestMethod -Method Post "http://localhost:8180/realms/ebank/protocol/openid-connect/token" -Body @{grant_type="password"; client_id="ebank-tests"; username="client1"; password="demo1234"}).access_token
Invoke-RestMethod -Method Post "http://localhost:9999/api/credits" -Headers @{Authorization="Bearer $jeton"} -ContentType "application/json" -Body '{"montant":50000,"dureeMois":24}'
```
