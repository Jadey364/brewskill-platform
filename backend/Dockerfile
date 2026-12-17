FROM eclipse-temurin:17-jdk-alpine AS build
WORKDIR /workspace
COPY .mvn .mvn
COPY mvnw pom.xml ./
RUN chmod +x mvnw
COPY src src
RUN ./mvnw -B -DskipTests package

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
RUN apk add --no-cache ffmpeg espeak-ng font-dejavu \
    && addgroup -S brewskill && adduser -S brewskill -G brewskill \
    && mkdir -p /var/lib/brewskill/avatars /var/lib/brewskill/practice-media /var/lib/brewskill/training-documents /var/lib/brewskill/learning-media \
    && chown brewskill:brewskill /var/lib/brewskill/avatars /var/lib/brewskill/practice-media /var/lib/brewskill/training-documents /var/lib/brewskill/learning-media
COPY --from=build --chown=brewskill:brewskill /workspace/target/brewskill-platform-0.1.0-SNAPSHOT.jar app.jar
USER brewskill
EXPOSE 8080
ENTRYPOINT ["java", "-Duser.timezone=UTC", "-jar", "/app/app.jar"]
