FROM maven:3.9.6-eclipse-temurin-17 AS builder

WORKDIR /build

COPY pom.xml .
RUN mvn -B -q dependency:go-offline

COPY src ./src

RUN mvn -Dmaven.test.skip=true clean package

FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

COPY --from=builder /build/target/*.jar app.jar

EXPOSE 2067

RUN echo '#!/bin/sh' > /app/wait-for-db.sh && \
    echo 'until nc -z qa_cloud_db 5432; do' >> /app/wait-for-db.sh && \
    echo '  echo "Waiting for postgres..."' >> /app/wait-for-db.sh && \
    echo '  sleep 2' >> /app/wait-for-db.sh && \
    echo 'done' >> /app/wait-for-db.sh && \
    echo 'exec "$@"' >> /app/wait-for-db.sh && \
    chmod +x /app/wait-for-db.sh

ENTRYPOINT ["/app/wait-for-db.sh", "java", "-jar", "app.jar"]
