/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.xml;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

import org.junit.jupiter.api.Test;

import ch.ech.xmlns.ech_0110._4.CandidateResultType;
import ch.ech.xmlns.ech_0110._4.CountingCircleResultsType;
import ch.ech.xmlns.ech_0110._4.Delivery;
import ch.ech.xmlns.ech_0110._4.ElectionGroupResultsType;
import ch.ech.xmlns.ech_0110._4.ElectionResultType;
import ch.ech.xmlns.ech_0110._4.EventResultDelivery;
import ch.ech.xmlns.ech_0222._1.ElectionRawDataType;
import ch.ech.xmlns.ech_0222._1.EventRawDataDelivery;
import ch.ech.xmlns.ech_0222._1.RawDataType;

class XmlNormalizerTest {

	@Test
	void normalizeOnDeliveryWithMalformedWriteIns() {
		final String malformedWriteIn = "test  two spaces";
		final Delivery delivery = createEch0110DeliveryWithWriteIn(malformedWriteIn);
		final Delivery normalizedDelivery = new XmlNormalizer().normalizeWriteInsEch0110(delivery);
		assertThat(normalizedDelivery)
				.usingRecursiveComparison()
				.isEqualTo(createEch0110DeliveryWithWriteIn("test two spaces"));
	}

	@Test
	void normalizeOnDeliveryWithWhitespaceWriteIn() {
		final String malformedWriteIn = " ";
		final Delivery delivery = createEch0110DeliveryWithWriteIn(malformedWriteIn);
		final Delivery normalizedDelivery = new XmlNormalizer().normalizeWriteInsEch0110(delivery);
		assertThat(normalizedDelivery)
				.usingRecursiveComparison()
				.isEqualTo(createEch0110DeliveryWithWriteIn("-"));
	}

	@Test
	void normalizeOnDeliveryWithNormalWriteIns() {
		final String malformedWriteIn = "test two spaces";
		final Delivery delivery = createEch0110DeliveryWithWriteIn(malformedWriteIn);
		final Delivery normalizedDelivery = new XmlNormalizer().normalizeWriteInsEch0110(delivery);
		assertThat(normalizedDelivery)
				.usingRecursiveComparison()
				.isEqualTo(createEch0110DeliveryWithWriteIn("test two spaces"));
	}

	@Test
	void normalizeOnDeliveryWithNoWriteIns() {
		final Delivery delivery = new Delivery();
		final Delivery normalizedDelivery = new XmlNormalizer().normalizeWriteInsEch0110(delivery);
		assertThat(normalizedDelivery)
				.usingRecursiveComparison()
				.isEqualTo(new Delivery());
	}

	@Test
	void normalizeOnEch0220DeliveryWithMalformedWriteIns() {
		final String malformedWriteIn = "test  two spaces";
		final ch.ech.xmlns.ech_0222._1.Delivery delivery = createEch0220DeliveryWithWriteIn(malformedWriteIn);
		final ch.ech.xmlns.ech_0222._1.Delivery normalizedDelivery = new XmlNormalizer().normalizeWriteInsEch0220(delivery);
		assertThat(normalizedDelivery)
				.usingRecursiveComparison()
				.isEqualTo(createEch0220DeliveryWithWriteIn("test two spaces"));
	}

	@Test
	void normalizeOnEch0220DeliveryWithWhitespaceWriteIns() {
		final String malformedWriteIn = " ";
		final ch.ech.xmlns.ech_0222._1.Delivery delivery = createEch0220DeliveryWithWriteIn(malformedWriteIn);
		final ch.ech.xmlns.ech_0222._1.Delivery normalizedDelivery = new XmlNormalizer().normalizeWriteInsEch0220(delivery);
		assertThat(normalizedDelivery)
				.usingRecursiveComparison()
				.isEqualTo(createEch0220DeliveryWithWriteIn("-"));
	}

