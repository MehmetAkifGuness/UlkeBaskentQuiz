FROM node:24-bookworm-slim AS web
WORKDIR /web
COPY dunya_ulkeleri_web/package.json dunya_ulkeleri_web/package-lock.json ./
RUN npm ci --no-audit --no-fund
COPY dunya_ulkeleri_web/index.html dunya_ulkeleri_web/tsconfig.json dunya_ulkeleri_web/vite.config.ts ./
COPY dunya_ulkeleri_web/src ./src
COPY dunya_ulkeleri_web/public ./public
ARG VITE_GOOGLE_CLIENT_ID
RUN npm run build

FROM maven:3.9.11-eclipse-temurin-21 AS build
WORKDIR /workspace/DunyaUlkeleri
COPY DunyaUlkeleri/pom.xml .
COPY DunyaUlkeleri/src ./src
COPY --from=web /web/dist /workspace/dunya_ulkeleri_web/dist
RUN mvn -q -Dweb.skipBuild=true -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /workspace/DunyaUlkeleri/target/DunyaUlkeleri-0.0.1-SNAPSHOT.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
