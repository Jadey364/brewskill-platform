FROM eclipse-temurin:17-jdk-alpine AS build
WORKDIR /workspace
COPY .mvn .mvn
COPY mvnw pom.xml ./
RUN chmod +x mvnw
COPY src src
RUN ./mvnw -B -DskipTests package

FROM eclipse-temurin:17-jre-alpine-3.24 AS kokoro
WORKDIR /models
COPY tts/provision-kokoro.sh /tmp/provision-kokoro.sh
RUN sh /tmp/provision-kokoro.sh

FROM eclipse-temurin:17-jre-alpine-3.24
WORKDIR /app
RUN apk add --no-cache ffmpeg espeak-ng font-dejavu \
        python3=3.14.11-r0 py3-onnxruntime=1.24.4-r1 py3-numpy=2.4.6-r0 \
    && addgroup -S brewskill && adduser -S brewskill -G brewskill \
    && mkdir -p /var/lib/brewskill/avatars /var/lib/brewskill/practice-media /var/lib/brewskill/training-documents /var/lib/brewskill/learning-media \
    && chown brewskill:brewskill /var/lib/brewskill/avatars /var/lib/brewskill/practice-media /var/lib/brewskill/training-documents /var/lib/brewskill/learning-media
COPY --from=kokoro /models/ /opt/brewskill/tts/
COPY tts/render-kokoro.py /opt/brewskill/tts/
COPY --from=build --chown=brewskill:brewskill /workspace/target/brewskill-platform-0.1.0-SNAPSHOT.jar app.jar
USER brewskill
EXPOSE 8080
ENTRYPOINT ["java", "-Duser.timezone=UTC", "-jar", "/app/app.jar"]
