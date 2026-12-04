FROM maven:3.9.15-eclipse-temurin-21 AS build

WORKDIR /workspace
ARG MODULE
COPY . .

RUN mvn -B -ntp -pl "${MODULE}" -am -DskipTests package \
    && mkdir -p /out \
    && artifact="$(find "${MODULE}/target" -maxdepth 1 -type f -name '*.jar' ! -name '*.jar.original' -print -quit)" \
    && test -n "$artifact" \
    && cp "$artifact" /out/app.jar

FROM eclipse-temurin:21-jre-jammy

WORKDIR /app
RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/* \
    && useradd --system --uid 10001 --create-home app
COPY --from=build --chown=app:app /out/app.jar /app/app.jar
USER app

ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75.0", "-jar", "/app/app.jar"]
