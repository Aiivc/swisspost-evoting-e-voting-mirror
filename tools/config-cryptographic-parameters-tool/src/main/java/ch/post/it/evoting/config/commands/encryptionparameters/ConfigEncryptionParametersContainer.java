/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.config.commands.encryptionparameters;

import java.nio.file.Path;

/**
 * Encapsulates the data.
 */
public record ConfigEncryptionParametersContainer(Path p12Path, Path seedPath, Path seedSignaturePath, Path outputPath, Path trustedCAPath) {

}
