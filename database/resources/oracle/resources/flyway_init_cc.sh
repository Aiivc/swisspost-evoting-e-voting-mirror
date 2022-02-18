#!/bin/bash
export PATH=$PATH:/usr/local/bin/jre/bin

function flyway_migrate() {
  local control_component=( "${@:2:$1}" );
  shift "$(( $1 + 1 ))"
  local schemas=( "${@:2:$1}" );
  
  for control_component in "${control_component[@]}"
  do
    for schema in "${schemas[@]}"
    do
        user=${schema}_${control_component}
        pwd=${schema}_${control_component}
        echo "Initializing schema ${user}"
        flyway clean -user="${user}" -password="${pwd}" -url="${ev_db_url}"
        flyway baseline -user="${user}" -password="${pwd}" -url="${ev_db_url}"
        flyway migrate -user="${user}" -password="${pwd}" -locations=filesystem:"${ev_sql_scripts}/control_components" -url="${ev_db_url}"
    done
  done
}

############# MAIN ################

ev_db_url=jdbc:oracle:thin:@localhost:1521/XEPDB1
ev_sql_scripts=${ORACLE_BASE}/scripts/flyway

control_components=(1 2 3 4)
schemas=(control_component)
flyway_migrate  ${#control_components[@]} "${control_components[@]}" \
                ${#schemas[@]} "${schemas[@]}"

