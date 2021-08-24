#init schema
echo "Starting server"
database_port=9093
database_url=jdbc:h2:tcp://localhost:$database_port
nohup java -cp /data/appl/libs/h2*.jar org.h2.tools.Server -tcp -tcpPort $database_port -pg -web -ifNotExists -tcpAllowOthers &

sleep 3

echo "Creating users"
java -cp /data/appl/libs/h2*.jar org.h2.tools.RunScript -url "$database_url/~/h2db1;MODE=Oracle"  -user '' -password '' -script create-schemas.sql

echo "Creating schemas"
# Declare an array of string with type
declare -a StringArray=(
                        "ADMIN_PORTAL"
                        "AUTHENTICATION"
                        "CERTIFICATE_REGISTRY"
                        "ELECTION_INFORMATION"
                        "EXTENDED_AUTHENTICATION"
                        "KEY_TRANSLATION"
                        "ORCHESTRATOR"
                        "VOTE_VERIFICATION"
                        "VOTER_MATERIAL"
                        "VOTING_WORKFLOW"
                        "DISTRIBUTED_MIXING"
                        "RETURN_CODES"
                        )
for schema in ${StringArray[@]}; do
    if [ "$schema" = "RETURN_CODES" ]; then
      echo "RETURN_CODES"
        for i in {1..4}
        do
          return_code_schema=$schema"_"$i
          ./flyway-commandline/flyway baseline -url="$database_url/~/h2db1;MODE=Oracle" -user=${return_code_schema,,} -password=${return_code_schema,,} -schemas=$return_code_schema
          ./flyway-commandline/flyway clean -url="$database_url/~/h2db1;MODE=Oracle" -user=${return_code_schema,,} -password=${return_code_schema,,} -schemas=$return_code_schema
          ./flyway-commandline/flyway migrate -url="$database_url/~/h2db1;MODE=Oracle" -user=${return_code_schema,,} -password=${return_code_schema,,} -schemas=$return_code_schema -locations=filesystem:sql/return_codes
        done
      continue
    fi

    if [ "$schema" = "DISTRIBUTED_MIXING" ]; then
      echo "DISTRIBUTED_MIXING"
        for i in {1..3}
        do
          distributed_mixing_schema=$schema"_"$i
          ./flyway-commandline/flyway baseline  -url="$database_url/~/h2db1;MODE=Oracle" -user=${distributed_mixing_schema,,} -password=${distributed_mixing_schema,,} -schemas=$distributed_mixing_schema
          ./flyway-commandline/flyway clean -url="$database_url/~/h2db1;MODE=Oracle" -user=${distributed_mixing_schema,,} -password=${distributed_mixing_schema,,} -schemas=$distributed_mixing_schema
          ./flyway-commandline/flyway migrate -url="$database_url/~/h2db1;MODE=Oracle" -user=${distributed_mixing_schema,,} -password=${distributed_mixing_schema,,} -schemas=$distributed_mixing_schema -locations=filesystem:sql/distributed_mixing
        done
      continue
    fi
     lowercase_schema=$(echo "$schema" | tr '[:upper:]' '[:lower:]')

    ./flyway-commandline/flyway baseline -url="$database_url/~/h2db1;MODE=Oracle" -user=${schema,,} -password=${schema,,} -schemas=$schema
    ./flyway-commandline/flyway clean -url="$database_url/~/h2db1;MODE=Oracle" -user=${schema,,} -password=${schema,,} -schemas=$schema
    ./flyway-commandline/flyway migrate -url="$database_url/~/h2db1;MODE=Oracle" -user=${schema,,} -password=${schema,,} -schemas=$schema -locations=filesystem:sql/$lowercase_schema
    echo "./flyway-commandline/flyway migrate -url="$database_url/~/h2db1;MODE=Oracle" -user=${schema,,} -password=${schema,,} -schemas=$schema -locations=filesystem:sql/$lowercase_schema"

done
