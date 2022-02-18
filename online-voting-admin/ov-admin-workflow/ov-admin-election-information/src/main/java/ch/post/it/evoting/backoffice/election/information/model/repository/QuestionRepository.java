/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import ch.post.it.evoting.backoffice.election.information.model.entity.Contest;
import ch.post.it.evoting.backoffice.election.information.model.entity.Question;

/**
 * The Interface QuestionRepository.
 */
public interface QuestionRepository extends JpaRepository<Question, String> {

	/**
	 * Find by contest.
	 *
	 * @param contest the contest
	 * @return the list
	 */
	List<Question> findByContest(Contest contest);

}
