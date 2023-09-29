/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.sdmcommon.task;

import jakarta.annotation.PostConstruct;

import org.springframework.stereotype.Repository;

import ch.post.it.evoting.securedatamanager.sdmcommon.AbstractEntityRepository;
import ch.post.it.evoting.securedatamanager.sdmcommon.infrastructure.DatabaseManager;

@Repository
public class ExecutionTaskRepository extends AbstractEntityRepository {

	public ExecutionTaskRepository(final DatabaseManager manager) {
		super(manager);
	}

	@PostConstruct
	@Override
	public void initialize() {
		super.initialize();
	}

	@Override
	protected String entityName() {
		return ExecutionTask.class.getSimpleName();
	}
}
