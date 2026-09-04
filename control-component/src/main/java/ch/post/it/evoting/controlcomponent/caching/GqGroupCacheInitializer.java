/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.caching;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.TENANT_ID;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import ch.post.it.evoting.controlcomponent.process.ElectionEventService;
import ch.post.it.evoting.evotinglibraries.domain.caching.GqGroupCacheWarmer;
import ch.post.it.evoting.evotinglibraries.domain.common.ContextHolder;
import ch.post.it.evoting.evotinglibraries.multitenancy.multitenancy.Tenant;
import ch.post.it.evoting.evotinglibraries.multitenancy.multitenancy.TenantService;

@Component
@EnableConfigurationProperties(GqGroupCacheWarmUpProperties.class)
public class GqGroupCacheInitializer {

	private static final Logger LOGGER = LoggerFactory.getLogger(GqGroupCacheInitializer.class);

	private final TenantService tenantService;
	private final ContextHolder contextHolder;
	private final GqGroupCacheWarmer gqGroupCacheWarmer;
	private final ElectionEventService electionEventService;
	private final GqGroupCacheWarmUpProperties gqGroupCacheWarmupProperties;

	private final Map<String, Long> warmedCountByTenant = new ConcurrentHashMap<>();

	public GqGroupCacheInitializer(
			final TenantService tenantService,
			final ContextHolder contextHolder,
			final ElectionEventService electionEventService,
			final GqGroupCacheWarmUpProperties gqGroupCacheWarmupProperties) {
		this.tenantService = tenantService;
		this.contextHolder = contextHolder;
		this.electionEventService = electionEventService;
		this.gqGroupCacheWarmupProperties = gqGroupCacheWarmupProperties;
		this.gqGroupCacheWarmer = new GqGroupCacheWarmer(electionEventService::getAllGqGroups);
	}

	@EventListener(ApplicationReadyEvent.class)
	void onApplicationReady() {
		LOGGER.debug("Application ready. Warming up GqGroup caches...");
		// Run the warmup on a different thread than the main thread to avoid MDC context clearing side effects. However, still block on the
		// warming thread to ensure the caches have been warmed up.
		CompletableFuture.runAsync(this::ensureCachesWarmed).join();
	}

	@Scheduled(
			fixedDelayString = "${control-component.warmup.cache-delay}",
			initialDelayString = "${control-component.warmup.cache-initial-delay}")
	synchronized void ensureCachesWarmed() {
		for (final Tenant tenant : tenantService.getTenants()) {
			try {
				contextHolder.setValue(TENANT_ID, tenant.id());
				ensureTenantCachesWarmed(tenant.id());
			} catch (final RuntimeException e) {
				// Isolate cache warmup failures so one tenant failing doesn't prevent the application from starting.
				LOGGER.warn("Failed to warm GqGroup cache. [tenantId: {}]", tenant.id(), e);
			} finally {
				contextHolder.clear();
			}
		}
	}

	private void ensureTenantCachesWarmed(final String tenantId) {
		final long gqGroupsCount = electionEventService.countGqGroups();

		if (gqGroupsCount == 0) {
			LOGGER.debug("No Gq group found in database. No cache warmup to be done.");
			return;
		}

		final Long warmedCount = warmedCountByTenant.get(tenantId);

		LOGGER.debug("Ensuring caches are warmed up... [warmedCount: {}, gqGroupsCount: {}]", warmedCount, gqGroupsCount);

		if (warmedCount == null || warmedCount < gqGroupsCount) {
			final boolean deserializationCacheEnabled = gqGroupCacheWarmupProperties.deserializationCacheEnabled();
			final boolean vmgjCacheEnabled = gqGroupCacheWarmupProperties.vmgjCacheEnabled();

			gqGroupCacheWarmer.warmUpCaches(deserializationCacheEnabled, vmgjCacheEnabled);
			warmedCountByTenant.put(tenantId, gqGroupsCount);
		}

		LOGGER.debug("Ensured caches are warmed up.");
	}

}
