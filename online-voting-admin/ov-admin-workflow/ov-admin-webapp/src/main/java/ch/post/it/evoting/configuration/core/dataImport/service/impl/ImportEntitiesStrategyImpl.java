/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.dataImport.service.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import ch.post.it.evoting.backoffice.election.information.authority.service.bean.BoardMember;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.CreateUpdateAdministrationAuthorityRequest;
import ch.post.it.evoting.configuration.core.commons.application.properties.ConfigPropertiesNames;
import ch.post.it.evoting.configuration.core.commons.application.properties.PropertiesLoader;
import ch.post.it.evoting.configuration.core.dataImport.service.ImportEntitiesStrategy;

/**
 * Implementation of the interface based on an enum class
 */
public enum ImportEntitiesStrategyImpl implements ImportEntitiesStrategy {

	DEFAULT,
	ADMINBOARD_PER_ELECTION_EVENT {
		private static final String MEMBER_1 = "Member 1";

		private static final String MEMBER_2 = "Member 2";

		private static final int ORDER_1 = 0;

		private static final int ORDER_2 = 1;

		private static final String ALIAS = "AB_";

		private static final String TITLE = "Admininistration Board ";

		public static final String MINIMUM_THRESHOLD = "1";

		/**
		 * Returns a createAdminBoardRequest , with 2 members , threshold 1 and linked to only one
		 * Election event
		 *
		 * @param electionEventId
		 * @param electionEventAlias
		 * @return
		 */
		@Override
		public Optional<CreateUpdateAdministrationAuthorityRequest> getCreateAdministrationAuthorityRequest(final String electionEventId,
				final String electionEventAlias) {

			CreateUpdateAdministrationAuthorityRequest request = new CreateUpdateAdministrationAuthorityRequest();
			BoardMember member1 = new BoardMember();
			member1.setMemberName(MEMBER_1);
			member1.setOrder(ORDER_1);
			BoardMember member2 = new BoardMember();
			member2.setMemberName(MEMBER_2);
			member2.setOrder(ORDER_2);
			List<BoardMember> memberList = new ArrayList<>();
			memberList.add(member1);
			memberList.add(member2);
			request.setAdministrationBoardMembers(memberList);
			request.setAlias(ALIAS.concat(electionEventAlias));
			request.setBoundElectionEventIds(Arrays.asList(electionEventId));
			request.setDescription(TITLE.concat(electionEventAlias));
			request.setTitle(TITLE.concat(electionEventAlias));
			request.setMinimumThreshold(MINIMUM_THRESHOLD);
			request.setTenantId(PropertiesLoader.getProperty(ConfigPropertiesNames.TENANT_ID.getNameKeyword()));
			return Optional.ofNullable(request);
		}

		@Override
		public boolean lockEntitiesOnCreation() {
			return false;
		}
	}

}
