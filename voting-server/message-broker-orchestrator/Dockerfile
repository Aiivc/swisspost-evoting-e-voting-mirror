ARG DOCKER_REGISTRY
FROM $DOCKER_REGISTRY/ev/java:1.8
ENV TZ Europe/Zurich

ARG JAR_FILE=target/*.jar
COPY ${JAR_FILE} /data/appl/message-broker-orchestrator.jar

ENV SERVER_PORT=8016 \
    JAVA_TOOL_OPTIONS="-agentlib:jdwp=transport=dt_socket,address=6016,server=y,suspend=n"

WORKDIR /data/appl/
USER evote
CMD java -Dloader.path="libs" -jar message-broker-orchestrator.jar