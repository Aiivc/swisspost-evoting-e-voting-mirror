/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.contest.validator;

import static java.util.Arrays.asList;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import ch.post.it.evoting.backoffice.election.information.ballot.service.bean.BallotData;
import ch.post.it.evoting.backoffice.election.information.model.entity.Ballot;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.configuration.core.contest.rest.resource.AttributeExtraDataValueRESTData;
import ch.post.it.evoting.configuration.core.contest.rest.resource.AttributeRESTData;
import ch.post.it.evoting.configuration.core.contest.rest.resource.CreateUpdateContestRESTRequest;
import ch.post.it.evoting.configuration.core.contest.rest.resource.ExtraDataTypeValueRESTData;
import ch.post.it.evoting.configuration.core.contest.rest.resource.QuestionRESTData;

public class ContestValidatorsBaseTestCase {

	/**
	 * The constant CUSTOM_BINDING_NAME
	 */
	static final String CUSTOM_BINDING_NAME = "CustomBinding";
	/**
	 * The constant TEST_BALLOT_ID
	 */
	static final String TEST_BALLOT_ID = "1";
	/**
	 * The constant DEFAULT_ALIAS
	 */
	static final String DEFAULT_ALIAS = "The alias";
	/**
	 * The constant DEFAULT_MIN
	 */
	static final String DEFAULT_MIN = "1";
	/**
	 * The constant DEFAULT_MAX
	 */
	static final String DEFAULT_MAX = "99";
	/**
	 * The constant DEFAULT_ACCUMULATION
	 */
	static final String DEFAULT_ACCUMULATION = "1";
	/**
	 * The constant DEFAULT_WRITEIN
	 */
	static final String DEFAULT_WRITEIN = "false";

	/**
	 * Gets a ballot data object filled with test parameters
	 *
	 * @return the BallotData instance
	 */
	BallotData getBallotData() {

		final ElectionEvent ee = new ElectionEvent();
		ee.setId("1");
		final Ballot b = new Ballot();
		b.setId("1");
		b.setElectionEvent(ee);
		final BallotData ballotData = new BallotData();
		ballotData.setElectionEventTitle("EV title");
		ballotData.getBallots().add(b);

		return ballotData;
	}

	/**
	 * Gets a CreateUpdateContestRESTRequest populated instance
	 *
	 * @return the CreateUpdateContestRESTRequest instance
	 */
	CreateUpdateContestRESTRequest getCreateUpdateContestRESTRequest() {

		final CreateUpdateContestRESTRequest createUpdateContestRESTRequest = new CreateUpdateContestRESTRequest();
		createUpdateContestRESTRequest.setTitle("title");
		createUpdateContestRESTRequest.setAlias("Paris mun-el 2015");
		createUpdateContestRESTRequest.setDescription("French capital elections");
		createUpdateContestRESTRequest.setTemplate("list&candidates");
		createUpdateContestRESTRequest.setElectionEventId("1");
		createUpdateContestRESTRequest.getBoundBallotIds().add("1");
		createUpdateContestRESTRequest.setFullBlank("true");

		return createUpdateContestRESTRequest;
	}

	/**
	 * Get a set of attributes of the given type
	 *
	 * @param numberOfAttributes the number of attributes to generate
	 * @param extraDataType      the extraDataType of the attributes
	 * @param extraDataTypes     the contest extraDataTypes
	 * @return The set of attributes
	 */
	List<AttributeRESTData> getAttributes(final int numberOfAttributes, final ExtraDataType extraDataType,
			final Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypes) {

		final List<AttributeRESTData> attributes = new ArrayList<>();
		for (int i = 0; i < numberOfAttributes; i++) {
			final AttributeRESTData attributeRequestData = getAttribute(extraDataType, extraDataTypes);
			attributes.add(attributeRequestData);
		}

		return attributes;
	}

