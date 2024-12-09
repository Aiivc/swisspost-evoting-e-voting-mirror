/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.process.tally.mixonline;

record BallotBoxPrimaryKey(String electionEventId, String ballotBoxId, int nodeId) {}
