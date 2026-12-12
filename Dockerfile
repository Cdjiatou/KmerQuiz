# ── ÉTAPE 1 : Compilation (Build) ────────────────────────────────────────────
FROM eclipse-temurin:17-jdk-alpine AS build
WORKDIR /app


# Copier le wrapper Maven et le pom.xml pour mettre en cache les dépendances
COPY .mvn/ .mvn
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw dependency:go-offline -B


# Copier le code source et générer le JAR (les tests sont lancés avant le build Docker)
COPY src ./src
RUN ./mvnw clean package -DskipTests



# ── ÉTAPE 2 : Exécution (Runtime léger) ──────────────────────────────────────
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Sécurité : exécuter l'application avec un utilisateur non-root
RUN addgroup -S appgroup && adduser -S appuser -G appgroup
USER appuser

# Copier uniquement le JAR généré à l'étape 1
COPY --from=build /app/target/kmerquiz-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8086

ENTRYPOINT ["java", "-jar", "app.jar"]
