FROM maven:3.9.9-eclipse-temurin-21 AS build

WORKDIR /workspace

COPY yugo-commons yugo-commons
RUN mvn -q -f yugo-commons/pom.xml -DskipTests install
COPY yugo-token yugo-token
RUN mvn -q -f yugo-token/pom.xml -DskipTests package

FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

COPY --from=build /workspace/yugo-token/target/*.jar /app/app.jar

EXPOSE 8084

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
