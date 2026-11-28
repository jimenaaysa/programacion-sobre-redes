# ---------- Etapa 1: compilar ----------
FROM eclipse-temurin:17-jdk AS build
WORKDIR /build
COPY src ./src
RUN mkdir out \
 && javac -encoding UTF-8 --release 17 -d out $(find src -name '*.java') \
 && jar cfe servidor.jar batallanaval.servidor.MainServidor -C out .

# ---------- Etapa 2: ejecutar (imagen más liviana, solo JRE) ----------
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /build/servidor.jar .
RUN mkdir -p /app/data

# LANG evita que los acentos y los marcos salgan como '?' en los logs
ENV LANG=C.UTF-8 \
    PUERTO=5555 \
    HISTORIAL=/app/data/historial.txt

EXPOSE 5555
CMD ["java", "-Dfile.encoding=UTF-8", "-Dstdout.encoding=UTF-8", "-jar", "servidor.jar"]
