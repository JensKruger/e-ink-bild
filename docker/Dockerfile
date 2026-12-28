FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /build
COPY pom.xml .
RUN mvn -B -ntp dependency:go-offline
COPY src src
RUN mvn -B -ntp package -DskipTests

FROM eclipse-temurin:25-jre
# Java2D braucht fontconfig und mindestens eine Schrift, sonst schlägt das Zeichnen von Text fehl.
RUN apt-get update \
    && apt-get install -y --no-install-recommends fontconfig fonts-dejavu-core \
    && rm -rf /var/lib/apt/lists/*
WORKDIR /app
COPY --from=build /build/target/e-ink-bild.jar app.jar
USER nobody
EXPOSE 9001
ENTRYPOINT ["java", "-Djava.awt.headless=true", "-jar", "app.jar"]
