# E-Bank : parcours sécurisé de demande de crédit

Travail complémentaire en groupe, encadré par le Pr. Mohamed YOUSSFI.
Groupe : _à compléter_. Membres : _à compléter_.

## Architecture

```mermaid
flowchart LR
    client([Client]) --> ang[Angular :4200]
    conseiller([Conseiller]) --> ang
    client --> tg[Telegram]
    ang -- "connexion OIDC" --> kc[Keycloak :8180]
    ang -- "API + jeton" --> gw[Gateway :9999]
    gw --> credit[credit-service :8058]
    gw --> notif[notification-service :8059]
    gw --> audit[audit-service :8060]
    gw --> cust[customer-service :8056]
    gw --> compte[ebank-service :8057]
    tg <--> bot[ebank-bot]
    bot -- "jeton BOT" --> kc
    bot -- "outils MCP" --> credit
    credit -- "credit.depots / credit.decisions" --> kafka[(Kafka :9092)]
    kafka -- "decisions" --> notif
    kafka -- "dépôts et décisions" --> audit
```

La gateway trouve les services grâce à Eureka (`discovery-service`, port 8761). Chaque microservice
vérifie lui-même le jeton Keycloak et les rôles.

**Dépôt Angular :** connexion Keycloak, formulaire, récapitulatif, confirmation, référence.
**Dépôt Telegram :** code généré dans Angular, `/lier CODE`, `/credit`, montant, durée, récapitulatif, « oui »,
appel de l'outil MCP `deposer_demande`, référence.

## Lancement (Windows)

Prérequis : JDK 21 (`JAVA_HOME`), Docker Desktop, Node.js 20.19+, 22.12+ ou 24+.

1. Créer un bot avec [@BotFather](https://t.me/BotFather), copier `ebank-bot/secrets.properties.example` en
   `ebank-bot/secrets.properties`, puis y coller le token. Ce fichier est ignoré par Git.
2. Lancer `.\demarrer.cmd`.
3. Ouvrir http://localhost:4200.

Tests : `.\mvnw.cmd test`

## Comptes de démonstration (mot de passe local : `demo1234`)

| Utilisateur | Rôle |
|---|---|
| `client1`, `client2` | CLIENT |
| `conseiller1` | CONSEILLER |

Le realm `ebank` est importé depuis `keycloak/ebank-realm.json` à la création du conteneur.

## Kafka

| Topic | Publié | Consommé par |
|---|---|---|
| `credit.depots` | après l'enregistrement du dépôt | audit-service |
| `credit.decisions` | après l'enregistrement de la décision | notification-service, audit-service |

Broker : `localhost:9092`. Clé : référence de la demande. Chaque événement a un `eventId` unique, et chaque
consommateur a son propre groupe. Limite connue : si Kafka est arrêté au moment d'un dépôt, la demande est
enregistrée mais l'événement n'est pas renvoyé (un patron « outbox » corrigerait ce point).

## API via la gateway

| Méthode | Chemin | Rôle |
|---|---|---|
| POST | `/api/credits` | CLIENT |
| GET | `/api/credits/mes-demandes` | CLIENT |
| GET | `/api/credits/{reference}` | propriétaire ou CONSEILLER |
| GET | `/api/credits?statut=EN_ATTENTE` | CONSEILLER |
| POST | `/api/credits/{reference}/decision` | CONSEILLER |
| GET | `/api/credits/tableau-de-bord?du=2026-12-01&au=2026-12-31` | CONSEILLER |
| POST | `/api/telegram/code` | CLIENT |
| GET | `/api/notifications` | CLIENT |
| GET | `/api/audit/{reference}` | CONSEILLER |
| GET | `/api/comptes/mes-comptes`, `/api/clients/moi` | CLIENT |

## Extensions

- **Journal d'audit** : historique des dépôts et décisions, consultable par référence.
- **Suivi Telegram** : commande `/demandes`, outil MCP `suivre_demandes`.

## Scénarios à tester

1. Avec `client1`, déposer une demande dans Angular et une autre dans Telegram.
2. Avec `conseiller1`, retrouver les deux, traiter celle de Telegram, puis vérifier le tableau de bord et le statut côté client.
3. Dans Telegram, faire `/credit`, saisir le montant et la durée, puis `/annuler` : aucune demande n'apparaît.
4. Droits : `client2` ne peut pas lire une demande de `client1`, et un client ne peut ni décider ni voir le tableau (403).

```powershell
$jeton = (Invoke-RestMethod -Method Post "http://localhost:8180/realms/ebank/protocol/openid-connect/token" -Body @{grant_type="password"; client_id="ebank-tests"; username="client2"; password="demo1234"}).access_token
curl.exe -i -H "Authorization: Bearer $jeton" http://localhost:9999/api/credits/REFERENCE_DE_CLIENT1
curl.exe -i -H "Authorization: Bearer $jeton" http://localhost:9999/api/credits/tableau-de-bord
```

5. Fermer la fenêtre `notification-service`, traiter une demande, relancer le service : la notification arrive.
6. Rejouer la première décision, puis vérifier que le nombre de notifications n'a pas changé :

```powershell
docker compose exec kafka sh -c "/opt/kafka/bin/kafka-console-consumer.sh --bootstrap-server localhost:9092 --topic credit.decisions --from-beginning --max-messages 1 --property print.key=true | /opt/kafka/bin/kafka-console-producer.sh --bootstrap-server localhost:9092 --topic credit.decisions --property parse.key=true"
```

## Captures d'écran

_À ajouter pendant la démonstration._
