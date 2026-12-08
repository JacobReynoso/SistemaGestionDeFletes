# Etapa 1: compilación con el JDK 21 y Maven Wrapper
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
COPY mvnw pom.xml ./
COPY .mvn .mvn
RUN chmod +x mvnw && ./mvnw -B -q dependency:go-offline
COPY src src
RUN ./mvnw -B -q package -DskipTests

# Etapa 2: imagen de ejecución solo con el JRE 21
FROM eclipse-temurin:21-jre
WORKDIR /app
RUN groupadd --system fletes && useradd --system --gid fletes fletes
COPY --from=build /app/target/sistema-gestion-fletes.jar app.jar
USER fletes
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
