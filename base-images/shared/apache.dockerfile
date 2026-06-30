ARG DOCKER_REGISTRY

FROM ${DOCKER_REGISTRY}httpd:2.4.66

ENV BUILD_RESOURCES="./resources"
ENV INSTALL_DIR="/install"
ARG APACHE_HTTP_PORT=7000
ARG APACHE_HTTPS_PORT=7001
ENV APACHE_HTTP_PORT=${APACHE_HTTP_PORT}
ENV APACHE_HTTPS_PORT=${APACHE_HTTP_PORT}

ENV WORKPATH=/usr/local/apache2

WORKDIR ${WORKPATH}

RUN apt-get update && apt-get install -y curl

RUN useradd -d /home/evote -U -m -s /bin/bash evote && \
    rm -f /usr/local/apache2/htdocs/index.html && \
    chown -R evote:evote /usr/local/apache2

USER evote
EXPOSE ${APACHE_HTTP_PORT} ${APACHE_HTTPS_PORT}
CMD ./bin/apachectl -f conf/httpd.conf -DFOREGROUND -k start
