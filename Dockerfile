# ---- Etapa 1: compilar el JAR con Maven y Java 17 ----
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml checkstyle.xml ./
RUN mvn -B -q dependency:go-offline
COPY src ./src
# Las pruebas ya las ejecuta el pipeline de CI; aquí solo se empaqueta.
RUN mvn -B -q -DskipTests package

# ---- Etapa 2: imagen liviana de ejecución ----
FROM eclipse-temurin:17-jre
WORKDIR /app
RUN useradd --system --no-create-home appuser
COPY --from=build /app/target/connect-*.jar app.jar
USER appuser
ENV SPRING_PROFILES_ACTIVE=prod
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
