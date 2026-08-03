/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.caching;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties(prefix = "voting-server.warmup")
public record GqGroupCacheWarmUpProperties(@DefaultValue("false") boolean deserializationCacheEnabled,
                                           @DefaultValue("false") boolean vmgjCacheEnabled) {
}