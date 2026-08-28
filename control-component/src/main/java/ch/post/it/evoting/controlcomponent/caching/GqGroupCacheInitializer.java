/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.caching;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import ch.post.it.evoting.controlcomponent.process.ElectionEventService;
import ch.post.it.evoting.evotinglibraries.domain.caching.GqGroupCache;
import ch.post.it.evoting.evotinglibraries.domain.caching.GqGroupCacheWarmer;

@Component
@EnableConfigurationProperties(GqGroupCacheWarmUpProperties.class)
public class GqGroupCacheInitializer {

	private static final Logger LOGGER = LoggerFactory.getLogger(GqGroupCacheInitializer.class);

	private final GqGroupCacheWarmer gqGroupCacheWarmer;
	private final ElectionEventService electionEventService;
	private final GqGroupCacheWarmUpProperties gqGroupCacheWarmupProperties;

	public GqGroupCacheInitializer(
			final ElectionEventService electionEventService,
			final GqGroupCacheWarmUpProperties gqGroupCacheWarmupProperties) {
		this.electionEventService = electionEventService;
		this.gqGroupCacheWarmupProperties = gqGroupCacheWarmupProperties;
		this.gqGroupCacheWarmer = new GqGroupCacheWarmer(electionEventService::getAllGqGroups);
	}

	@EventListener(ApplicationReadyEvent.class)
	void onApplicationReady() {
		LOGGER.debug("Application ready. Warming up GqGroup caches...");
		ensureCachesWarmed();
	}

	public void ensureCachesWarmed() {
		if (GqGroupCache.getInstance().size() < electionEventService.countGqGroups()) {
			final boolean deserializationCacheEnabled = gqGroupCacheWarmupProperties.deserializationCacheEnabled();
			final boolean vmgjCacheEnabled = gqGroupCacheWarmupProperties.vmgjCacheEnabled();

			gqGroupCacheWarmer.warmUpCaches(deserializationCacheEnabled, vmgjCacheEnabled);
		}
	}

}
