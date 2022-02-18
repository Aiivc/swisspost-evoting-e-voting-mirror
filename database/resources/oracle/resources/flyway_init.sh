#!/bin/bash
export PATH=$PATH:/usr/local/bin/jre/bin
#Schema names
schemas=(admin_portal authentication certificate_registry election_information extended_authentication
message_broker_orchestrator orchestrator vote_verification voter_material voting_workflow)

ev_db_url=jdbc:oracle:thin:@localhost:1521/XEPDB1
ev_sql_scripts=${ORACLE_BASE}/scripts/flyway

for schema in ${schemas[@]}
do
    echo "Initializing schema ${schema^^}"
    flyway clean -user=${schema^^} -password=${schema} -url="${ev_db_url}"
    flyway baseline -user=${schema^^} -password=${schema} -url="${ev_db_url}"
    flyway migrate -user=${schema^^} -password=${schema} -locations=filesystem:${ev_sql_scripts}/${schema} -url="${ev_db_url}"
done