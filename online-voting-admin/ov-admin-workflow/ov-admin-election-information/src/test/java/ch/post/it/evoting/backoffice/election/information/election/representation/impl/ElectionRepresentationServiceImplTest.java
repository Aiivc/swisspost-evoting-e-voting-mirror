/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.election.representation.impl;

import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.any;

import java.math.BigInteger;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Optional;

import org.hamcrest.MatcherAssert;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnit;
import org.mockito.junit.MockitoRule;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestExecutionListeners;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.test.context.support.DependencyInjectionTestExecutionListener;
import org.springframework.test.context.support.DirtiesContextTestExecutionListener;
import org.springframework.test.context.transaction.TransactionalTestExecutionListener;

import com.github.springtestdbunit.DbUnitTestExecutionListener;

import ch.post.it.evoting.backoffice.election.information.model.entity.Attribute;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEventSettings;
import ch.post.it.evoting.backoffice.election.information.model.entity.EncryptionParameters;
import ch.post.it.evoting.backoffice.election.information.model.entity.Option;
import ch.post.it.evoting.backoffice.election.information.model.entity.Representation;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.entity.Tenant;
import ch.post.it.evoting.backoffice.election.information.model.repository.ElectionEventRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.OptionRepository;
import ch.post.it.evoting.backoffice.election.information.model.repository.RepresentationRepository;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = { "classpath:spring/test-config.xml" })
@TestExecutionListeners({ DependencyInjectionTestExecutionListener.class, DirtiesContextTestExecutionListener.class,
		TransactionalTestExecutionListener.class, DbUnitTestExecutionListener.class })
public class ElectionRepresentationServiceImplTest {
	@Mock
	private ElectionEventRepository electionEventRepository;
	@Mock
	private OptionRepository optionRepository;
	@Mock
	private RepresentationRepository representationRepository;
	@InjectMocks
	private ElectionRepresentationServiceImpl electionRepresentationService;

	@Rule
	public MockitoRule rule = MockitoJUnit.rule();

	@Before
	public void setup() throws ParseException {
		final ElectionEvent electionEvent = generateElectionEvent();
		Mockito.doReturn(Optional.of(electionEvent)).when(electionEventRepository).findById("51");
		Mockito.doReturn(Optional.of(generateOption())).when(optionRepository).findById("candidate");
	}

	private Representation generateRepresentation(final BigInteger id) {
		final Representation representation = new Representation();
		representation.getPrimaryKey().setId(id);
		return representation;
	}

	private Option generateOption() throws ParseException {
		final Option option = new Option();
		option.setId("candidate");
		option.setCreated(new SimpleDateFormat("yyyy-MM-dd").parse("2015-12-12"));
		option.setModified(new SimpleDateFormat("yyyy-MM-dd").parse("2015-12-12"));
		option.setAttribute(generateAttribute("95331a0df37e44299a28d64d9ca6ba2e", false, 0, "dd-ab1", "NONE"));
		return option;
	}

	private Attribute generateAttribute(final String id, final Boolean correctness, final Integer order, final String alias, final String dataType) {
		final Attribute result = new Attribute();
		result.setId(id);
		result.setCorrectness(correctness);
		result.setOrder(order);
		result.setAlias(alias);
		result.setExtraDataType(dataType);

		return result;
	}

	private ElectionEvent generateElectionEvent() throws ParseException {
		final ElectionEvent electionEvent = new ElectionEvent();
		electionEvent.setId("51");
		final Tenant tenant = new Tenant();
		tenant.setId("100");
		electionEvent.setTenant(tenant);
		electionEvent.setTitle("New Event 51");
		electionEvent.setAlias("NEWEV 51");
		electionEvent.setDescription("desss 51");
		electionEvent.setDateFrom(new SimpleDateFormat("yyyy-MM-dd").parse("2015-12-12"));
		electionEvent.setDateTo(new SimpleDateFormat("yyyy-MM-dd").parse("2015-12-12"));
		electionEvent.setCreated(new SimpleDateFormat("yyyy-MM-dd").parse("2015-12-12"));
		electionEvent.setStatus(Status.NEW);
		electionEvent.setLastModified(new SimpleDateFormat("yyyy-MM-dd").parse("2015-12-12"));
		electionEvent.setTimeZone("+00:00");
		electionEvent.setGracePeriod(5555);

		final ElectionEventSettings electionEventSettings = new ElectionEventSettings();
		electionEventSettings.setId("51");
		electionEventSettings.setCertificatesValidityPeriod(1);
		electionEventSettings.setChallengeLength(16);
		electionEventSettings.setChallengeResponseExpirationTime(2000);
		electionEventSettings.setAuthTokenExpirationTime(3600);
		electionEventSettings.setNumberVotesPerVotingCard(1);
		electionEventSettings.setNumberVotesPerAuthToken(1);
		electionEventSettings.setMaximumNumberOfAttempts(5);
		electionEventSettings.setSupportedTranslationLocales("fr-CH,de-CH,it-CH,rm-CH");
		electionEventSettings.setWriteInAlphabet(
				"IyAnKCksLS4vMDEyMzQ1Njc4OUFCQ0RFRkdISUpLTE1OT1BRUlNUVVZXWFlaYWJjZGVmZ2hpamtsbW5vcHFyc3R1dnd4eXrCoMKixaDFocW9xb7FksWTxbjDgMOBw4LDg8OEw4XDhsOHw4jDicOKw4vDjMONw47Dj8OQw5HDksOTw5TDlcOWw5jDmcOaw5vDnMOdw57Dn8Ogw6HDosOjw6TDpcOmw6fDqMOpw6rDq8Osw63DrsOvw7DDscOyw7PDtMO1w7bDuMO5w7rDu8O8w73DvsO");

		final EncryptionParameters encryptionParameters = new EncryptionParameters();

		encryptionParameters.setEncryptionParameterP(
				"16370518994319586760319791526293535327576438646782139419846004180837103527129035954742043590609421369665944746587885814920851694546456891767644945459124422553763416586515339978014154452159687109161090635367600349264934924141746082060353483306855352192358732451955232000593777554431798981574529854314651092086488426390776811367125009551346089319315111509277347117467107914073639456805159094562593954195960531136052208019343392906816001017488051366518122404819967204601427304267380238263913892658950281593755894747339126531018026798982785331079065126375455293409065540731646939808640273393855256230820509217411510058759");
		encryptionParameters.setEncryptionParameterQ(
				"8185259497159793380159895763146767663788219323391069709923002090418551763564517977371021795304710684832972373293942907460425847273228445883822472729562211276881708293257669989007077226079843554580545317683800174632467462070873041030176741653427676096179366225977616000296888777215899490787264927157325546043244213195388405683562504775673044659657555754638673558733553957036819728402579547281296977097980265568026104009671696453408000508744025683259061202409983602300713652133690119131956946329475140796877947373669563265509013399491392665539532563187727646704532770365823469904320136696927628115410254608705755029379");
		encryptionParameters.setEncryptionParameterG("2");
		encryptionParameters.setId("someId");
		electionEvent.setEncryptionParameters(encryptionParameters);

		electionEvent.setElectionEventSettings(electionEventSettings);

		return electionEvent;
	}

