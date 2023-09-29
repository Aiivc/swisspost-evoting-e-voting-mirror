#!/bin/bash

# Check if a directory is provided as an argument
if [ $# -ne 1 ]; then
    echo "Usage: $0 <directory>"
    exit 1
fi

# Function to process each SQL file
migrate_sql_file() {
    local sql_file="$1"

    sed -i "s/NUMBER(/NUMERIC(/g" "$sql_file"
    sed -i "s/VARCHAR2/VARCHAR/g" "$sql_file"
    sed -i "s/BLOB/BYTEA/g" "$sql_file"
    sed -i "s/ CHAR)/)/g" "$sql_file"
    sed -i "s/NOCYCLE/NO CYCLE/g" "$sql_file"
}

# Directory to search for .sql files
search_directory="$1"

# Find all .sql files in the specified directory and its subdirectories
sql_files=$(find "$search_directory" -type f -name "*.sql")

processed_files=0

# Loop through each SQL file and apply the function
for sql_file in $sql_files; do
    migrate_sql_file "$sql_file"
    ((processed_files++))
done

echo "Migration complete. $processed_files files processed."