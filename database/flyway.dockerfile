ARG DOCKER_REGISTRY
FROM $DOCKER_REGISTRY/ev/java:1.8

# Versions
ENV DELIVERY_DATE=20200406 \
    DEV_VERSION=0.11.0 \
    BUILD="PostBuild" \
    BUILD_RESOURCES="./resources" \
    RESOURCES_DIR="/home/evote/resources" \
    FLYWAY_HOME=/home/evote/flyway \
    EVOTE_HOME=/home/evote \
    PATH="/home/evote/flyway:${PATH}"

# Create directory for flyway and resources
RUN mkdir -p /home/evote/flyway \
    mkdir -p /home/evote/resources

# Working directory in resources
WORKDIR /home/evote/resources

# Get Flyway & Ojdbc
ADD ${OJDBC_URL} ${RESOURCES_DIR}/
ADD ${FLYWAY_URL} ${RESOURCES_DIR}/

RUN chmod o+rx -R ${RESOURCES_DIR} && \
    tar -C ${FLYWAY_HOME} -xzf flyway-commandline-${FLYWAY_VERSION}.tar.gz --strip-components=1 && \
    rm flyway-commandline-${FLYWAY_VERSION}.tar.gz && \
    cp ojdbc8-${OJDBC_VERSION}.jar ${FLYWAY_HOME}/drivers/ && \
    rm ojdbc8-${OJDBC_VERSION}.jar

# Working directory in flyway
WORKDIR ${EVOTE_HOME}

# Install tools
RUN yum install -y lsof
RUN yum install -y net-tools
RUN yum install -y nc

# Generate schemas .sql file
ENV SCHEMA_GENERATOR="schemas_init.sh" \
    SCHEMA_FILE="schemas.sql"

COPY ${BUILD_RESOURCES}/${SCHEMA_GENERATOR} ${RESOURCES_DIR}

# Copy scripts TODO : copy directly from TARGET
# Copy flyway files and scripts
COPY ${BUILD_RESOURCES}/sql/schema ${FLYWAY_HOME}/sql
COPY ${BUILD_RESOURCES}/sql/testdata ${FLYWAY_HOME}/sql
COPY ${BUILD_RESOURCES}/flyway_init.sh ${EVOTE_HOME}

RUN chown -R evote:evote ${RESOURCES_DIR}
RUN chown -R evote:evote ${FLYWAY_HOME}

# Change USER to execute scripts
USER evote

# Executed manually for the moment (TODO)
#CMD ${EVOTE_HOME}/flyway_init.sh
