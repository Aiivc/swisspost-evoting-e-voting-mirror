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
	public static Hashable onlineCCKeys(int nodeId, String electionEventId) {

		return HashableList.of(HashableString.from("OnlineCC keys"), HashableBigInteger.from(BigInteger.valueOf(nodeId)),
				HashableString.from(electionEventId));
	}

	/**
	 * @param electionEventId       ee, the election event ID.
	 * @param verificationCardSetId vcs, the ID of the verification card set.
	 * @return The additional context data for the message ( vc,K, cpCC, cck, LpCC ).
	 */
	public static Hashable verificationData(String electionEventId, String verificationCardSetId) {

		return HashableList.of(HashableString.from("verification data"), HashableString.from(electionEventId),
				HashableString.from(verificationCardSetId));
	}

	/**
	 * @param nodeId                j, the ID of the node.
	 * @param electionEventId       ee, the election event ID.
	 * @param verificationCardSetId vcs, the ID of the verification card set.
	 * @return The additional context data for the message (Kj ,Kcj , cexpPCC,j , cexpCK,j , πexpPCC,j , πexpCK,j ).
	 */
	public static Hashable encryptedCodeShares(int nodeId, String electionEventId, String verificationCardSetId) {

		return HashableList.of(HashableString.from("encrypted code shares"), HashableBigInteger.from(BigInteger.valueOf(nodeId)),
				HashableString.from(electionEventId), HashableString.from(verificationCardSetId));
	}

	/**
	 * @param electionEventId the election event id. Must be non-null and a valid UUID.
	 * @param verificationCardSetId the verification card set id. Must be non-null and a valid UUID.
	 * @return The additional context data for the message LlVCC.
	 */
	public static Hashable longVoteCastReturnCodesAllowList(final String electionEventId, final String verificationCardSetId) {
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
	public static Hashable cmTable(String electionEventId, String verificationCardSetId) {

		return HashableList.of(HashableString.from("cm table"), HashableString.from(electionEventId), HashableString.from(verificationCardSetId));
	}

	/**
	 * @param electionEventId ee, the election event ID.
	 * @return The additional context data for the message ( Hash_1, ..., Hash_k ).
	 */
	public static Hashable electoralBoardHashes(String electionEventId) {

		return HashableList.of(HashableString.from("electoral board hashes"), HashableString.from(electionEventId));
	}

	/**
	 * @param electionEventId ee, the election event ID.
	 * @return The additional context data for the message ( {pkCCRj}4j=1, pkCCR, {ELpk,j}4j=1, EBpk, ELpk).
	 */
	public static Hashable publicKeys(String electionEventId) {

		return HashableList.of(HashableString.from("public keys"), HashableString.from("setup"), HashableString.from(electionEventId));
	}

	/**
	 * @param electionEventId ee, the election event ID.
	 * @return The additional context data for the message pTable.
	 */
	public static Hashable mappingTable(String electionEventId) {

		return HashableList.of(HashableString.from("mapping table"), HashableString.from(electionEventId));
	}

	/**
	 * @param electionEventId       ee, the election event ID.
	 * @param verificationCardSetId vcs, the ID of the verification card set.
	 * @param verificationCardId    vcid, the ID of the verification card.
	 * @return The additional context data for the message ( E1, E2, e E1, πExp, πEqEnc ).
	 */
	public static Hashable encryptedVote(String electionEventId, String verificationCardSetId, String verificationCardId) {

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
	public static Hashable partialDecrypt(int nodeId, String electionEventId, String verificationCardSetId, String verificationCardId) {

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
	public static Hashable lccShare(int nodeId, String electionEventId, String verificationCardSetId, String verificationCardId) {

		return HashableList.of(HashableString.from("lcc share"), HashableBigInteger.from(BigInteger.valueOf(nodeId)),
				HashableString.from(electionEventId), HashableString.from(verificationCardSetId), HashableString.from(verificationCardId));
	}

	/**
	 * @param electionEventId       ee, the election event ID.
	 * @param verificationCardSetId vcs, the ID of the verification card set.
	 * @param verificationCardId    vcid, the ID of the verification card.
	 * @return The additional context data for the message CKid.
	 */
	public static Hashable confirmationKey(String electionEventId, String verificationCardSetId, String verificationCardId) {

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
	public static Hashable hlvcc(int nodeId, String electionEventId, String verificationCardSetId, String verificationCardId) {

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
	public static Hashable lvccShare(int nodeId, String electionEventId, String verificationCardSetId, String verificationCardId) {

		return HashableList.of(HashableString.from("lvcc share"), HashableBigInteger.from(BigInteger.valueOf(nodeId)),
				HashableString.from(electionEventId), HashableString.from(verificationCardSetId), HashableString.from(verificationCardId));
	}

	/**
	 * @param electionEventId ee, the election event ID.
	 * @param ballotBoxId     bb, the election event ID.
	 * @return The additional context data for the message cinit,1.
	 */
	public static Hashable ballotbox(String electionEventId, String ballotBoxId) {

		return HashableList.of(HashableString.from("ballotbox"), HashableString.from(electionEventId), HashableString.from(ballotBoxId));
	}

	/**
	 * @param nodeId          j, the ID of the node.
	 * @param electionEventId ee, the election event ID.
	 * @param ballotBoxId     bb, the election event ID.
	 * @return The additional context data for the message ( cmix,j , πmix,j , cdec,j , πdec,j ).
	 */
	public static Hashable shuffle(int nodeId, String electionEventId, String ballotBoxId) {

		return HashableList.of(HashableString.from("shuffle"), HashableBigInteger.from(BigInteger.valueOf(nodeId)),
				HashableString.from(electionEventId), HashableString.from(ballotBoxId));
	}

	/**
	 * @param electionEventId ee, the election event ID.
	 * @param ballotBoxId     bb, the election event ID.
	 * @return The additional context data for the message ( cmix,5, πmix,5,m, πdec,5 ).
	 */
	public static Hashable shuffleOffline(String electionEventId, String ballotBoxId) {

		return HashableList.of(HashableString.from("shuffle"), HashableString.from("offline"), HashableString.from(electionEventId),
				HashableString.from(ballotBoxId));
	}

	/**
	 * @param electionEventId ee, the election event ID.
	 * @param ballotBoxId     bb, the election event ID.
	 * @return The additional context data for the message Lvotes.
	 */
	public static Hashable decodedVotes(String electionEventId, String ballotBoxId) {

		return HashableList.of(HashableString.from("decoded votes"), HashableString.from(electionEventId), HashableString.from(ballotBoxId));
	}

}
