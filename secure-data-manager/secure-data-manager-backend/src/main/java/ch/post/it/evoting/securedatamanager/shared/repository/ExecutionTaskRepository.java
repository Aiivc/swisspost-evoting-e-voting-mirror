/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.repository;

import jakarta.annotation.PostConstruct;

import org.springframework.stereotype.Repository;

import ch.post.it.evoting.securedatamanager.shared.domain.ExecutionTask;
import ch.post.it.evoting.securedatamanager.shared.service.DatabaseManager;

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
