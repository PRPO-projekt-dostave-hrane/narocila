FROM maven:3.9-eclipse-temurin-25 AS gradnja
WORKDIR /src
COPY . .
RUN --mount=type=cache,target=/root/.m2 mvn -B package -DskipTests

FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=gradnja /src/narocila-api/target/quarkus-app/lib/ lib/
COPY --from=gradnja /src/narocila-api/target/quarkus-app/*.jar ./
COPY --from=gradnja /src/narocila-api/target/quarkus-app/app/ app/
COPY --from=gradnja /src/narocila-api/target/quarkus-app/quarkus/ quarkus/
EXPOSE 8080
USER 1001
ENTRYPOINT [ "java", "-XX:MaxRAMPercentage=75", "-jar", "quarkus-run.jar" ]