	@Test
	void normalizeOnEch0220DeliveryWithNormalWriteIns() {
		final String malformedWriteIn = "test two spaces";
		final ch.ech.xmlns.ech_0222._1.Delivery delivery = createEch0220DeliveryWithWriteIn(malformedWriteIn);
		final ch.ech.xmlns.ech_0222._1.Delivery normalizedDelivery = new XmlNormalizer().normalizeWriteInsEch0220(delivery);
		assertThat(normalizedDelivery)
				.usingRecursiveComparison()
				.isEqualTo(createEch0220DeliveryWithWriteIn("test two spaces"));
	}

	@Test
	void normalizeOnEch0220DeliveryWithNoWriteIns() {
		final ch.ech.xmlns.ech_0222._1.Delivery delivery = new ch.ech.xmlns.ech_0222._1.Delivery();
		final ch.ech.xmlns.ech_0222._1.Delivery normalizedDelivery = new XmlNormalizer().normalizeWriteInsEch0220(delivery);
		assertThat(normalizedDelivery)
				.usingRecursiveComparison()
				.isEqualTo(new ch.ech.xmlns.ech_0222._1.Delivery());
	}

	private Delivery createEch0110DeliveryWithWriteIn(String writeIn) {
		final CandidateResultType candidateResultType = new CandidateResultType().withWriteIn(writeIn);
		final ElectionResultType.ProportionalElection proportionalElection = new ElectionResultType.ProportionalElection().withCandidate(
				candidateResultType);
		final ElectionResultType.MajoralElection majoralElection = new ElectionResultType.MajoralElection().withCandidate(candidateResultType);
		final ElectionResultType.ElectedCandidate electedCandidate = new ElectionResultType.ElectedCandidate().withWriteIn(writeIn);
		final ElectionResultType electionResultType = new ElectionResultType().withElectedCandidate(electedCandidate)
				.withMajoralElection(majoralElection).withProportionalElection(proportionalElection);
		final ElectionGroupResultsType electionGroupResultsType = new ElectionGroupResultsType().withElectionResults(electionResultType);
		final CountingCircleResultsType countingCircleResultsType = new CountingCircleResultsType().withElectionGroupResults(
				electionGroupResultsType);
		final EventResultDelivery eventResultDelivery = new EventResultDelivery();
		eventResultDelivery.withCountingCircleResults(countingCircleResultsType);
		final Delivery delivery = new Delivery();
		delivery.withResultDelivery(eventResultDelivery);
		return delivery;
	}

	private ch.ech.xmlns.ech_0222._1.Delivery createEch0220DeliveryWithWriteIn(String writeIn) {
		final ElectionRawDataType.BallotRawData.BallotPosition.Candidate candidate = new ElectionRawDataType.BallotRawData.BallotPosition.Candidate();
		candidate.withWriteIn(writeIn);
		final ElectionRawDataType.BallotRawData.BallotPosition ballotPosition = new ElectionRawDataType.BallotRawData.BallotPosition();
		ballotPosition.withCandidate(candidate);
		final ElectionRawDataType.BallotRawData ballotRawData = new ElectionRawDataType.BallotRawData();
		ballotRawData.withBallotPosition(ballotPosition);
		final ElectionRawDataType electionRawDataType = new ElectionRawDataType();
		electionRawDataType.withBallotRawData(ballotRawData);
		final RawDataType.CountingCircleRawData.ElectionGroupBallotRawData electionGroupBallotRawData = new RawDataType.CountingCircleRawData.ElectionGroupBallotRawData();
		electionGroupBallotRawData.withElectionRawData(electionRawDataType);
		final RawDataType.CountingCircleRawData countingCircleRawData = new RawDataType.CountingCircleRawData();
		countingCircleRawData.withElectionGroupBallotRawData(electionGroupBallotRawData);
		final RawDataType rawDataType = new RawDataType();
		rawDataType.withCountingCircleRawData(countingCircleRawData);
		final EventRawDataDelivery eventRawDataDelivery = new EventRawDataDelivery();
		eventRawDataDelivery.withRawData(rawDataType);
		final ch.ech.xmlns.ech_0222._1.Delivery delivery = new ch.ech.xmlns.ech_0222._1.Delivery();
		return delivery.withRawDataDelivery(eventRawDataDelivery);
	}

}