	/**
	 * Gets an attribute of the given type
	 *
	 * @param extraDataType  the extraDataType of the attribute
	 * @param extraDataTypes the contest available extraDataTypes
	 * @return the attribute instance
	 */
	AttributeRESTData getAttribute(final ExtraDataType extraDataType, final Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypes) {

		final List<AttributeRESTData> attributes = new ArrayList<>();
		// Ensure attribute uniqueness
		final String randomAttributeAlias = UUID.randomUUID().toString();
		final List<ExtraDataTypeValueRESTData> extraDataTypeValues = extraDataTypes.get(extraDataType.name());

		final AttributeRESTData attributeRequestData = new AttributeRESTData();
		attributeRequestData.setAlias(randomAttributeAlias);
		attributeRequestData.setExtraDataType(extraDataType.name());
		final List<AttributeExtraDataValueRESTData> attributeExtraDataValues = getExtraDataValues(randomAttributeAlias, extraDataTypeValues);
		attributeRequestData.setAttributeExtraDataValues(attributeExtraDataValues);
		attributes.add(attributeRequestData);

		return attributeRequestData;
	}

	/**
	 * Generates a set of extra data values for candidate
	 *
	 * @return the generated set of extra data
	 */
	List<AttributeExtraDataValueRESTData> getExtraDataValues(final String attributeAlias, final List<ExtraDataTypeValueRESTData> extraDataTypeValues) {

		final List<AttributeExtraDataValueRESTData> attributeExtraDataValues = new ArrayList<>();

		for (int i = 0; i < extraDataTypeValues.size(); i++) {
			final AttributeExtraDataValueRESTData attributeExtraDataValue = new AttributeExtraDataValueRESTData();
			attributeExtraDataValue.setText(attributeAlias + " attribute text");
			attributeExtraDataValues.add(attributeExtraDataValue);
		}

		return attributeExtraDataValues;
	}

	/**
	 * Generates a set of extra data types
	 *
	 * @return the generated extraDataTypes set
	 */
	Map<String, List<ExtraDataTypeValueRESTData>> getListAndCandidatesExtraDataTypes() {

		final ExtraDataTypeValueRESTData listExtraDataTypeValue = new ExtraDataTypeValueRESTData();
		listExtraDataTypeValue.setName("List Additional information");
		listExtraDataTypeValue.setKey("additionalInformation");
		listExtraDataTypeValue.setOrder(0);

		final ExtraDataTypeValueRESTData candidateExtraDataTypeValue = new ExtraDataTypeValueRESTData();
		candidateExtraDataTypeValue.setName("CandidateName");
		candidateExtraDataTypeValue.setKey("name");
		candidateExtraDataTypeValue.setOrder(0);

		final ExtraDataTypeValueRESTData candidateExtraDataTypeValue2 = new ExtraDataTypeValueRESTData();
		candidateExtraDataTypeValue2.setName("CandidatePhoneNumber");
		candidateExtraDataTypeValue2.setKey("phoneNumber");
		candidateExtraDataTypeValue2.setOrder(1);

		final Map<String, List<ExtraDataTypeValueRESTData>> contestExtraDataTypes = new HashMap<>();
		contestExtraDataTypes.put(ExtraDataType.TYPE_LIST.name(), Collections.singletonList(listExtraDataTypeValue));
		contestExtraDataTypes.put(ExtraDataType.TYPE_CANDIDATE.name(), asList(candidateExtraDataTypeValue, candidateExtraDataTypeValue2));

		return contestExtraDataTypes;
	}

	/**
	 * Generates a set of questions for testing
	 *
	 * @return the questions set
	 */
	QuestionRESTData getQuestionWithGivenChoices(final String alias, final String accumulation, final String min, final String max, final String writeIn,
			final List<String> choicesAlias) {

		final QuestionRESTData questionRESTData = new QuestionRESTData();
		questionRESTData.setAlias(alias);
		questionRESTData.setAccumulation(accumulation);
		questionRESTData.setMin(min);
		questionRESTData.setMax(max);
		questionRESTData.setFusions(Arrays.asList(Arrays.asList(choicesAlias.get(0))));
		questionRESTData.setWriteIn(writeIn);
		questionRESTData.setChoices(choicesAlias);
		questionRESTData.setBlankText("The blank text");
		return questionRESTData;

	}

	/**
	 * The available extraDataTypes
	 */
	public enum ExtraDataType {
		TYPE_CANDIDATE,
		TYPE_LIST
	}

	/**
	 * The mode
	 */
	public enum Mode {
		create,
		update
	}
}
