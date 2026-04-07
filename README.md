# 🏨 TicketHotel — API Backend Java

Application SaaS multi-tenant de gestion de tickets hôteliers.

**Stack : Java 17 · Spring Boot 3.2 · PostgreSQL 16 · JWT · Docker**

---

## 🚀 Démarrage en 3 étapes

### Prérequis
| Outil | Version | Lien |
|---|---|---|
| Docker Desktop | n'importe laquelle | https://www.docker.com/products/docker-desktop |
| Java JDK | 17 ou plus | https://adoptium.net |
| Maven | 3.8+ | https://maven.apache.org |

### 1 — Lancer la base de données PostgreSQL

```bash
docker-compose up -d postgres pgadmin
```

Cela démarre :
- **PostgreSQL** sur `localhost:5432`
- **pgAdmin** (interface graphique) sur http://localhost:5050

### 2 — Lancer l'application Spring Boot

```bash
mvn spring-boot:run
```

L'application démarre sur **http://localhost:8080**

### 3 — Tester

Ouvrez **http://localhost:8080/swagger-ui.html**
→ Vous voyez toutes les routes avec la possibilité de les tester directement.

---

## 🔑 Compte SUPER_ADMIN par défaut

Créé automatiquement au premier démarrage :

| Champ    | Valeur                        |
|----------|-------------------------------|
| Email    | `superadmin@tickethotel.com`  |
| Password | `Admin1234!`                  |

> ⚠️ **Changez ce mot de passe avant de mettre en production !**

---

## 📋 Flux complet d'utilisation

Vous pouvez exécuter le script de démonstration (application démarrée) :

```bash
chmod +x demo-api.sh
./demo-api.sh
```

Ce script fait automatiquement :
1. Login SUPER_ADMIN
2. Créer un hôtel (plan PRO)
3. Créer un admin, un technicien, un client
4. Créer un ticket → assigner → traiter → résoudre → clôturer
5. Consulter le rapport

---

## 🗂️ Structure du projet

```
tickethotel/
│
├── 📄 docker-compose.yml        ← Lance PostgreSQL + pgAdmin (+ app si --profile full)
├── 📄 Dockerfile                ← Containerise l'application (optionnel)
├── 📄 demo-api.sh               ← Script de démonstration curl
├── 📄 .env.example              ← Variables d'environnement (copiez en .env)
│
└── src/
    ├── test/java/com/tickethotel/
    │   ├── service/
    │   │   ├── AuthServiceTest.java          ← Tests login
    │   │   ├── TicketServiceTest.java        ← Tests tickets + RBAC
    │   │   └── SubscriptionGuardTest.java    ← Tests limites abonnement
    │   └── controller/
    │       └── AuthControllerTest.java       ← Tests HTTP
    │
    └── main/
        ├── resources/
        │   ├── application.yml              ← Configuration (BDD, JWT...)
        │   ├── data.sql                     ← Plans initiaux (exécuté au démarrage)
        │   └── schema-reference.sql         ← Schéma SQL de référence (documentaire)
        │
        └── java/com/tickethotel/
            ├── TicketHotelApplication.java  ← Point d'entrée (main)
            │
            ├── model/                       ← Enums (rôles, statuts)
            │   ├── Role.java                    SUPER_ADMIN | HOTEL_ADMIN | TECHNICIAN | CLIENT
            │   ├── TicketStatus.java             OPEN | ASSIGNED | IN_PROGRESS | RESOLVED | CLOSED
            │   └── SubscriptionStatus.java       ACTIVE | EXPIRED | SUSPENDED
            │
            ├── entity/                      ← Tables en base de données
            │   ├── Hotel.java                   Le tenant (client SaaS)
            │   ├── HotelSubscription.java        Abonnement actif d'un hôtel
            │   ├── SubscriptionPlan.java          BASIC / PRO / ENTERPRISE
            │   ├── User.java                     Tous les utilisateurs
            │   ├── Ticket.java                   Le cœur de l'appli
            │   └── TicketComment.java            Commentaires sur tickets
            │
            ├── repository/                  ← Accès base de données (Spring Data JPA)
            │   └── *Repository.java             Requêtes SQL générées automatiquement
            │
            ├── dto/
            │   ├── request/                 ← Ce qu'on reçoit (JSON entrant + validation)
            │   └── response/                ← Ce qu'on renvoie (JSON sortant)
            │
            ├── mapper/
            │   └── EntityMapper.java        ← Convertit entity → DTO (jamais de fuite BDD)
            │
            ├── service/
            │   ├── SubscriptionGuard.java   ⭐ CŒUR MÉTIER : vérifie abonnements + limites
            │   ├── AuthService.java             Login, inscription
            │   ├── HotelService.java            CRUD hôtels + abonnements
            │   ├── UserService.java             CRUD utilisateurs
            │   ├── TicketService.java           Cycle de vie des tickets
            │   └── ReportService.java           Statistiques (conditionné au plan)
            │
            ├── controller/                  ← Routes HTTP (API REST)
            │   ├── AuthController.java          POST /auth/login, /auth/register/client
            │   ├── HotelController.java         POST /hotels, GET /hotels, PATCH /subscriptions
            │   ├── UserController.java          POST|GET|PATCH /hotels/{id}/users
            │   ├── TicketController.java        POST|GET|PATCH /tickets
            │   └── ReportController.java        GET /reports/summary, /reports/tickets
            │
            ├── security/
            │   ├── JwtUtil.java             Génère + valide les tokens JWT
            │   ├── JwtAuthFilter.java        Filtre HTTP : lit le token à chaque requête
            │   └── UserPrincipal.java        Utilisateur connecté (injecté dans controllers)
            │
            ├── config/
            │   ├── SecurityConfig.java       Routes publiques vs. protégées
            │   ├── SwaggerConfig.java        Documentation API + bouton Authorize JWT
            │   └── DataInitializer.java      Crée le SUPER_ADMIN au 1er démarrage
            │
            └── exception/
                ├── ApiException.java         Exception métier avec code HTTP
                └── GlobalExceptionHandler    Transforme les exceptions en JSON propre
```

