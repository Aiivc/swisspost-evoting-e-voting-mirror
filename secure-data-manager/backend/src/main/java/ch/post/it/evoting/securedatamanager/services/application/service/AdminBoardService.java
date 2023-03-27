/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.services.application.service;

import org.springframework.stereotype.Service;

import ch.post.it.evoting.securedatamanager.services.infrastructure.administrationauthority.AdministrationAuthorityRepository;

@Service
public class AdminBoardService {

	private final AdministrationAuthorityRepository administrationAuthorityRepository;

	public AdminBoardService(final AdministrationAuthorityRepository administrationAuthorityRepository) {
		this.administrationAuthorityRepository = administrationAuthorityRepository;
	}

	/**
	 * Gets the admin boards.
	 *
	 * @return the admin boards
	 */
	public String getAdminBoards() {
		return administrationAuthorityRepository.list();
	}
}