	@Test
	public void assignElectionRepresentations_Prime11() {
		final ElectionEvent electionEvent = electionEventRepository.findById("51").orElseThrow(IllegalStateException::new);
		final Option option = optionRepository.findById("candidate").orElseThrow(IllegalStateException::new);
		Mockito.doReturn(Arrays.asList(generateRepresentation(BigInteger.valueOf(11)), generateRepresentation(BigInteger.valueOf(13)),
						generateRepresentation(BigInteger.valueOf(23)), generateRepresentation(BigInteger.valueOf(37)),
						generateRepresentation(BigInteger.valueOf(53)), generateRepresentation(BigInteger.valueOf(59)),
						generateRepresentation(BigInteger.valueOf(67)), generateRepresentation(BigInteger.valueOf(73)),
						generateRepresentation(BigInteger.valueOf(83)), generateRepresentation(BigInteger.valueOf(89)))).when(representationRepository)
				.findLowestAvailableRepresentationByElectionEvent(any(ElectionEvent.class), any(String.class), any(BigInteger.class),
						any(Pageable.class));

		electionRepresentationService.assignElectionRepresentations(electionEvent, new HashSet<>(Collections.singletonList(option)));

		MatcherAssert.assertThat(option.getElectionRepresentation().getPrimaryKey().getElectionEvent(), is(electionEvent));
		MatcherAssert.assertThat(option.getElectionRepresentation().getPrimaryKey().getRepresentation(),
				is(generateRepresentation(BigInteger.valueOf(11))));
	}

	@Test
	public void assignElectionRepresentations_Prime37() {

		final ElectionEvent electionEvent = electionEventRepository.findById("51").orElseThrow(IllegalStateException::new);
		final Option option = optionRepository.findById("candidate").orElseThrow(IllegalStateException::new);

		Mockito.doReturn(Arrays.asList(generateRepresentation(BigInteger.valueOf(7)), generateRepresentation(BigInteger.valueOf(19)),
						generateRepresentation(BigInteger.valueOf(31)), generateRepresentation(BigInteger.valueOf(37)),
						generateRepresentation(BigInteger.valueOf(53)), generateRepresentation(BigInteger.valueOf(59)),
						generateRepresentation(BigInteger.valueOf(67)), generateRepresentation(BigInteger.valueOf(73)),
						generateRepresentation(BigInteger.valueOf(83)), generateRepresentation(BigInteger.valueOf(89)))).when(representationRepository)
				.findLowestAvailableRepresentationByElectionEvent(any(ElectionEvent.class), any(String.class), any(BigInteger.class),
						any(Pageable.class));

		electionRepresentationService.assignElectionRepresentations(electionEvent, new HashSet<>(Collections.singletonList(option)));

		MatcherAssert.assertThat(option.getElectionRepresentation().getPrimaryKey().getElectionEvent(), is(electionEvent));
		MatcherAssert.assertThat(option.getElectionRepresentation().getPrimaryKey().getRepresentation(),
				is(generateRepresentation(BigInteger.valueOf(7))));
	}

	@Test
	public void assignElectionRepresentations_No_More_Primes_Left() {

		final ElectionEvent electionEvent = electionEventRepository.findById("51").orElseThrow(IllegalStateException::new);
		final Option option = optionRepository.findById("candidate").orElseThrow(IllegalStateException::new);
		Mockito.doReturn(new ArrayList<>()).when(representationRepository)
				.findLowestAvailableRepresentationByElectionEvent(any(ElectionEvent.class), any(String.class), any(BigInteger.class),
						any(Pageable.class));

		Assert.assertThrows("Failed to find a Representation for the Election Event, no more primes available to assign.",
				IllegalStateException.class,
				() -> electionRepresentationService.assignElectionRepresentations(electionEvent, new HashSet<>(Collections.singletonList(option))));
	}
}