---

## 🔒 Sécurité — Règles RBAC

Chaque requête vérifie dans l'ordre :

```
1. Token JWT valide ?
2. Rôle autorisé pour cette action ?
3. Même hôtel que la ressource ? (isolation multi-tenant)
4. Abonnement actif + limites du plan respectées ?
```

| Rôle         | Peut faire                                                              |
|--------------|-------------------------------------------------------------------------|
| SUPER_ADMIN  | Créer hôtels, gérer abonnements (suspend/change plan), voir tous les hôtels |
| HOTEL_ADMIN  | Gérer users de son hôtel, voir/assigner tous les tickets, rapports       |
| TECHNICIAN   | Voir ses tickets assignés, changer leur statut, commenter               |
| CLIENT       | Créer tickets, voir ses propres tickets, commenter                      |

---

## 💳 Plans d'abonnement

| Plan       | Prix  | Users | Techniciens | Tickets/mois | Reporting avancé |
|------------|-------|-------|-------------|--------------|-----------------|
| BASIC      | 49€   | 5     | 2           | 100          | ❌              |
| PRO        | 99€   | 20    | 10          | Illimité     | ❌              |
| ENTERPRISE | 199€  | ∞     | ∞           | Illimité     | ✅              |

Quand la limite est atteinte → HTTP 403 avec message explicite.
Abonnement expiré → lecture OK, écriture bloquée (HTTP 402).
Abonnement suspendu → tout bloqué (HTTP 403).

---

## 🧪 Lancer les tests

```bash
# Tous les tests
mvn test

# Avec rapport de couverture
mvn test jacoco:report
# Rapport : target/site/jacoco/index.html
```

---

## 🐘 pgAdmin — Accès graphique à la BDD

1. Ouvrez http://localhost:5050
2. Email : `admin@tickethotel.com` | Mot de passe : `admin123`
3. Clic droit sur **Servers** → **Register** → **Server**
   - **Name** : TicketHotel
   - Onglet **Connection** :
     - Host : `postgres` (nom du service Docker)
     - Port : `5432`
     - Database : `tickethotel`
     - Username : `tickethotel`
     - Password : `tickethotel123`

---

## 🐳 Déploiement complet en Docker (production)

```bash
# Lance TOUT (BDD + App + pgAdmin)
docker-compose --profile full up -d

# Voir les logs de l'appli
docker-compose logs -f app
```

---

## 📡 Routes API principales

```
Authentification
  POST  /auth/login
  POST  /auth/register/client

SuperAdmin — Hôtels & Abonnements
  POST  /hotels
  GET   /hotels
  GET   /hotels/{id}
  PATCH /hotels/subscriptions/{id}

Admin Hôtel — Utilisateurs
  POST  /hotels/{hotelId}/users
  GET   /hotels/{hotelId}/users
  PATCH /hotels/{hotelId}/users/{userId}/toggle

Tickets (tous rôles selon droits)
  POST  /tickets
  GET   /tickets
  GET   /tickets/{id}
  PATCH /tickets/{id}/assign
  PATCH /tickets/{id}/status
  POST  /tickets/{id}/comments

Reporting (HOTEL_ADMIN)
  GET   /reports/summary
  GET   /reports/tickets        ← ENTERPRISE uniquement
```

**Toute la doc interactive sur http://localhost:8080/swagger-ui.html**
