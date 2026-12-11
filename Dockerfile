# Ambiente de desenvolvimento do backend Kotlin + Quarkus.
# O código-fonte é montado pelo Compose para permitir hot reload.
FROM eclipse-temurin:21-jdk

WORKDIR /workspace

EXPOSE 8080 5005

# O comando de inicialização é definido no compose.yaml.
