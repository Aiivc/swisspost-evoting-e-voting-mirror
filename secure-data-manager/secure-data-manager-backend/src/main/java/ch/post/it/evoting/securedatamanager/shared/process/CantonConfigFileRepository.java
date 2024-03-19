/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.process;

import java.util.Optional;

import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.Configuration;

public interface CantonConfigFileRepository {

	Optional<Configuration> load(final String electionEventId);

	Optional<Configuration> loadPreConfiguration();
}
