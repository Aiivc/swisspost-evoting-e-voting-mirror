/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.voteverification.infrastructure.persistence;

import ch.post.it.evoting.votingserver.commons.infrastructure.persistence.BaseRepositoryImpl;
import ch.post.it.evoting.votingserver.voteverification.domain.model.content.SetupComponentVerificationCardKeystoresEntity;
import ch.post.it.evoting.votingserver.voteverification.domain.model.content.SetupComponentVerificationCardKeystoresRepository;

/**
 * Implementation of the repository with JPA
 */
public class SetupComponentVerificationCardKeystoresRepositoryImpl extends BaseRepositoryImpl<SetupComponentVerificationCardKeystoresEntity, String>
		implements SetupComponentVerificationCardKeystoresRepository {

}
