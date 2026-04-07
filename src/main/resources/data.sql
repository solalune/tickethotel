-- =============================================
-- Données initiales pour TicketHotel
-- Ce fichier est exécuté au démarrage
-- =============================================

-- Plans d'abonnement
INSERT INTO subscription_plans (id, name, price, max_users, max_technicians, max_tickets_per_month, advanced_reporting)
VALUES
  (1, 'BASIC',      49.00,  5,  2,  100,  false),
  (2, 'PRO',        99.00,  20, 10, -1,   false),
  (3, 'ENTERPRISE', 199.00, -1, -1, -1,   true)
ON CONFLICT (id) DO NOTHING;

-- Séquences (pour que les IDs ne repartent pas de 1)
SELECT setval('subscription_plans_id_seq', 10, true);
