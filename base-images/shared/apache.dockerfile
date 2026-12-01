ARG DOCKER_REGISTRY

FROM ${DOCKER_REGISTRY}httpd:2.4.69

ENV BUILD_RESOURCES="./resources"
ENV INSTALL_DIR="/install"
ARG APACHE_HTTP_PORT=7000
ARG APACHE_HTTPS_PORT=7001
ENV APACHE_HTTP_PORT=${APACHE_HTTP_PORT}
ENV APACHE_HTTPS_PORT=${APACHE_HTTP_PORT}

ARG http_proxy
ARG https_proxy
ARG no_proxy
ENV http_proxy=${http_proxy}
ENV https_proxy=${https_proxy}
ENV no_proxy=${no_proxy}

ENV WORKPATH=/usr/local/apache2

WORKDIR ${WORKPATH}

RUN apt-get update && apt-get install -y curl

RUN useradd -d /home/evote -U -m -s /bin/bash evote && \
    rm -f /usr/local/apache2/htdocs/index.html && \
    chown -R evote:evote /usr/local/apache2

# Clear proxy from final image
ENV http_proxy=
ENV https_proxy=
ENV no_proxy=

USER evote
EXPOSE ${APACHE_HTTP_PORT} ${APACHE_HTTPS_PORT}
CMD ./bin/apachectl -f conf/httpd.conf -DFOREGROUND -k start
