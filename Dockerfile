FROM maven:3.9.9-eclipse-temurin-8 AS build
WORKDIR /app
COPY maven/pom.xml .
COPY maven/src src
RUN mvn -B clean verify
FROM eclipse-temurin:8-jre
WORKDIR /app
COPY --from=build /app/target/app.jar .
COPY --from=build /root/.m2/repository/org/postgresql/postgresql/42.7.8/postgresql-42.7.8.jar postgresql.jar
USER 10001:10001
EXPOSE 8080
ENTRYPOINT ["java","-jar","app.jar"]

