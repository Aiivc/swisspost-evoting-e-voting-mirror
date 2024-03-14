/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.tally.process.decrypt;

import java.util.List;

public record DecryptInput(List<String> ballotBoxIds, List<char[]> electoralBoardPasswords) {
}
