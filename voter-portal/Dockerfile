ARG DOCKER_REGISTRY
FROM ${DOCKER_REGISTRY}ev/apache:2.4.57

ARG SECOND_FACTOR
RUN mkdir -p ./htdocs/vote/
COPY ./target/dist/ ./htdocs/vote/

HEALTHCHECK --timeout=3s --retries=4 CMD curl --noproxy localhost -f http://localhost:${APACHE_HTTP_PORT}/vote/ || exit 1
