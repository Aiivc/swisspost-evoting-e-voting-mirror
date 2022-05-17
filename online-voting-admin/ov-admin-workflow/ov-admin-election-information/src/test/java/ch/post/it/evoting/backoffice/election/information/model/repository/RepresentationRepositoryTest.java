/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.repository;

import static org.junit.Assert.assertEquals;

import java.math.BigInteger;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.hamcrest.MatcherAssert;
import org.hamcrest.Matchers;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestExecutionListeners;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.test.context.support.DependencyInjectionTestExecutionListener;
import org.springframework.test.context.support.DirtiesContextTestExecutionListener;
import org.springframework.test.context.transaction.TransactionalTestExecutionListener;
import org.springframework.transaction.annotation.Transactional;

import com.github.springtestdbunit.DbUnitTestExecutionListener;
import com.github.springtestdbunit.annotation.DatabaseOperation;
import com.github.springtestdbunit.annotation.DatabaseSetup;
import com.github.springtestdbunit.annotation.DatabaseTearDown;

import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.Representation;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = { "classpath:spring/test-config.xml" })
@TestExecutionListeners({ DependencyInjectionTestExecutionListener.class, DirtiesContextTestExecutionListener.class,
		TransactionalTestExecutionListener.class, DbUnitTestExecutionListener.class })
public class RepresentationRepositoryTest {

	@Autowired
	RepresentationRepository repository;

	@Autowired
	private ElectionEventRepository electionEventRepository;

	@Test
	@Transactional
	@DatabaseSetup(value = "classpath:db_test_datasets/ElectionRepresentationTest/initial_data.xml", type = DatabaseOperation.INSERT)
	@DatabaseTearDown(value = "classpath:db_test_datasets/ElectionRepresentationTest/initial_data.xml", type = DatabaseOperation.DELETE)
	public void check_get_first_representation_available() {
		final List<BigInteger> expectedPrimesForElectionEvent1 = Arrays
				.asList(BigInteger.valueOf(197), BigInteger.valueOf(211), BigInteger.valueOf(223), BigInteger.valueOf(229));

		// election event 1, get just 1 element
		ElectionEvent electionEvent = electionEventRepository.findById("51").orElseThrow(IllegalStateException::new);
		List<Representation> list = repository
				.findLowestAvailableRepresentationByElectionEvent(electionEvent, electionEvent.getEncryptionParameters().getId(),
						new BigInteger(electionEvent.getEncryptionParameters().getEncryptionParameterG()), PageRequest.of(0, 1));
		assertEquals(1, list.size());
		List<BigInteger> primes = list.stream().map(r -> r.getPrimaryKey().getId()).collect(Collectors.toList());
		MatcherAssert.assertThat(primes, Matchers.is(expectedPrimesForElectionEvent1.subList(0, 1)));

		// election event 1, get all elements
		electionEvent = electionEventRepository.findById("51").orElseThrow(IllegalStateException::new);
		list = repository.findLowestAvailableRepresentationByElectionEvent(electionEvent, electionEvent.getEncryptionParameters().getId(),
				new BigInteger(electionEvent.getEncryptionParameters().getEncryptionParameterG()), PageRequest.of(0, 100));
		assertEquals(expectedPrimesForElectionEvent1.size(), list.size());
		primes = list.stream().map(r -> r.getPrimaryKey().getId()).collect(Collectors.toList());
		MatcherAssert.assertThat(primes, Matchers.is(expectedPrimesForElectionEvent1));
	}

	@Test
	@Transactional
	@DatabaseSetup(value = "classpath:db_test_datasets/ElectionRepresentationTest/initial_data.xml", type = DatabaseOperation.INSERT)
	@DatabaseTearDown(value = "classpath:db_test_datasets/ElectionRepresentationTest/initial_data.xml", type = DatabaseOperation.DELETE)
	public void check_query_bring_elements_expected_bigger_than_g() {

		final List<BigInteger> expectedPrimesForElectionEvent2 = Arrays
				.asList(BigInteger.valueOf(23), BigInteger.valueOf(29), BigInteger.valueOf(37), BigInteger.valueOf(53), BigInteger.valueOf(59),
						BigInteger.valueOf(67), BigInteger.valueOf(73), BigInteger.valueOf(83), BigInteger.valueOf(89), BigInteger.valueOf(107),
						BigInteger.valueOf(109), BigInteger.valueOf(113), BigInteger.valueOf(127), BigInteger.valueOf(139));

		// election event 2, get all elements
		final ElectionEvent electionEvent = electionEventRepository.findById("52").orElseThrow(IllegalStateException::new);
		List<Representation> list = repository
				.findLowestAvailableRepresentationByElectionEvent(electionEvent, electionEvent.getEncryptionParameters().getId(),
						new BigInteger(electionEvent.getEncryptionParameters().getEncryptionParameterG()), PageRequest.of(0, 100));
		List<BigInteger> primes = list.stream().map(r -> r.getPrimaryKey().getId()).collect(Collectors.toList());
		MatcherAssert.assertThat(primes, Matchers.is(expectedPrimesForElectionEvent2));

		// election event 2, get just 1 element
		list = repository.findLowestAvailableRepresentationByElectionEvent(electionEvent, electionEvent.getEncryptionParameters().getId(),
				new BigInteger(electionEvent.getEncryptionParameters().getEncryptionParameterG()), PageRequest.of(0, 1));
		primes = list.stream().map(r -> r.getPrimaryKey().getId()).collect(Collectors.toList());
		assertEquals(1, list.size());
		MatcherAssert.assertThat(primes, Matchers.is(expectedPrimesForElectionEvent2.subList(0, 1)));
	}
}
