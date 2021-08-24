/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEventTranslation;

/**
 * The Interface ElectionEventTranslationRepository.
 */
@Repository
public interface ElectionEventTranslationRepository extends JpaRepository<ElectionEventTranslation, String> {

	/**
	 * Find by election event.
	 *
	 * @param electionEvent the election event
	 * @return the list
	 */
	List<ElectionEventTranslation> findByElectionEvent(ElectionEvent electionEvent);

	/**
	 * Find by election event and locale.
	 *
	 * @param electionEvent the election event
	 * @param locale        the locale
	 * @return the list
	 */
	List<ElectionEventTranslation> findByElectionEventAndLocaleIgnoreCase(ElectionEvent electionEvent, String locale);

	/**
	 * Find by election event and key and locale ignore case.
	 *
	 * @param electionEvent the election event
	 * @param key           the key
	 * @param locale        the locale
	 * @return the election event translation
	 */
	ElectionEventTranslation findByElectionEventAndKeyAndLocaleIgnoreCase(ElectionEvent electionEvent, String key, String locale);
}
