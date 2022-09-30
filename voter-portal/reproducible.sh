#!/usr/bin/env bash

set -o errexit

#alter variable that are compile-path dependant
sed -i -r 's/MSG_\w+_{1}/MSG_REPRODUCIBLE_VALUE_/gim' dist/main.js

#calculate the new hash
new_hash=$(echo sha384-$(cat dist/main.js | openssl dgst -sha384 -binary | openssl base64 -A))

#replace the hash value in index.html
sed -i -r "s/<script src=\"main.js\" type=\"module\" crossorigin=\"anonymous*\".*\"{1}>/<script src=\"main.js\" type=\"module\" crossorigin=\"anonymous\" integrity=\"$new_hash\">/gim" dist/index.html

