# ---- Build: WAR + PostgreSQL-Treiber ----
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build
COPY pom.xml .
COPY src ./src
RUN mvn -B -DskipTests package \
 && mvn -B dependency:copy -Dartifact=org.postgresql:postgresql:42.7.3 -DoutputDirectory=/build/jdbc

# ---- Runtime: Open Liberty ----
FROM icr.io/appcafe/open-liberty:kernel-slim-java21-openj9-ubi
COPY --chown=1001:0 src/main/liberty/config/server.xml /config/server.xml
COPY --chown=1001:0 --from=build /build/jdbc/ /config/jdbc/
COPY --chown=1001:0 --from=build /build/target/dpattern.war /config/apps/dpattern.war
RUN features.sh && configure.sh

# Render gibt den Port über $PORT vor, lokal gilt 9080.
# DB-Zugang über Umgebungsvariablen: db_host, db_port, db_name, db_user, db_password
EXPOSE 9080
ENTRYPOINT ["/bin/sh", "-c", "export http_port=${PORT:-9080}; exec /opt/ol/wlp/bin/server run defaultServer"]
