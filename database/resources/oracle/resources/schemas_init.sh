#!/bin/bash

function generateSchemasFile() {
  echo ${schemas[@]}

  echo "Generating permissions for schemas: ${schemas[@]} to file ${OUTPUT_FILE}"

  touch ${OUTPUT_FILE}

  echo "alter session set container=xepdb1;" > ${OUTPUT_FILE}

  for schema in ${schemas[@]}
  do
    initials=""
    IFS=_ read -a words <<< $schema
    for word in "${words[@]}";
    do
      initials+=${word:0:1};
    done

    echo "create tablespace ${initials}_tabspace datafile '${initials}_tabspace.dat' size 10M autoextend on;
    create temporary tablespace ${initials}_tabspace_temp tempfile '${initials}_tabspace_temp.dat' size 5M autoextend on;
    create user ${schema} identified by ${schema} default tablespace ${initials}_tabspace temporary tablespace ${initials}_tabspace_temp;
    grant create session to ${schema};
    grant alter session to ${schema};
    grant create table to ${schema};
    grant create cluster to ${schema};
    grant create synonym to ${schema};
    grant create any synonym to ${schema};
    grant create public synonym to ${schema};
    grant drop public synonym to ${schema};
    grant create view to ${schema};
    grant create sequence to ${schema};
    grant create database link to ${schema};
    grant create procedure to ${schema};
    grant create trigger to ${schema};
    grant create materialized view to ${schema};
    grant create type to ${schema};
    grant query rewrite to ${schema};
    grant unlimited tablespace to ${schema};" >> ${OUTPUT_FILE}
  done

  echo "ALTER SESSION SET CONTAINER=cdb\$root;
  -- give more sessions
  alter system set processes=5000 scope=spfile;
  alter system set sessions=5000 scope=spfile;

  -- disable Oracle password expiration
  alter profile default limit password_life_time unlimited;" >> ${OUTPUT_FILE}
}

##### MAIN #######
OUTPUT_FILE="$1";
# Check whether parameter has been passed on
if [ -z "$OUTPUT_FILE" ]; then
  echo "$0: No output file defined.";
  exit 1;
fi;

# Generate schema names
schemas=(admin_portal authentication certificate_registry election_information extended_authentication key_translation
orchestrator vote_verification voter_material voting_workflow)

control_components=(1 2 3)
control_components_schemas=(return_codes distributed_mixing)
for control_component in ${control_components[@]}
do
  for control_components_schema in ${control_components_schemas[@]}
  do
    schemas+=(${control_components_schema}_${control_component})
  done
done
schemas+=(return_codes_4)

generateSchemasFile $OUTPUT_FILE schemas



