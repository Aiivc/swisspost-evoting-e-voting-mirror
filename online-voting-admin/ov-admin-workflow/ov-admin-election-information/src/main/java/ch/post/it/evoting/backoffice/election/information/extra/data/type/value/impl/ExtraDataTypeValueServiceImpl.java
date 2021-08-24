/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.extra.data.type.value.impl;

import java.util.HashSet;
import java.util.Set;

import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.backoffice.election.information.extra.data.type.value.ExtraDataTypeValueService;
import ch.post.it.evoting.backoffice.election.information.model.entity.Contest;
import ch.post.it.evoting.backoffice.election.information.model.entity.ExtraDataTypeValue;
import ch.post.it.evoting.backoffice.election.information.model.repository.ContestRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.ExtraDataTypeValueRepository;

/**
 * The Class ElectionRepresentationServiceImpl.
 */
@Service
public class ExtraDataTypeValueServiceImpl implements ExtraDataTypeValueService {
	@Autowired
	private ExtraDataTypeValueRepository extraDataTypeValueRepository;

	@Autowired
	private ContestRepository contestRepository;

	@Override
	@Transactional
	public void deleteNotListedExtraDataTypes(Contest contest, Set<ExtraDataTypeValue> newExtraDataTypeValues) {

		Set<ExtraDataTypeValue> currentExtraDataTypeValues = contest.getExtraDataTypeValues();

		findCommonAndDelete(contest, currentExtraDataTypeValues, newExtraDataTypeValues);
	}

	private void findCommonAndDelete(Contest contest, Set<ExtraDataTypeValue> currentExtraDataTypeValues,
			Set<ExtraDataTypeValue> newExtraDataTypeValues) {

		Set<ExtraDataTypeValue> extraDataTypesToDelete = new HashSet<>(currentExtraDataTypeValues);
		extraDataTypesToDelete.removeAll(newExtraDataTypeValues);

		performDelete(contest, extraDataTypesToDelete);
	}

	private void performDelete(Contest contest, Set<ExtraDataTypeValue> extraDataTypesToDelete) {

		extraDataTypeValueRepository.deleteInBatch(extraDataTypesToDelete);

		removeFromContest(contest, extraDataTypesToDelete);

		contestRepository.saveAndFlush(contest);
	}

	private void removeFromContest(Contest contest, Set<ExtraDataTypeValue> extraDataTypesToDelete) {
		contest.getExtraDataTypeValues().removeAll(extraDataTypesToDelete);

	}

}
