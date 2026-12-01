# Etapa 1: compila com a imagem oficial do Maven (já traz Maven + Java 21)
FROM maven:3.9.11-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q -B dependency:go-offline
COPY src ./src
RUN mvn -q -B -DskipTests package

# Etapa 2: imagem final só com o Java necessário para rodar
FROM eclipse-temurin:21-jre
WORKDIR /app
# Executa como usuário sem privilégios de root
RUN useradd --system --uid 1001 app
COPY --from=build /app/target/*.jar app.jar
USER app
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
