ARG DOCKER_REGISTRY
FROM $DOCKER_REGISTRY/ev/tomcat17:8.5.72

ARG TC_HTTP_HOST=admin-portal
ARG TC_HTTP_PORT=8005
ARG TC_HTTPS_PORT=9005
ENV TC_HTTP_HOST ${TC_HTTP_HOST}
ENV TC_HTTP_PORT ${TC_HTTP_PORT}
ENV TC_HTTPS_PORT ${TC_HTTPS_PORT}

COPY --chown=evote:evote ./resources/tomcat-conf/server.xml ./conf/
COPY --chown=evote:evote ./resources/tomcat-conf/system.properties ./conf/
COPY --chown=evote:evote ./ov-admin-workflow/ov-admin-webapp/target/ov-configuration.war ./webapps/ov-configuration.war
COPY --chown=evote:evote ./resources/keys/password/ap_onetimefile.properties ./tmp_keys/
COPY --chown=evote:evote ./resources/tomcat-conf/logging.properties.debugging ./conf/logging.properties

USER root

RUN if [ -f ./tmp_keys/ap_onetimefile.properties ]; \
     then \
        mkdir -p ./conf/password \
        && chown -R root:evote ./conf/password && chmod -R 2750 ./conf/password \
        && install -m 640 ./tmp_keys/ap_onetimefile.properties ./conf/password/ \
        && rm -r ./tmp_keys; \
     fi \
  && find ./webapps -maxdepth 1 -not -path ./webapps -not -name ov-configuration.war -exec rm -r {} +

USER evote
CMD ./bin/catalina.sh run

HEALTHCHECK --timeout=3s --retries=4 CMD curl --noproxy localhost -fk http://localhost:${TC_HTTP_PORT}/ov-configuration/index.html || exit 1
