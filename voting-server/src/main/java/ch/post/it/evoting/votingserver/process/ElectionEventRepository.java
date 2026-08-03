/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.process;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional(readOnly = true)
public interface ElectionEventRepository extends ListCrudRepository<ElectionEventEntity, String> {

	@Query(value = "SELECT encryptionGroup AS gqGroup FROM election_event", nativeQuery = true)
	List<GqGroupRaw> findAllGqGroupsRaw();

	interface GqGroupRaw {
		byte[] getGqGroup();
	}

}
