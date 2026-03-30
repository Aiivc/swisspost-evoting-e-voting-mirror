/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.process.collectdataverifier;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;

public record DatasetInfo(String outputFolder, ImmutableList<String> filenames) {
}
