ARG DOCKER_REGISTRY
FROM $DOCKER_REGISTRY/ev/java:17.0.10

ENV TZ Europe/Zurich
ENV SPRING_RABBITMQ_SSL_ENABLED=true
ENV KEYS_KEYSTORE_DIR=file://${keystore_location}
ENV LD_LIBRARY_PATH=/data/appl/libs://${LD_LIBRARY_PATH}

COPY ./target/control-component-runnable.jar /data/appl/control-component.jar

RUN chown -R evote:evote /data/appl/ && chmod u+x /data/appl/libs/*

WORKDIR /data/appl
USER evote
CMD java -Dloader.path="libs" -jar control-component.jar

HEALTHCHECK --timeout=3s --retries=4 CMD curl --noproxy localhost -fk http://localhost:${SERVER_PORT}/actuator/health | grep UP || exit 1