# Dockerfile do backend Java — Oficina AI
# Usado para hospedar o servidor em serviços que rodam contêineres
# (Render, Railway, Fly.io, etc.). A Netlify NÃO roda este backend.

# --- Etapa 1: compilar o código com o JDK ---
FROM eclipse-temurin:17-jdk AS build
WORKDIR /app
COPY MediaServer.java .
RUN javac MediaServer.java

# --- Etapa 2: imagem final apenas com o necessário para executar ---
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/*.class ./

# O host informa a porta pela variável PORT; localmente usamos 8080.
ENV PORT=8080
EXPOSE 8080

CMD ["java", "MediaServer"]
