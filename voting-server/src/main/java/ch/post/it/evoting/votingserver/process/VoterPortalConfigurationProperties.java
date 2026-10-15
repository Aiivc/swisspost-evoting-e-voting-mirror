/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.process;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties(prefix = "voting-server.voter-portal")
public record VoterPortalConfigurationProperties(@DefaultValue("false") boolean modificationAllowed) {
}
