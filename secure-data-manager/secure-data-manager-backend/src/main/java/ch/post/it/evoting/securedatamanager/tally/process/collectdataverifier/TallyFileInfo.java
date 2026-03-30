/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.tally.process.collectdataverifier;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;

public record TallyFileInfo(String outputFolder, ImmutableList<String> filenames) {
}
