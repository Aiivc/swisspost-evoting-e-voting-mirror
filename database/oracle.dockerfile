FROM ev/oraclexe:18.4.0-xe

# Versions
ARG FLYWAY_URL
ARG FLYWAY_VERSION
ENV RUN_FILE="runOracleWithFlyway.sh" \
    BUILD_RESOURCES="./resources/oracle/resources"

# Install Flyway
RUN yum install -q -y wget && \
    rm -rf /var/cache/yum && \
    rm -rf /var/tmp/yum-*
RUN mkdir $INSTALL_DIR && \
    wget -q -O $INSTALL_DIR/flyway.tar.gz ${FLYWAY_URL}
RUN chmod o+rx -R $INSTALL_DIR && \
    tar -xzf $INSTALL_DIR/flyway.tar.gz -C /usr/local/bin && \
    ln -s /usr/local/bin/flyway-${FLYWAY_VERSION}/flyway /usr/local/bin && \
    ln -s /usr/local/bin/flyway-${FLYWAY_VERSION}/drivers/ojdbc8-*.*.*.*.jar /usr/local/bin/drivers && \
    rm $INSTALL_DIR/flyway.tar.gz

# Generate schemas .sql file
ENV SCHEMA_GENERATOR="schemas_init.sh" \
    SCHEMA_FILE="schemas.sql"

COPY ${BUILD_RESOURCES}/${SCHEMA_GENERATOR} ${INSTALL_DIR}

RUN chmod o+rx -R $INSTALL_DIR && \
    cd $INSTALL_DIR && \
    ./${SCHEMA_GENERATOR} ${SCHEMA_FILE} && \
    mv ${SCHEMA_FILE} ${ORACLE_BASE}/scripts/setup/

# Copy flyway files and scripts
COPY ./target/sql/schema/ ${ORACLE_BASE}/scripts/flyway/
COPY ./target/sql/testdata/oracle/ ${ORACLE_BASE}/scripts/flyway/

COPY ${BUILD_RESOURCES}/flyway_init* /usr/local/bin/
RUN chmod u+x /usr/local/bin/flyway_init*

# Overwrite base image run file
COPY ${BUILD_RESOURCES}/${RUN_FILE} $ORACLE_BASE/
RUN chmod u+x $ORACLE_BASE/$RUN_FILE

# Workaround to be able to perform "su oracle" commands and avoid "su: cannot open session: Permission denied" errors from the
# runOracleWithFlyway.sh script. Specifying higher values seems to have no effect.
# Ideally, these ulimits should be configured from the oracle-docker-compose.yml file.
RUN sed -i -r '/oracle   hard   nofile    65536/s/^/#/' /etc/security/limits.d/oracle-database-preinstall-18c.conf