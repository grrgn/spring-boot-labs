# ===== build stage =====
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app

# Layer 1: Copy pom и скачать зависимости (кешируется дольше всех)
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw -q -DskipTests dependency:go-offline

# Layer 2: Копировать исходный код (кешируется, меняется часто)
COPY src/ src/
RUN ./mvnw -q -DskipTests package

# ===== runtime stage =====
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java","-jar","/app/app.jar"]
