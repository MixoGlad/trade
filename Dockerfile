FROM maven:3.9-eclipse-temurin-21-alpine AS build

WORKDIR /app
COPY pom.xml .
RUN mvn -B -Dmaven.antrun.skip=true dependency:go-offline
COPY src ./src
RUN mvn -B -Dmaven.antrun.skip=true -DskipTests package

FROM eclipse-temurin:21-jre-alpine AS runtime

WORKDIR /app
RUN adduser -D -u 10001 appuser
COPY --from=build /app/target/stocktrade-1.0-SNAPSHOT.jar /app/app.jar
ENV JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0"
EXPOSE 8000
HEALTHCHECK --interval=30s --timeout=3s --start-period=60s --retries=3 CMD wget --spider -q http://127.0.0.1:8000/trades || exit 1
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]
LABEL com.azure.containerizationassist.createdby="containerization-assist"
USER appuser
