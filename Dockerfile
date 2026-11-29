FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /workspace

COPY pom.xml ./
RUN mvn -B -f pom.xml dependency:go-offline

COPY src ./src
RUN mvn -B -f pom.xml -DskipTests clean package

FROM eclipse-temurin:21-jre-jammy
WORKDIR /app

RUN groupadd --system velora \
    && useradd --system --gid velora velora \
    && mkdir -p /app \
    && chown -R velora:velora /app

COPY --from=build --chown=velora:velora /workspace/target/*.jar /app/app.jar

USER velora
EXPOSE 8080
ENV SPRING_PROFILES_ACTIVE=prod
ENV JAVA_TOOL_OPTIONS=-XX:MaxRAMPercentage=75.0

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
