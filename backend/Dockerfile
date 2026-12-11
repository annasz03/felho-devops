FROM eclipse-temurin:21-jdk AS build
WORKDIR /workspace
COPY pom.xml .
RUN apt-get update && apt-get install -y maven && mvn dependency:go-offline
COPY src ./src
RUN mvn clean package -DskipTests

FROM eclipse-temurin:21-jre
RUN apt-get update \
    && apt-get upgrade -y --no-install-recommends \
    && apt-get install -y --no-install-recommends wget \
    && rm -rf /var/lib/apt/lists/* \
    && groupadd --system serviceops && useradd --system --gid serviceops serviceops
WORKDIR /app
COPY --from=build --chown=serviceops:serviceops /workspace/target/serviceops-backend-1.0.0.jar app.jar
USER serviceops
EXPOSE 8080
ENTRYPOINT ["java","-jar","app.jar"]
