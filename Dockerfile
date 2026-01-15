# Compile & Package with Maven
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw \
 && ./mvnw --batch-mode dependency:go-offline

# ── Copy source & build the fat-jar ───────────────────────────────────────────
COPY src/ src/
RUN ./mvnw --batch-mode -DskipTests package

# Runtime stage
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","app.jar"]



