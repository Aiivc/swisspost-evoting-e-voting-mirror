/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.configuration;

import java.io.IOException;
import java.util.List;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.cryptoprimitives.domain.mapper.DomainObjectMapper;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;

public class PrimesMappingTableEntryGroupVectorDeserializer extends JsonDeserializer<GroupVector<PrimesMappingTableEntry, GqGroup>> {

	/**
	 * The {@code context} must provide the {@link GqGroup} that will be used to reconstruct the underlying {@link GqElement}s.
	 */
	@Override
	public GroupVector<PrimesMappingTableEntry, GqGroup> deserialize(final JsonParser parser, final DeserializationContext context)
			throws IOException {

		final GqGroup gqGroup = (GqGroup) context.getAttribute("group");
		final ObjectMapper mapper = DomainObjectMapper.getNewInstance();

		final PrimesMappingTableEntry[] primesMappingTableEntries = mapper.reader()
				.withAttribute("group", gqGroup)
				.readValue(parser, PrimesMappingTableEntry[].class);

		return GroupVector.from(List.of(primesMappingTableEntries));
	}
}
