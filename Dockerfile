# Estágio de build: compila o código Java
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
COPY src/ src/
COPY lib/ lib/
RUN javac -encoding UTF-8 -d out -cp lib/mysql-connector-j-26.7.0.jar $(find src -name "*.java")

# Estágio final: só o JRE, o Python com matplotlib (boxplot) e os arquivos usados em tempo de execução
FROM eclipse-temurin:21-jre
WORKDIR /app
RUN apt-get update \
    && apt-get install -y --no-install-recommends python3 python3-matplotlib \
    && rm -rf /var/lib/apt/lists/*
COPY --from=build /app/out/ out/
COPY lib/ lib/
COPY web/ web/
COPY python/ python/
# graficos_gerados/ é criada pelo próprio python/Graficos.py (os.makedirs)
# config.properties não entra na imagem: na nuvem as credenciais vêm de DB_URL, DB_USER e DB_PASSWORD
CMD ["java", "-cp", "out:lib/mysql-connector-j-26.7.0.jar", "main.Servidor"]
