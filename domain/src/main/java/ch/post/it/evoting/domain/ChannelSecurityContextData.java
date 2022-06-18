/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;

import java.math.BigInteger;

import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableBigInteger;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;

/**
 * Centralizes the addition of the context data to each message - according to the section "Channel Security" in the system specification.
 */
public final class ChannelSecurityContextData {

	private ChannelSecurityContextData() {
		// utility class
	}

	/**
	 * @param nodeId          j, the ID of the node.
	 * @param electionEventId ee, the election event ID.
	 * @return The additional context data for the message ( pkCCRj , ELpk,j , πELpk,j ).
	 */
	public static Hashable controlComponentKeys(final int nodeId, final String electionEventId) {

		return HashableList.of(HashableString.from("OnlineCC keys"), HashableBigInteger.from(BigInteger.valueOf(nodeId)),
				HashableString.from(electionEventId));
	}

	/**
	 * @param electionEventId       ee, the election event ID.
	 * @param verificationCardSetId vcs, the ID of the verification card set.
	 * @return The additional context data for the message ( vc,K, cpCC, cck, LpCC ).
	 */
	public static Hashable setupComponentVerificationData(final String electionEventId, final String verificationCardSetId) {

		return HashableList.of(HashableString.from("verification data"), HashableString.from(electionEventId),
				HashableString.from(verificationCardSetId));
	}

	/**
	 * @param nodeId                j, the ID of the node.
	 * @param electionEventId       ee, the election event ID.
	 * @param verificationCardSetId vcs, the ID of the verification card set.
	 * @return The additional context data for the message (Kj ,Kcj , cexpPCC,j , cexpCK,j , πexpPCC,j , πexpCK,j ).
	 */
	public static Hashable controlComponentCodeShares(final int nodeId, final String electionEventId, final String verificationCardSetId) {

		return HashableList.of(HashableString.from("encrypted code shares"), HashableBigInteger.from(BigInteger.valueOf(nodeId)),
				HashableString.from(electionEventId), HashableString.from(verificationCardSetId));
	}

	/**
	 * @param electionEventId       the election event id. Must be non-null and a valid UUID.
	 * @param verificationCardSetId the verification card set id. Must be non-null and a valid UUID.
	 * @return The additional context data for the message L<sub>lVCC</sub>.
	 */
	public static Hashable setupComponentLVCCAllowList(final String electionEventId, final String verificationCardSetId) {
		validateUUID(electionEventId);
		validateUUID(verificationCardSetId);

		return HashableList.of(HashableString.from("lvcc allow list"), HashableString.from(electionEventId),
				HashableString.from(verificationCardSetId));
	}

	/**
	 * @param electionEventId       ee, the election event ID.
	 * @param verificationCardSetId vcs, the ID of the verification card set.
	 * @return The additional context data for the message CMtable.
	 */
	public static Hashable setupComponentCMTable(final String electionEventId, final String verificationCardSetId) {

		return HashableList.of(HashableString.from("cm table"), HashableString.from(electionEventId), HashableString.from(verificationCardSetId));
	}

	/**
	 * @param electionEventId       ee, the election event ID.
	 * @param verificationCardSetId vcs, the ID of the verification card set.
	 * @return The additional context data for the message VCks.
	 */
	public static Hashable setupComponentVerificationCardKeyStores(final String electionEventId, final String verificationCardSetId) {

		return HashableList.of(HashableString.from("vc keystore"), HashableString.from(electionEventId), HashableString.from(verificationCardSetId));
	}

	/**
	 * @param electionEventId ee, the election event ID.
	 * @return The additional context data for the message ( Hash_1, ..., Hash_k ).
	 */
	public static Hashable electoralBoardHashes(final String electionEventId) {

		return HashableList.of(HashableString.from("electoral board hashes"), HashableString.from(electionEventId));
	}

	/**
	 * @param electionEventId ee, the election event ID.
	 * @return The additional context data for the message ( {pkCCRj}4j=1, pkCCR, {ELpk,j}4j=1, EBpk, ELpk).
	 */
	public static Hashable setupComponentPublicKeys(final String electionEventId) {

		return HashableList.of(HashableString.from("public keys"), HashableString.from("setup"), HashableString.from(electionEventId));
	}

	/**
	 * @param electionEventId       ee, the election event ID.
	 * @param verificationCardSetId vcs, the verification card set ID.
	 * @return The additional context data for the message ( vc, K, pTable ).
	 */
	public static Hashable setupComponentTallyData(final String electionEventId, final String verificationCardSetId) {

		return HashableList.of(HashableString.from("tally data"), HashableString.from(electionEventId), HashableString.from(verificationCardSetId));
	}

	/**
	 * @param electionEventId       ee, the election event ID.
	 * @param verificationCardSetId vcs, the ID of the verification card set.
	 * @param verificationCardId    vcid, the ID of the verification card.
	 * @return The additional context data for the message ( E1, E2, e E1, πExp, πEqEnc ).
	 */
	public static Hashable votingServerVote(final String electionEventId, final String verificationCardSetId, final String verificationCardId) {

		return HashableList.of(HashableString.from("encrypted vote"), HashableString.from(electionEventId),
				HashableString.from(verificationCardSetId), HashableString.from(verificationCardId));
	}

