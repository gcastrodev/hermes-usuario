# Etapa 1: Build (Compila e gera o JAR)
FROM amazoncorretto:21-alpine AS build
WORKDIR /app

# 1. Copia APENAS os arquivos de configuração do Gradle
COPY gradlew .
COPY gradle gradle
COPY build.gradle* settings.gradle* ./
RUN chmod +x gradlew

# 2. Baixa todas as dependências do projeto (fica salvo no cache do Docker)
RUN ./gradlew dependencies --no-daemon

# 3. Copia o código Java e gera o JAR
COPY src src
RUN ./gradlew bootJar --no-daemon

# Etapa 2: Runtime (Imagem final leve para rodar)
FROM amazoncorretto:21-alpine
WORKDIR /app

COPY --from=build /app/build/libs/*.jar /app/usuario.jar

EXPOSE 8080

CMD ["java", "-jar", "/app/usuario.jar"]
