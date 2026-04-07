# ─── Étape 1 : Build avec Maven ──────────────────────────────────────
# On utilise une image Maven pour compiler le projet
FROM maven:3.9-eclipse-temurin-17 AS builder

WORKDIR /app

# Copie d'abord le pom.xml (pour profiter du cache Docker)
COPY pom.xml .
RUN mvn dependency:go-offline -q

# Copie le code source et compile
COPY src ./src
RUN mvn package -DskipTests -q

# ─── Étape 2 : Image finale légère ───────────────────────────────────
# L'image finale ne contient que le JRE (pas Maven, pas les sources)
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

# Copie le .jar compilé depuis l'étape précédente
COPY --from=builder /app/target/tickethotel-1.0.0.jar app.jar

# Port exposé
EXPOSE 8080

# Démarre l'application
ENTRYPOINT ["java", "-jar", "app.jar"]
