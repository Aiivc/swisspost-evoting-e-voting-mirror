#!/bin/bash
#
# (c) Copyright 2025 Swiss Post Ltd.
#

hash_filename="checksum.md"
hash_path="../target"
version=$1

write_checksum() {
    local file="$1"
    local filename=$(basename "$file")
    local checksum=$(sha256sum "$file" | awk '{print $1}')
    echo "| **$filename** | $version | $checksum |" >> "$hash_path/$hash_filename"
}

process_voter_portal() {
    local file="$1"
    local unzippedFile=$(basename "$file" .zip)
    local targetPath="../voter-portal/target"
    local webappsPath="$targetPath/$unzippedFile/voter-portal"

    rm -rf "$targetPath/$unzippedFile"
    unzip -q "$file" -d "$targetPath/$unzippedFile"

    local files_to_hash=("index.html" "crypto.ov-api.js" "crypto.ov-worker.js" "main.js" "polyfills.js" "runtime.js")

    for target_file in "${files_to_hash[@]}"; do
        local file_path="$webappsPath/$target_file"

        if [[ -f "$file_path" ]]; then
            local sha256_checksum=$(sha256sum "$file_path" | awk '{print $1}')
            echo "| --> $target_file | $version | $sha256_checksum |" >> "$hash_path/$hash_filename"

            if [[ "$target_file" != "index.html" ]]; then
                local sha384_checksum=$(sha384sum "$file_path" | xxd -r -p | base64 | awk '{print $1}')
                echo "| --> $target_file | $version | sha384-$sha384_checksum |" >> "$hash_path/$hash_filename"
            fi
        else
            echo "Warning: $target_file not found in $file_path" >&2
        fi
    done

    rm -rf "$targetPath/$unzippedFile"
}

echo "Generating checksum"
mkdir -p "$hash_path"

cat > "$hash_path/$hash_filename" << 'EOF'
| Artefact | Version | Checksum |
|----------|---------|----------|
EOF

for file in ../tools/direct-trust-tool/direct-trust-tool-package/target/direct-trust-tool-*.zip; do
    [[ -f "$file" ]] && write_checksum "$file"
done

for file in ../tools/dispute-resolver/target/dispute-resolver-*-runnable.jar; do
    [[ -f "$file" ]] && write_checksum "$file"
done

for file in ../tools/xml-signature/target/xml-signature-*-runnable.jar; do
    [[ -f "$file" ]] && write_checksum "$file"
done

for file in ../tools/file-cryptor/target/file-cryptor-*-runnable.jar; do
    [[ -f "$file" ]] && write_checksum "$file"
done

for file in ../control-component/target/control-component-runnable*.jar; do
    [[ -f "$file" ]] && write_checksum "$file"
done

for file in ../voter-portal/target/voter-portal-*.zip; do
    if [[ -f "$file" ]]; then
        write_checksum "$file"
        process_voter_portal "$file"
    fi
done

for file in ../secure-data-manager/secure-data-manager-packaging/target/secure-data-manager-package-*.zip; do
    [[ -f "$file" ]] && write_checksum "$file"
done

for file in ../voting-server/target/voting-server-*-runnable.jar; do
    [[ -f "$file" ]] && write_checksum "$file"
done