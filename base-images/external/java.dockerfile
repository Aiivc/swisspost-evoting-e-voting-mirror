ARG DOCKER_REGISTRY

FROM ${DOCKER_REGISTRY}eclipse-temurin:25.0.5.1_2-jre-jammy

RUN adduser evote
WORKDIR /home/evote
RUN mkdir logs

COPY java.security ${JAVA_HOME}/conf/security/

