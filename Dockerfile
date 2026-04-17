# Dockerfile — Rubrica (build + runtime)
#
# Stage 1 (builder): compila il progetto e produce Rubrica.jar tramite Maven.
# Stage 2 (runtime): immagine minimale JRE per l'esecuzione.
#
# La GUI Swing richiede un display X11. In esecuzione locale Linux basta
# montare il socket X e passare DISPLAY — vedi docker-compose.yml.
# In ambienti headless (CI) usare il profilo Maven "headless" per i test.

# ─── Stage 1: build ───────────────────────────────────────────────────────────
FROM maven:3.9-eclipse-temurin-21-alpine AS builder

WORKDIR /build

# Copia prima solo il pom.xml per sfruttare la cache dei layer Maven:
# il download delle dipendenze viene rieseguito solo se pom.xml cambia.
COPY pom.xml .
RUN mvn dependency:go-offline -q

# Copia il resto del sorgente e compila
COPY src ./src
COPY src/main/resources ./src/main/resources
RUN mvn package -DskipTests -q

# ─── Stage 2: runtime ─────────────────────────────────────────────────────────
# eclipse-temurin:21-jre-jammy (Ubuntu 22.04) ha le librerie glibc e X11 client
# necessarie per AWT/Swing. Alpine (musl) causa HeadlessException anche con DISPLAY.
FROM eclipse-temurin:21-jre-jammy AS runtime

# Librerie X11 client minimali per Swing/AWT + Xvfb
RUN apt-get update -q && \
    apt-get install -y --no-install-recommends \
        libx11-6 libxext6 libxrender1 libxtst6 libxi6 libxrandr2 \
        fonts-dejavu-core xvfb xauth x11-apps && \
    rm -rf /var/lib/apt/lists/*

WORKDIR /app

# Copia solo il JAR prodotto dallo stage di build
COPY --from=builder /build/target/Rubrica.jar Rubrica.jar

# Il file di persistenza viene creato nella stessa directory del JAR.
# Per renderlo persistente tra i riavvii, montare un volume su /app.
VOLUME ["/app"]

ENTRYPOINT ["/bin/bash", "-c", "export DISPLAY=\"${DISPLAY:-:0}\"; java -jar Rubrica.jar"]
