ARG DOCKER_REGISTRY
FROM $DOCKER_REGISTRY/ev/tomee:8.0.11

WORKDIR $CATALINA_HOME

COPY ./resources/server_*.xml ./conf/server.xml
COPY ./resources/tomee_*.xml ./conf/tomee.xml
COPY ./target/ei-ws-rest.war ./webapps/ei-ws-rest.war

ENV TC_HTTP_PORT=8001 \
 DEBUG_PORT=6001 \
 APP_CONTEXT=ei-ws-rest

RUN chown evote:evote -R /data/appl

# REST TIME OUT PROPERTIES
ENV READ_TIME_OUT=60
ENV WRITE_TIME_OUT=60
ENV CONNECTION_TIME_OUT=60

ENV tenantpasswordsdirectory=${CATALINA_HOME}/conf/password/tenant

USER evote
ENV JAVA_OPTS="-Dorg.apache.johnzon.max-string-length=262144"

EXPOSE ${TC_HTTP_PORT} ${DEBUG_PORT}
CMD ./bin/catalina.sh run
HEALTHCHECK --timeout=3s --retries=4 CMD curl -AF-noproxy localhost -fk http://localhost:${TC_HTTP_PORT}/${APP_CONTEXT}/check || exit 1
