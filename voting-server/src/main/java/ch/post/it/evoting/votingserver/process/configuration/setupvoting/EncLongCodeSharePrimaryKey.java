/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.process.configuration.setupvoting;

record EncLongCodeSharePrimaryKey(String verificationCardSetId, int chunkId, int nodeId) {}
