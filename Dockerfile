FROM eclipse-temurin:23-jdk-alpine

WORKDIR /app

COPY ../target/yugo-token.jar ./app.jar
COPY wait-for-it.sh /wait-for-it.sh
RUN chmod +x /wait-for-it.sh

ENV JAVA_OPTS=""
ENV SPRING_CONFIG_LOCATION=classpath:/application.properties

EXPOSE 8082

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]