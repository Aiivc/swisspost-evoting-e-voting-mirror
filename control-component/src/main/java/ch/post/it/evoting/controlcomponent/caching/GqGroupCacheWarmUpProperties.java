/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.caching;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties(prefix = "control-component.warmup")
public record GqGroupCacheWarmUpProperties(@DefaultValue("false") boolean deserializationCacheEnabled,
                                           @DefaultValue("false") boolean vmgjCacheEnabled) {
}