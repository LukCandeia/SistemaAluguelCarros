# Imagem da aplicação para hospedagem (ex.: Render). Build em dois estágios:
# o primeiro compila com o Maven Wrapper, o segundo roda apenas o .jar com a JRE.

FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN sed -i 's/\r$//' mvnw && chmod +x mvnw && ./mvnw -q dependency:go-offline
COPY src/ src/
# Os testes rodam localmente; o teste de contexto exige um MongoDB, indisponível no build.
RUN ./mvnw -q package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app
RUN useradd --system --no-create-home app
COPY --from=build /app/target/*.jar app.jar
USER app
# O plano gratuito tem 512 MB: limita o heap e usa um coletor de lixo leve.
ENV JAVA_OPTS="-XX:MaxRAMPercentage=70 -XX:+UseSerialGC -Xss512k"
EXPOSE 8080
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar app.jar"]
