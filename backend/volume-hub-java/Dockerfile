FROM eclipse-temurin:17-jdk-alpine as build
WORKDIR /app
COPY . .
RUN for i in 1 2 3; do apk update && apk add --no-cache maven && break || sleep 5; done \
    && mvn clean package -DskipTests

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /app/target/volume-hub-java-1.0.0.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
