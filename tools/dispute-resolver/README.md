# Dispute Resolver

The Dispute Resolver is a Spring Boot application executed via a command-line interface designed to resolve a dispute between the Control Components.
It reads signed payloads from the Control Components, resolves the dispute and writes the result in a signed payload.

## Usage

The following parameters must be provided:

* `input.directory`: Path to the directory containing input payload files.
* `output.directory`: Path to the directory where output payload files will be written.
* `direct-trust.keystore.location`: Path to the keystore file.
* `direct-trust.password.location`: Path to the keystore password file.

Run the application:

```bash
java -Dinput.directory=<input-directory> \
     -Doutput.directory=<output-directory> \
     -Ddirect-trust.keystore.location=<keystore-path> \
     -Ddirect-trust.password.location=<password-path> \
     -jar dispute-resolver-<VERSION>-runnable.jar
```

## Development

```bash
mvn clean install
```
