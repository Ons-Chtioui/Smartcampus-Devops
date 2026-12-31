# ---------- Étape 1 : compilation ----------
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build

# On copie d'abord le pom.xml : les dépendances sont téléchargées une seule fois
# et restent en cache tant que le pom.xml ne change pas
COPY pom.xml .
RUN mvn -B -q dependency:go-offline || true

COPY src ./src
RUN mvn -B -q -DskipTests package

# ---------- Étape 2 : image finale (JRE seulement) ----------
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Utilisateur non-root
RUN addgroup -S -g 10001 spring && adduser -S -u 10001 -G spring spring

COPY --from=build /build/target/*.jar app.jar
RUN chown spring:spring app.jar
USER 10001

# La JVM utilise au plus 75 % de la mémoire du conteneur
ENV JAVA_TOOL_OPTIONS="-Xms64m -Xmx320m -XX:MaxMetaspaceSize=160m -XX:TieredStopAtLevel=1 -XX:+UseSerialGC -Xss512k"

EXPOSE 8085
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
