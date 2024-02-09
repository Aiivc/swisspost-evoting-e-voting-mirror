ARG DOCKER_REGISTRY
FROM $DOCKER_REGISTRY/ev/rabbitmq:3.12.12-management

RUN rabbitmq-plugins enable --offline rabbitmq_mqtt rabbitmq_federation_management
