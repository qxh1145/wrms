# Multi-stage build for CFRMS (WRMS) Spring Boot API.
# Build context: apps/api
# Tests run via `./mvnw verify` on the host / CI; image build skips tests.

FROM eclipse-temurin:25.0.5.1_2-jdk-noble AS build

WORKDIR /workspace

COPY .mvn/ .mvn/
COPY mvnw pom.xml ./

# Maven Wrapper may arrive with Windows CRLF from the checkout; normalize for Linux.
RUN sed -i 's/\r$//' mvnw && chmod +x mvnw

COPY src/ src/

RUN ./mvnw -B -DskipTests package

FROM eclipse-temurin:25.0.5.1_2-jre-noble AS runtime

RUN apt-get update \
  && apt-get install -y --no-install-recommends curl \
  && rm -rf /var/lib/apt/lists/* \
  && groupadd --system cfrms \
  && useradd --system --gid cfrms --home-dir /app --shell /usr/sbin/nologin cfrms

WORKDIR /app

COPY --from=build /workspace/target/api-0.0.1-SNAPSHOT.jar /app/app.jar

RUN mkdir -p /var/lib/cfrms/uploads \
  && chown cfrms:cfrms /app/app.jar \
  && chown -R cfrms:cfrms /var/lib/cfrms

USER cfrms

ENV JAVA_TOOL_OPTIONS="-Duser.timezone=UTC"

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
