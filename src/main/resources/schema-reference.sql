-- =====================================================================
-- TicketHotel — Schéma de référence PostgreSQL
-- Ce fichier est DOCUMENTAIRE uniquement.
-- Spring Boot (JPA/Hibernate) crée et met à jour les tables
-- automatiquement grâce à : spring.jpa.hibernate.ddl-auto=update
-- =====================================================================

-- Nettoyage (utile pour reset dev)
-- DROP SCHEMA public CASCADE; CREATE SCHEMA public;

-- ─── Plans d'abonnement ──────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS subscription_plans (
    id                   BIGSERIAL PRIMARY KEY,
    name                 VARCHAR(50)  NOT NULL UNIQUE,   -- BASIC, PRO, ENTERPRISE
    price                DECIMAL(8,2) NOT NULL,
    max_users            INTEGER      NOT NULL,          -- -1 = illimité
    max_technicians      INTEGER      NOT NULL,          -- -1 = illimité
    max_tickets_per_month INTEGER     NOT NULL,          -- -1 = illimité
    advanced_reporting   BOOLEAN      NOT NULL DEFAULT false
);

-- ─── Hôtels (tenants) ────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS hotels (
    id          BIGSERIAL    PRIMARY KEY,
    name        VARCHAR(255) NOT NULL,
    email       VARCHAR(255) NOT NULL UNIQUE,
    phone       VARCHAR(50),
    address     TEXT,
    active      BOOLEAN      NOT NULL DEFAULT true,
    created_at  TIMESTAMP    NOT NULL DEFAULT NOW()
);

-- ─── Abonnements hôtel ───────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS hotel_subscriptions (
    id         BIGSERIAL   PRIMARY KEY,
    hotel_id   BIGINT      NOT NULL REFERENCES hotels(id),
    plan_id    BIGINT      NOT NULL REFERENCES subscription_plans(id),
    status     VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',  -- ACTIVE | EXPIRED | SUSPENDED
    start_date DATE        NOT NULL,
    end_date   DATE        NOT NULL,
    CONSTRAINT chk_status CHECK (status IN ('ACTIVE', 'EXPIRED', 'SUSPENDED'))
);

-- ─── Utilisateurs ────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS users (
    id          BIGSERIAL    PRIMARY KEY,
    email       VARCHAR(255) NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,           -- BCrypt hash
    first_name  VARCHAR(100) NOT NULL,
    last_name   VARCHAR(100) NOT NULL,
    role        VARCHAR(20)  NOT NULL,           -- SUPER_ADMIN | HOTEL_ADMIN | TECHNICIAN | CLIENT
    hotel_id    BIGINT REFERENCES hotels(id),    -- NULL pour SUPER_ADMIN
    active      BOOLEAN      NOT NULL DEFAULT true,
    created_at  TIMESTAMP    NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_role CHECK (role IN ('SUPER_ADMIN', 'HOTEL_ADMIN', 'TECHNICIAN', 'CLIENT'))
);

-- ─── Tickets ─────────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS tickets (
    id               BIGSERIAL    PRIMARY KEY,
    title            VARCHAR(255) NOT NULL,
    description      TEXT,
    status           VARCHAR(20)  NOT NULL DEFAULT 'OPEN',
    hotel_id         BIGINT       NOT NULL REFERENCES hotels(id),
    created_by_id    BIGINT       NOT NULL REFERENCES users(id),
    assigned_to_id   BIGINT REFERENCES users(id),    -- NULL si non assigné
    created_at       TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at       TIMESTAMP,
    resolved_at      TIMESTAMP,
    CONSTRAINT chk_ticket_status CHECK (
        status IN ('OPEN', 'ASSIGNED', 'IN_PROGRESS', 'RESOLVED', 'CLOSED')
    )
);

-- ─── Commentaires tickets ─────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS ticket_comments (
    id          BIGSERIAL PRIMARY KEY,
    ticket_id   BIGINT    NOT NULL REFERENCES tickets(id) ON DELETE CASCADE,
    author_id   BIGINT    NOT NULL REFERENCES users(id),
    content     TEXT      NOT NULL,
    created_at  TIMESTAMP NOT NULL DEFAULT NOW()
);

-- ─── Index (performances) ────────────────────────────────────────────
CREATE INDEX IF NOT EXISTS idx_users_hotel_id     ON users(hotel_id);
CREATE INDEX IF NOT EXISTS idx_tickets_hotel_id   ON tickets(hotel_id);
CREATE INDEX IF NOT EXISTS idx_tickets_created_by ON tickets(created_by_id);
CREATE INDEX IF NOT EXISTS idx_tickets_assigned   ON tickets(assigned_to_id);
CREATE INDEX IF NOT EXISTS idx_tickets_status     ON tickets(status);
CREATE INDEX IF NOT EXISTS idx_tickets_created_at ON tickets(created_at);
CREATE INDEX IF NOT EXISTS idx_comments_ticket    ON ticket_comments(ticket_id);
CREATE INDEX IF NOT EXISTS idx_sub_hotel_status   ON hotel_subscriptions(hotel_id, status);

-- ─── Données initiales ────────────────────────────────────────────────
INSERT INTO subscription_plans (name, price, max_users, max_technicians, max_tickets_per_month, advanced_reporting)
VALUES
    ('BASIC',       49.00,   5,   2,  100, false),
    ('PRO',         99.00,  20,  10,   -1, false),
    ('ENTERPRISE', 199.00,  -1,  -1,   -1, true)
ON CONFLICT (name) DO NOTHING;

-- ─── Vue utile pour pgAdmin ───────────────────────────────────────────
CREATE OR REPLACE VIEW v_ticket_summary AS
SELECT
    h.name          AS hotel_name,
    t.id            AS ticket_id,
    t.title,
    t.status,
    t.created_at,
    CONCAT(u_creator.first_name, ' ', u_creator.last_name) AS created_by,
    CONCAT(u_tech.first_name, ' ', u_tech.last_name)       AS assigned_to,
    sp.name         AS plan_name
FROM tickets t
JOIN hotels h           ON t.hotel_id       = h.id
JOIN users u_creator    ON t.created_by_id  = u_creator.id
LEFT JOIN users u_tech  ON t.assigned_to_id = u_tech.id
JOIN hotel_subscriptions hs ON h.id = hs.hotel_id AND hs.status = 'ACTIVE'
JOIN subscription_plans sp  ON hs.plan_id  = sp.id
ORDER BY t.created_at DESC;
