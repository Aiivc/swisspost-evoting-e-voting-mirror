

#
# (c) Copyright 2022 Swiss Post Ltd.
#

export DIRECT_TRUCT_KEYSTORE_LOCATION_CONFIG=c:/work/projects/evoting-suite/evoting-e2e-dev/testdata-internal
export DIRECT_TRUCT_KEYSTORE_PASSWORD_LOCATION_CONFIG=c:/work/projects/evoting-suite/evoting-e2e-dev/testdata-internal



java -jar c:/work/projects/evoting-suite/e-voting/tools/config-cryptographic-parameters-tool/target/config-cryptographic-parameters-tool-0.15.3.1-SNAPSHOT.jar \
-seed_path c:/work/projects/evoting-suite/e-voting/tools/config-cryptographic-parameters-tool/src/test/resources/seed.txt \
-out c:/work/projects/evoting-suite/evoting-e2e-dev/testdata-internal/tools


