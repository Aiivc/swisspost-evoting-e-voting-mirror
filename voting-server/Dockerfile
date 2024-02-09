ARG DOCKER_REGISTRY
FROM $DOCKER_REGISTRY/ev/java:17.0.10

ENV TZ Europe/Zurich
ENV LD_LIBRARY_PATH=/data/appl/libs://${LD_LIBRARY_PATH}
ARG JAR_FILE=target/*-runnable.jar

COPY ${JAR_FILE} /data/appl/voting-server.jar

WORKDIR /data/appl/
USER evote
CMD java -Dloader.path="libs" -jar voting-server.jar

HEALTHCHECK --timeout=3s --retries=4 CMD curl --noproxy localhost -fk http://localhost:${SERVER_PORT}/vs-ws-rest/actuator/health | grep UP || exit 1