	/**
	 * @param nodeId                j, the ID of the node.
	 * @param electionEventId       ee, the election event ID.
	 * @param verificationCardSetId vcs, the ID of the verification card set.
	 * @param verificationCardId    vcid, the ID of the verification card.
	 * @return The additional context data for the message ( dj, πdecPCC,j ).
	 */
	public static Hashable controlComponentPartialDecrypt(final int nodeId, final String electionEventId, final String verificationCardSetId,
			final String verificationCardId) {

		return HashableList.of(HashableString.from("partial decrypt"), HashableBigInteger.from(BigInteger.valueOf(nodeId)),
				HashableString.from(electionEventId), HashableString.from(verificationCardSetId), HashableString.from(verificationCardId));
	}

	/**
	 * @param nodeId                j, the ID of the node.
	 * @param electionEventId       ee, the election event ID.
	 * @param verificationCardSetId vcs, the ID of the verification card set.
	 * @param verificationCardId    vcid, the ID of the verification card.
	 * @return The additional context data for the message lCCj,id.
	 */
	public static Hashable controlComponentLCCShare(final int nodeId, final String electionEventId, final String verificationCardSetId,
			final String verificationCardId) {

		return HashableList.of(HashableString.from("lcc share"), HashableBigInteger.from(BigInteger.valueOf(nodeId)),
				HashableString.from(electionEventId), HashableString.from(verificationCardSetId), HashableString.from(verificationCardId));
	}

	/**
	 * @param electionEventId       ee, the election event ID.
	 * @param verificationCardSetId vcs, the ID of the verification card set.
	 * @param verificationCardId    vcid, the ID of the verification card.
	 * @return The additional context data for the message CKid.
	 */
	public static Hashable votingServerConfirm(final String electionEventId, final String verificationCardSetId, final String verificationCardId) {

		return HashableList.of(HashableString.from("confirmation key"), HashableString.from(electionEventId),
				HashableString.from(verificationCardSetId),
				HashableString.from(verificationCardId));
	}

	/**
	 * @param nodeId                j, the ID of the node.
	 * @param electionEventId       ee, the election event ID.
	 * @param verificationCardSetId vcs, the ID of the verification card set.
	 * @param verificationCardId    vcid, the ID of the verification card.
	 * @return The additional context data for the message hlVCCid,j.
	 */
	public static Hashable controlComponenthlVCC(final int nodeId, final String electionEventId, final String verificationCardSetId,
			final String verificationCardId) {

		return HashableList.of(HashableString.from("hlvcc"), HashableBigInteger.from(BigInteger.valueOf(nodeId)),
				HashableString.from(electionEventId), HashableString.from(verificationCardSetId), HashableString.from(verificationCardId));
	}

	/**
	 * @param nodeId                j, the ID of the node.
	 * @param electionEventId       ee, the election event ID.
	 * @param verificationCardSetId vcs, the ID of the verification card set.
	 * @param verificationCardId    vcid, the ID of the verification card.
	 * @return The additional context data for the message lVCCid,j.
	 */
	public static Hashable controlComponentlVCCShare(final int nodeId, final String electionEventId, final String verificationCardSetId,
			final String verificationCardId) {

		return HashableList.of(HashableString.from("lvcc share"), HashableBigInteger.from(BigInteger.valueOf(nodeId)),
				HashableString.from(electionEventId), HashableString.from(verificationCardSetId), HashableString.from(verificationCardId));
	}

	/**
	 * @param nodeId          j, the ID of the node.
	 * @param electionEventId ee, the election event ID.
	 * @param ballotBoxId     bb, the election event ID.
	 * @return The additional context data for the message c<sub>init,1</sub>.
	 */
	public static Hashable controlComponentBallotBox(final int nodeId, final String electionEventId, final String ballotBoxId) {
		return HashableList.of(HashableString.from("ballotbox"), HashableBigInteger.from(BigInteger.valueOf(nodeId)),
				HashableString.from(electionEventId), HashableString.from(ballotBoxId));
	}

	/**
	 * @param nodeId          j, the ID of the node.
	 * @param electionEventId ee, the election event ID.
	 * @param ballotBoxId     bb, the election event ID.
	 * @return The additional context data for the message (c<sub>mix,j</sub>, π<sub>mix,j</sub>, c<sub>dec,j</sub>, π<sub>dec,j</sub>).
	 */
	public static Hashable controlComponentShuffle(final int nodeId, final String electionEventId, final String ballotBoxId) {

		return HashableList.of(HashableString.from("shuffle"), HashableBigInteger.from(BigInteger.valueOf(nodeId)),
				HashableString.from(electionEventId), HashableString.from(ballotBoxId));
	}

	/**
	 * @param electionEventId ee, the election event ID.
	 * @param ballotBoxId     bb, the election event ID.
	 * @return The additional context data for the message ( c<sub>mix,5</sub>, π<sub>mix,5</sub>, m, π<sub>dec,5</sub>).
	 */
	public static Hashable tallyComponentShuffle(final String electionEventId, final String ballotBoxId) {

		return HashableList.of(HashableString.from("shuffle"), HashableString.from("offline"), HashableString.from(electionEventId),
				HashableString.from(ballotBoxId));
	}

	/**
	 * @param electionEventId ee, the election event ID.
	 * @param ballotBoxId     bb, the election event ID.
	 * @return The additional context data for the message Lvotes.
	 */
	public static Hashable tallyComponentVotes(final String electionEventId, final String ballotBoxId) {

		return HashableList.of(HashableString.from("decoded votes"), HashableString.from(electionEventId), HashableString.from(ballotBoxId));
	}

}
