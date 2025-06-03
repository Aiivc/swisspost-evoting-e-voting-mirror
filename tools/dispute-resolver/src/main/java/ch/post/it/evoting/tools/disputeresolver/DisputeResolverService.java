/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.disputeresolver;

import java.nio.file.Path;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class DisputeResolverService {

	private static final Logger LOGGER = LoggerFactory.getLogger(DisputeResolverService.class);

	public void resolve(final Path inputLocation) {
		LOGGER.info("InputLocation: {}", inputLocation);
		LOGGER.info("Dispute resolved.");
	}

}
