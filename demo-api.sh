#!/bin/bash
# =============================================================
# TicketHotel — Script de démonstration complet de l'API
#
# Ce script montre tout le flux : de la création d'un hôtel
# jusqu'à la résolution d'un ticket avec commentaires.
#
# Prérequis : curl installé, application démarrée sur port 8080
# Usage     : chmod +x demo-api.sh && ./demo-api.sh
# =============================================================

BASE_URL="http://localhost:8080"

# Couleurs pour la lisibilité
GREEN='\033[0;32m'
BLUE='\033[0;34m'
YELLOW='\033[1;33m'
NC='\033[0m' # Pas de couleur

separator() { echo -e "\n${YELLOW}═══════════════════════════════════════${NC}"; }
step()      { echo -e "\n${BLUE}▶ $1${NC}"; }
ok()        { echo -e "${GREEN}✓ $1${NC}"; }

separator
echo -e "${GREEN}  TicketHotel — Démonstration complète de l'API${NC}"
separator

# ─── ÉTAPE 1 : Login SUPER_ADMIN ──────────────────────────────────────────
step "1. Login en tant que SUPER_ADMIN"
SUPER_RESPONSE=$(curl -s -X POST "$BASE_URL/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"email":"superadmin@tickethotel.com","password":"Admin1234!"}')

SUPER_TOKEN=$(echo $SUPER_RESPONSE | grep -o '"token":"[^"]*"' | cut -d'"' -f4)
echo "Token reçu : ${SUPER_TOKEN:0:40}..."
ok "SUPER_ADMIN connecté"

# ─── ÉTAPE 2 : Créer un hôtel ─────────────────────────────────────────────
separator
step "2. Créer l'Hôtel du Lac (plan PRO - 99€/mois)"
HOTEL_RESPONSE=$(curl -s -X POST "$BASE_URL/hotels" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $SUPER_TOKEN" \
  -d '{
    "name": "Hôtel du Lac",
    "email": "contact@hoteldulac.fr",
    "phone": "01 23 45 67 89",
    "address": "12 Rue du Lac, 75001 Paris",
    "planId": 2
  }')

HOTEL_ID=$(echo $HOTEL_RESPONSE | grep -o '"id":[0-9]*' | head -1 | cut -d':' -f2)
echo "Hôtel créé avec ID : $HOTEL_ID"
echo "Réponse : $(echo $HOTEL_RESPONSE | python3 -m json.tool 2>/dev/null || echo $HOTEL_RESPONSE)"
ok "Hôtel créé avec abonnement PRO"

# ─── ÉTAPE 3 : Créer un HOTEL_ADMIN ───────────────────────────────────────
separator
step "3. Créer l'administrateur de l'hôtel"
ADMIN_RESPONSE=$(curl -s -X POST "$BASE_URL/hotels/$HOTEL_ID/users" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $SUPER_TOKEN" \
  -d '{
    "firstName": "Marie",
    "lastName": "Dupont",
    "email": "marie.dupont@hoteldulac.fr",
    "password": "Admin1234!",
    "role": "HOTEL_ADMIN"
  }')
echo $ADMIN_RESPONSE | python3 -m json.tool 2>/dev/null || echo $ADMIN_RESPONSE
ok "HOTEL_ADMIN créé"

# ─── ÉTAPE 4 : Login HOTEL_ADMIN ──────────────────────────────────────────
separator
step "4. Login en tant que HOTEL_ADMIN"
ADMIN_LOGIN=$(curl -s -X POST "$BASE_URL/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"email":"marie.dupont@hoteldulac.fr","password":"Admin1234!"}')

ADMIN_TOKEN=$(echo $ADMIN_LOGIN | grep -o '"token":"[^"]*"' | cut -d'"' -f4)
ok "HOTEL_ADMIN connecté"

# ─── ÉTAPE 5 : Créer un technicien ────────────────────────────────────────
separator
step "5. Créer un technicien"
TECH_RESPONSE=$(curl -s -X POST "$BASE_URL/hotels/$HOTEL_ID/users" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  -d '{
    "firstName": "Pierre",
    "lastName": "Martin",
    "email": "pierre.martin@hoteldulac.fr",
    "password": "Tech1234!",
    "role": "TECHNICIAN"
  }')

TECH_ID=$(echo $TECH_RESPONSE | grep -o '"id":[0-9]*' | head -1 | cut -d':' -f2)
echo "Technicien créé avec ID : $TECH_ID"
ok "Technicien créé"

# ─── ÉTAPE 6 : Inscription client ─────────────────────────────────────────
separator
step "6. Inscription d'un client (auto-inscription)"
CLIENT_RESPONSE=$(curl -s -X POST "$BASE_URL/auth/register/client" \
  -H "Content-Type: application/json" \
  -d "{
    \"firstName\": \"Jean\",
    \"lastName\": \"Bernard\",
    \"email\": \"jean.bernard@gmail.com\",
    \"password\": \"Client1234!\",
    \"hotelId\": $HOTEL_ID
  }")

CLIENT_TOKEN=$(echo $CLIENT_RESPONSE | grep -o '"token":"[^"]*"' | cut -d'"' -f4)
ok "Client inscrit et connecté"

# ─── ÉTAPE 7 : Créer un ticket ────────────────────────────────────────────
separator
step "7. Le client crée un ticket"
TICKET_RESPONSE=$(curl -s -X POST "$BASE_URL/tickets" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $CLIENT_TOKEN" \
  -d '{
    "title": "Climatisation en panne - Chambre 204",
    "description": "La climatisation ne fonctionne plus depuis ce matin. Il fait 30°C dans la chambre."
  }')

TICKET_ID=$(echo $TICKET_RESPONSE | grep -o '"id":[0-9]*' | head -1 | cut -d':' -f2)
echo "Ticket créé avec ID : $TICKET_ID, statut : OPEN"
ok "Ticket créé (statut: OPEN)"

# ─── ÉTAPE 8 : Assigner le ticket ─────────────────────────────────────────
separator
step "8. L'admin assigne le ticket au technicien"
curl -s -X PATCH "$BASE_URL/tickets/$TICKET_ID/assign" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  -d "{\"technicianId\": $TECH_ID}" | python3 -m json.tool 2>/dev/null
ok "Ticket assigné (statut: ASSIGNED)"

# ─── ÉTAPE 9 : Login technicien ───────────────────────────────────────────
separator
step "9. Login du technicien"
TECH_LOGIN=$(curl -s -X POST "$BASE_URL/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"email":"pierre.martin@hoteldulac.fr","password":"Tech1234!"}')

TECH_TOKEN=$(echo $TECH_LOGIN | grep -o '"token":"[^"]*"' | cut -d'"' -f4)
ok "Technicien connecté"

# ─── ÉTAPE 10 : Prise en charge ───────────────────────────────────────────
separator
step "10. Le technicien prend en charge"
curl -s -X PATCH "$BASE_URL/tickets/$TICKET_ID/status" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TECH_TOKEN" \
  -d '{"status": "IN_PROGRESS"}'
ok "Ticket en cours (statut: IN_PROGRESS)"

# ─── ÉTAPE 11 : Commentaires ──────────────────────────────────────────────
separator
step "11. Le technicien commente le ticket"
curl -s -X POST "$BASE_URL/tickets/$TICKET_ID/comments" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TECH_TOKEN" \
  -d '{"content": "Intervention en cours. Le compresseur de la clim est HS, pièce commandée."}'
ok "Commentaire ajouté"

step "11b. Le client répond"
curl -s -X POST "$BASE_URL/tickets/$TICKET_ID/comments" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $CLIENT_TOKEN" \
  -d '{"content": "Merci pour lintervention rapide. Pouvez-vous estimer le délai ?"}'
ok "Réponse client ajoutée"

# ─── ÉTAPE 12 : Résolution ────────────────────────────────────────────────
separator
step "12. Le technicien résout le ticket"
curl -s -X PATCH "$BASE_URL/tickets/$TICKET_ID/status" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TECH_TOKEN" \
  -d '{"status": "RESOLVED"}'
ok "Ticket résolu (statut: RESOLVED)"

# ─── ÉTAPE 13 : Clôture par l'admin ──────────────────────────────────────
separator
step "13. L'admin clôture le ticket"
curl -s -X PATCH "$BASE_URL/tickets/$TICKET_ID/status" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  -d '{"status": "CLOSED"}'
ok "Ticket fermé (statut: CLOSED)"

# ─── ÉTAPE 14 : Reporting ─────────────────────────────────────────────────
separator
step "14. L'admin consulte le rapport"
curl -s -X GET "$BASE_URL/reports/summary" \
  -H "Authorization: Bearer $ADMIN_TOKEN" | python3 -m json.tool 2>/dev/null

separator
echo -e "${GREEN}  Démonstration terminée avec succès !${NC}"
echo ""
echo "Swagger UI : http://localhost:8080/swagger-ui.html"
echo "pgAdmin    : http://localhost:5050"
separator
