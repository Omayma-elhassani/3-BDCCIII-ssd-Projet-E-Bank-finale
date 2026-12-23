<div align="center">

# E-Bank

### Parcours sécurisé de demande de crédit, depuis Angular et Telegram

![Java](https://img.shields.io/badge/Java-21-e76f00)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.7-6db33f)
![Angular](https://img.shields.io/badge/Angular-21-c3002f)
![Kafka](https://img.shields.io/badge/Kafka-3.9-231f20)
![Keycloak](https://img.shields.io/badge/Keycloak-26-4d4d4d)
![MCP](https://img.shields.io/badge/Telegram-MCP-26a5e4)

</div>

| | |
|---|---|
| **Module** | Projet E-Bank, travail complémentaire en groupe |
| **Encadrant** | Pr. Mohamed YOUSSFI |
| **Groupe** | _à compléter_ |
| **Membres** | Omayma EL HASSANI, _à compléter_ |

## Sommaire

1. [Présentation](#1-présentation)
2. [Exigences couvertes](#2-exigences-couvertes)
3. [Architecture](#3-architecture)
4. [Parcours de dépôt](#4-parcours-de-dépôt)
5. [Événements Kafka](#5-événements-kafka)
6. [Sécurité](#6-sécurité)
7. [Lancement](#7-lancement)
8. [Démonstration](#8-démonstration)
9. [Scénarios à tester](#9-scénarios-à-tester)
10. [API](#10-api)
11. [Limites et améliorations](#11-limites-et-améliorations)

---

## 1. Présentation

Un client dépose une demande de crédit depuis l'application Angular ou depuis un chatbot Telegram, et reçoit une
référence. Un conseiller l'accepte ou la refuse avec un motif. Le client voit alors le nouveau statut et reçoit une
notification.

Les deux canaux utilisent le même microservice, les mêmes règles et la même identité vérifiée.

| Règle | Valeur |
|---|---|
| Montant | de 1 000 à 1 000 000 MAD |
| Durée | de 6 à 300 mois |
| Statuts | En attente, Acceptée, Refusée |
| Décision | définitive, avec un motif obligatoire |

## 2. Exigences couvertes

| Exigence de l'énoncé | Réalisation | Preuve |
|---|---|---|
| Microservice de crédit avec sa propre base, exposé par la gateway | `credit-service`, base H2 | [8.1](#81-services-et-tests) |
| Dépôt depuis Angular avec confirmation et référence | Formulaire, récapitulatif, référence `DC-...` | [8.2](#82-dépôt-depuis-angular) |
| Dépôt depuis Telegram via MCP | Liaison par code, confirmation « oui », outil MCP | [8.3](#83-dépôt-depuis-telegram) |
| Échange interrompu sans demande créée | Rien n'est transmis avant « oui » | [8.4](#84-dépôt-telegram-interrompu) |
| Décision du conseiller avec motif | Page Demandes | [8.5](#85-traitement-par-le-conseiller) |
| Tableau de bord avec filtre sur la période | Trois compteurs et délai moyen | [8.5](#85-traitement-par-le-conseiller) |
| Événements Kafka à la création et à la décision | Envoi après l'enregistrement, clé = référence | [5](#5-événements-kafka) |
| Notifications consultables, sans doublon | `notification-service`, `eventId` unique | [8.6](#86-suivi-côté-client) |
| Droits appliqués côté serveur | Keycloak, OAuth 2.0, Spring Security | [8.7](#87-droits-contrôlés-côté-serveur) |
| Extension au choix | Journal d'audit, et suivi des demandes par Telegram | [8.8](#88-extension--journal-daudit) |

## 3. Architecture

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
    bot --> mcp{{Outils MCP}}
    mcp --> credit
    credit -- "credit.depots / credit.decisions" --> kafka[(Kafka :9092)]
    kafka -- "décisions" --> notif
    kafka -- "dépôts et décisions" --> audit
```

| Module | Port | Rôle |
|---|---|---|
| `discovery-service` | 8761 | Annuaire Eureka |
| `gateway-service` | 9999 | Point d'entrée unique des API |
| `customer-service` | 8056 | Fiches des clients |
| `ebank-service` | 8057 | Comptes bancaires |
| `credit-service` | 8058 | Demandes, décisions, tableau de bord, liaison Telegram, serveur MCP |
| `notification-service` | 8059 | Notifications créées à partir des décisions |
| `audit-service` | 8060 | Historique des dépôts et des décisions |
| `ebank-bot` | aucun | Chatbot Telegram et client MCP |
| `angular-front` | 4200 | Interface du client et du conseiller |

Keycloak (8180) et Kafka (9092) sont lancés par Docker Compose.

## 4. Parcours de dépôt

```mermaid
sequenceDiagram
    actor C as Client
    participant A as Angular
    participant T as Bot Telegram
    participant S as credit-service
    participant K as Kafka

    Note over C,S: Dépôt depuis Angular
    C->>A: montant et durée
    A->>C: récapitulatif
    C->>A: confirmation
    A->>S: POST /api/credits (jeton du client, via la gateway)
    S-->>A: référence

    Note over C,S: Dépôt depuis Telegram
    C->>A: génère un code de liaison
    C->>T: /lier CODE
    T->>S: MCP lier_compte
    C->>T: /credit, montant, durée
    T->>C: récapitulatif
    C->>T: oui
    T->>S: MCP deposer_demande (jeton du bot)
    S-->>T: référence

    S->>K: événement de dépôt, après l'enregistrement
```

| Commande du bot | Effet |
|---|---|
| `/lier CODE` | Lie le compte Telegram au client. Le code sert une fois et expire après 10 minutes. |
| `/credit` | Demande le montant et la durée, puis une confirmation |
| `/demandes` | Affiche le statut des demandes du client |
| `/annuler` | Abandonne la saisie |

Le bot suit un dialogue guidé, sans modèle de langage : la saisie et la confirmation sont donc toujours traitées de la même façon.

## 5. Événements Kafka

| Topic | Publié | Consommé par |
|---|---|---|
| `credit.depots` | après l'enregistrement du dépôt | `audit-service` |
| `credit.decisions` | après l'enregistrement de la décision | `notification-service`, `audit-service` |

| Paramètre | Valeur |
|---|---|
| Broker | `localhost:9092` |
| Clé | référence de la demande |
| Groupes | `notification-service` et `audit-service`, indépendants |
| Premier démarrage | lecture depuis le début (`auto-offset-reset: earliest`) |

**Pas de doublon :** chaque événement a un `eventId`. Le consommateur vérifie s'il l'a déjà traité, et une contrainte
unique en base bloque une deuxième création.

## 6. Sécurité

- Angular se connecte à Keycloak avec OpenID Connect et PKCE.
- Chaque microservice vérifie lui-même le jeton et les rôles.
- L'identité du client vient du jeton, jamais du formulaire.
- Le bot a son propre compte de service. Seul le rôle `BOT` accède à `/mcp`, et aucun outil ne permet de prendre une décision.
- Le token Telegram est dans `ebank-bot/secrets.properties`, un fichier ignoré par Git.

| Action | Client | Conseiller |
|---|:---:|:---:|
| Déposer une demande | ✅ | ❌ |
| Consulter ses propres demandes | ✅ | ❌ |
| Consulter toutes les demandes | ❌ | ✅ |
| Accepter ou refuser | ❌ | ✅ |
| Voir le tableau de bord et l'historique | ❌ | ✅ |

## 7. Lancement

**Prérequis :** Windows, JDK 21 (`JAVA_HOME`), Docker Desktop, Node.js 20.19+, 22.12+ ou 24+.

**1. Configurer le bot.** Créer un bot avec [@BotFather](https://t.me/BotFather), puis :

```powershell
Copy-Item ebank-bot\secrets.properties.example ebank-bot\secrets.properties
notepad ebank-bot\secrets.properties
```

Coller le token complet après `telegram.token=`.

**2. Lancer les tests, puis tous les services.**

```powershell
.\mvnw.cmd test
.\demarrer.cmd
```

**3. Ouvrir** http://localhost:4200. Le port 4200 doit être libre, car c'est le seul accepté par Keycloak.

| Compte de démonstration | Rôle | Mot de passe local |
|---|---|---|
| `client1` | CLIENT | `demo1234` |
| `client2` | CLIENT | `demo1234` |
| `conseiller1` | CONSEILLER | `demo1234` |

Le realm `ebank` est importé depuis `keycloak/ebank-realm.json` à la création du conteneur. Toutes les données sont fictives.

## 8. Démonstration

### 8.1 Services et tests

Tous les modules compilent et leurs tests passent.

![Résultat Maven : BUILD SUCCESS](docs/captures/01-tests-maven.png)

La gateway et les cinq microservices sont actifs dans Eureka.

![Services actifs dans Eureka](docs/captures/08-eureka.png)

### 8.2 Dépôt depuis Angular

`client1` voit uniquement ses propres comptes.

![Page Mes comptes](docs/captures/02-mes-comptes.png)

Il saisit le montant et la durée. Un récapitulatif s'affiche avant la confirmation.

![Formulaire de demande de crédit](docs/captures/03-demander-un-credit.png)

La demande reçoit la référence `DC-7B0FF082-5E97` et le statut « En attente ».

![Demande déposée depuis Angular](docs/captures/04-mes-demandes.png)

### 8.3 Dépôt depuis Telegram

Le client connecté génère un code dans Angular.

![Code de liaison Telegram](docs/captures/05-lier-telegram.png)

<table>
<tr>
<td width="50%" valign="top"><b>Liaison du compte</b><br/><br/><img src="docs/captures/06-telegram-compte-lie.png" alt="Le bot confirme la liaison du compte"/></td>
<td width="50%" valign="top"><b>Dépôt après confirmation</b><br/><br/><img src="docs/captures/07-telegram-depot.png" alt="Dépôt de la demande DC-05EF11BF-D863"/></td>
</tr>
</table>

Les demandes des deux canaux apparaissent dans l'espace Angular du client.

![Les deux demandes dans l'espace client](docs/captures/09-client-deux-canaux.png)

### 8.4 Dépôt Telegram interrompu

Le client annule après le récapitulatif, sans confirmer.

<img src="docs/captures/19-telegram-annule.png" width="50%" alt="Saisie annulée dans Telegram"/>

Aucune demande de 7 000 MAD n'apparaît dans son espace.

![Aucune nouvelle demande dans l'espace client](docs/captures/20-aucune-demande-creee.png)

### 8.5 Traitement par le conseiller

Le conseiller retrouve les deux demandes, avec leur canal de dépôt.

![Les deux demandes dans l'interface conseiller](docs/captures/10-conseiller-demandes.png)

Il traite celle de Telegram. Le motif est obligatoire.

![Traitement de la demande DC-05EF11BF-D863](docs/captures/12-traiter-demande.png)

Le tableau de bord avant la décision :

![Tableau de bord avant la décision](docs/captures/11-tableau-avant-decision.png)

Et après la décision :

![Tableau de bord après la décision](docs/captures/13-tableau-apres-decision.png)

### 8.6 Suivi côté client

Le client voit la décision et son motif.

![Demande acceptée dans l'espace client](docs/captures/15-client-statut-accepte.png)

`notification-service` a consommé l'événement et créé la notification.

![Notification de décision](docs/captures/16-notification.png)

### 8.7 Droits contrôlés côté serveur

`client2` ne peut ni lire une demande de `client1`, ni prendre une décision.

![Refus 403 pour client2 : lecture et décision](docs/captures/18-refus-403-client2.png)

Il ne peut pas non plus appeler l'API du tableau de bord.

![Refus 403 du tableau de bord pour un client](docs/captures/17-refus-403-tableau.png)

### 8.8 Extension : journal d'audit

`audit-service` conserve le dépôt et la décision, consultables par référence.

![Historique de la demande DC-05EF11BF-D863](docs/captures/14-historique-audit.png)

La commande `/demandes` du bot permet aussi au client de suivre ses demandes depuis Telegram.

### Captures restantes

- [ ] Notification reçue après le redémarrage du consommateur
- [ ] Événement rejoué sans doublon

## 9. Scénarios à tester

| N° | Scénario | Résultat attendu |
|:---:|---|---|
| 1 | Avec `client1`, déposer une demande dans Angular et une autre dans Telegram | Deux références, deux demandes en attente |
| 2 | Avec `conseiller1`, traiter la demande de Telegram | Statut, tableau de bord et notification mis à jour |
| 3 | Dans Telegram, saisir une demande puis envoyer `/annuler` | Aucune demande créée |
| 4 | Avec `client2`, appeler les API de `client1` et du conseiller | Erreur 403 |
| 5 | Arrêter `notification-service`, traiter une demande, relancer le service | La notification arrive après le redémarrage |
| 6 | Rejouer un événement de décision | Aucune notification en double |

<details>
<summary><b>Commandes du scénario 4</b></summary>

```powershell
$jeton = (Invoke-RestMethod -Method Post "http://localhost:8180/realms/ebank/protocol/openid-connect/token" -Body @{grant_type="password"; client_id="ebank-tests"; username="client2"; password="demo1234"}).access_token
curl.exe -s -o NUL -w "lecture : %{http_code}\n" -H "Authorization: Bearer $jeton" http://localhost:9999/api/credits/REFERENCE_DE_CLIENT1
curl.exe -s -o NUL -w "decision : %{http_code}\n" -X POST -H "Authorization: Bearer $jeton" http://localhost:9999/api/credits/REFERENCE_DE_CLIENT1/decision
curl.exe -s -o NUL -w "tableau : %{http_code}\n" -H "Authorization: Bearer $jeton" http://localhost:9999/api/credits/tableau-de-bord
```

</details>

<details>
<summary><b>Commandes du scénario 5</b></summary>

Fermer la fenêtre `notification-service`, traiter une demande, puis :

```powershell
cd notification-service
java -jar target\notification-service-1.0.0.jar
```

</details>

<details>
<summary><b>Commande du scénario 6</b></summary>

```powershell
docker compose exec kafka sh -c "/opt/kafka/bin/kafka-console-consumer.sh --bootstrap-server localhost:9092 --topic credit.decisions --from-beginning --max-messages 1 --property print.key=true | /opt/kafka/bin/kafka-console-producer.sh --bootstrap-server localhost:9092 --topic credit.decisions --property parse.key=true"
```

</details>

## 10. API

Toutes les API passent par la gateway : `http://localhost:9999`.

| Méthode | Chemin | Rôle |
|---|---|---|
| POST | `/api/credits` | CLIENT |
| GET | `/api/credits/mes-demandes` | CLIENT |
| GET | `/api/credits/{reference}` | propriétaire ou CONSEILLER |
| GET | `/api/credits?statut=EN_ATTENTE` | CONSEILLER |
| POST | `/api/credits/{reference}/decision` | CONSEILLER |
| GET | `/api/credits/tableau-de-bord?du=2026-12-01&au=2026-12-31` | CONSEILLER |
| POST | `/api/telegram/code` | CLIENT |
| GET | `/api/telegram/lien` | CLIENT |
| GET | `/api/notifications` | CLIENT |
| GET | `/api/audit/{reference}` | CONSEILLER |
| GET | `/api/comptes/mes-comptes` | CLIENT |
| GET | `/api/comptes` | CONSEILLER |
| GET | `/api/clients/moi` | CLIENT |
| GET | `/api/clients` | CONSEILLER |

| Outil MCP (`credit-service`, `/mcp`) | Rôle |
|---|---|
| `lier_compte` | BOT |
| `deposer_demande` | BOT |
| `suivre_demandes` | BOT |

## 11. Limites et améliorations

| Limite actuelle | Amélioration possible |
|---|---|
| Si Kafka est arrêté pendant un dépôt, la demande est enregistrée mais l'événement est perdu | Patron « outbox » : garder l'événement en base jusqu'à son envoi |
| Une saisie Telegram en cours est perdue si le bot redémarre | Enregistrer les saisies en base |
| Les bases H2 sont des fichiers locaux | PostgreSQL, une base par service |
| Les services Java se lancent hors de Docker | Une image Docker par service |

---

<div align="center">

Projet réalisé dans le cadre du module du Pr. Mohamed YOUSSFI.

</div>
