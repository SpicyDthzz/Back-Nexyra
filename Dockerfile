# ETAPA 1: Construcción (Maven)
# Usamos una imagen que ya tiene Maven y Java 17 para compilar
FROM maven:3.8.5-openjdk-17 AS build
WORKDIR /app
# Copiamos tu código al contenedor
COPY . .
# Ejecutamos la compilación dentro de Docker (sin los tests para ir más rápido)
RUN mvn clean package -DskipTests

# ETAPA 2: Ejecución
# Usamos una imagen más ligera solo para correr el programa
FROM eclipse-temurin:17-jdk-alpine
WORKDIR /app
# Traemos el .jar que se creó en la ETAPA 1
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]