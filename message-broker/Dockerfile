# The empty default lets Renovate resolve the image of the FROM instruction below and keep updating it.
ARG DOCKER_REGISTRY=
# This version must be aligned with the version of the maven artemis-jakarta-client dependency.
FROM ${DOCKER_REGISTRY}apache/artemis:2.57.0-alpine

ENTRYPOINT ["/docker-run.sh"]
CMD ["run"]
