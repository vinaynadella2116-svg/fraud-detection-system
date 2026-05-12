FROM eclipse-temurin:17-jdk-alpine AS builder
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN --mount=type=cache,target=/root/.m2 \
    mvn clean package -DskipTests -q

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
RUN addgroup -S fraud && adduser -S fraud -G fraud
COPY --from=builder /app/target/*.jar app.jar
USER fraud
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]
