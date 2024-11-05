/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.online;

import org.springframework.messaging.rsocket.service.RSocketExchange;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.domain.configuration.setupvoting.DownloadRequestPayload;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface RSocketDownloadClient {

	@RSocketExchange("downloadEncLongCodeShares")
	Flux<ImmutableList<ImmutableByteArray>> downloadGenEncLongCodeShares(final Mono<DownloadRequestPayload> downloadRequestPayloadMono);

}
