ARG DOCKER_REGISTRY
FROM ${DOCKER_REGISTRY}apache/activemq-artemis:2.31.2-alpine

COPY broker.xml /var/lib/artemis-instance/etc-override/broker.xml

ENTRYPOINT ["/docker-run.sh"]
CMD ["run"]