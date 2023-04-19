ARG DOCKER_REGISTRY
FROM $DOCKER_REGISTRY/ev/rabbitmq:3.11.13-management

RUN rabbitmq-plugins enable --offline rabbitmq_mqtt rabbitmq_federation_management