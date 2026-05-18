# =============================================================
# Stage 1: build — kompilacja i testy Maven
# =============================================================
FROM eclipse-temurin:17-jdk-alpine AS build

WORKDIR /app

# Kopiuj tylko pliki zależności najpierw — warstwa cache dla pobierania zależności
COPY pom.xml .
RUN --mount=type=cache,target=/root/.m2 \
    mvn dependency:go-offline -B 2>/dev/null || true

# Kopiuj resztę źródeł i buduj (testy są pomijane — CI je już uruchomiło)
COPY src ./src
RUN --mount=type=cache,target=/root/.m2 \
    mvn package -DskipTests -B --no-transfer-progress

# =============================================================
# Stage 2: runtime — minimalna warstwa JRE
# =============================================================
FROM eclipse-temurin:17-jre-alpine AS runtime

WORKDIR /app

# Użytkownik bez roota — dobre praktyki bezpieczeństwa
RUN addgroup -S furniture && adduser -S furniture -G furniture
USER furniture

# Skopiuj tylko zbudowany JAR ze stage'a build
COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", \
  "-XX:+UseContainerSupport", \
  "-XX:MaxRAMPercentage=75.0", \
  "-jar", "app.jar"]
