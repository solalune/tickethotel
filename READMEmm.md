# TicketHotel — Frontend

Application web SaaS de gestion de tickets hôteliers.

## 🚀 Utilisation

**Aucune installation requise.** Ouvrez simplement `index.html` dans votre navigateur.

> ⚠️ L'API backend doit tourner sur `http://localhost:8080`  
> (lancez d'abord `docker-compose up -d && mvn spring-boot:run` dans le dossier backend)

## 🔑 Comptes de démonstration

Sur la page de login, cliquez **Remplir** sur le compte voulu :

| Rôle | Email | Mot de passe |
|------|-------|--------------|
| Super Admin | superadmin@tickethotel.com | Admin1234! |
| Admin Hôtel | marie.dupont@hoteldulac.fr | Admin1234! |
| Technicien | pierre.martin@hoteldulac.fr | Tech1234! |
| Client | jean.bernard@gmail.com | Client1234! |

> Ces comptes sont créés par le script `demo-api.sh` du backend.

## 📱 Fonctionnalités par rôle

### SUPER_ADMIN
- Voir tous les hôtels avec leur abonnement
- Créer un nouvel hôtel (nom, email, plan BASIC/PRO/ENTERPRISE)
- Gérer les abonnements (changer de plan, suspendre, réactiver)

### HOTEL_ADMIN
- **Dashboard** : statistiques en temps réel + tickets récents
- **Tickets** : voir tous les tickets, filtrer, assigner aux techniciens, changer les statuts
- **Utilisateurs** : créer/désactiver des utilisateurs (clients, techniciens, admins)
- **Rapports** : métriques consolidées avec graphique de répartition

### TECHNICIAN
- Voir les tickets qui lui sont assignés
- Prendre en charge (IN_PROGRESS), marquer résolu (RESOLVED)
- Commenter les tickets

### CLIENT
- Créer des tickets d'incidents
- Voir l'avancement de ses tickets
- Commenter pour donner des infos au technicien

## 🛠️ Tech stack

- **React 18** (via CDN, sans build)
- **Babel Standalone** (transpilation JSX en navigateur)
- **CSS custom properties** (thème sombre, zéro framework CSS)
- **Google Fonts** : Syne (display) + DM Sans (body)
- **Aucune dépendance npm** — ouvre directement dans le navigateur

## 🌐 Problème CORS

Si l'API refuse les requêtes depuis le navigateur, ajoutez cette config dans `SecurityConfig.java` :

```java
@Bean
public CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration config = new CorsConfiguration();
    config.setAllowedOriginPatterns(List.of("*"));
    config.setAllowedMethods(List.of("GET","POST","PUT","PATCH","DELETE","OPTIONS"));
    config.setAllowedHeaders(List.of("*"));
    config.setAllowCredentials(true);
    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", config);
    return source;
}
```

Et ajoutez `.cors(cors -> cors.configurationSource(corsConfigurationSource()))` dans la méthode `filterChain`.
