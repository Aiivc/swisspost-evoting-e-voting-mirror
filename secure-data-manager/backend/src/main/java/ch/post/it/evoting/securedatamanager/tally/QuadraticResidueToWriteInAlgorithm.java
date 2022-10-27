/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.tally;

import static com.google.common.base.Preconditions.checkNotNull;

import java.math.BigInteger;

import org.bouncycastle.pqc.math.linearalgebra.IntegerFunctions;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.ZqElement;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;

/**
 * Implements the QuadraticResidueToWriteIn algorithm.
 */
@Service
public class QuadraticResidueToWriteInAlgorithm {

	private final IntegerToWriteInAlgorithm integerToWriteInAlgorithm;

	public QuadraticResidueToWriteInAlgorithm(final IntegerToWriteInAlgorithm integerToWriteInAlgorithm) {
		this.integerToWriteInAlgorithm = integerToWriteInAlgorithm;
	}

	/**
	 * Maps a quadratic residue to a write-in string.
	 *
	 * @param quadraticResidue y, the quadratic residue as a {@link GqElement}. Must be non-null.
	 * @return the corresponding write-in string.
	 * @throws NullPointerException if the input is null.
	 */
	public String quadraticResidueToWriteIn(final GqElement quadraticResidue) {

		// Input.
		final GqElement y = checkNotNull(quadraticResidue);

		// Operation.
		final ZqElement x = sqrtAndMod(y);

		return integerToWriteInAlgorithm.integerToWriteIn(x);
	}

	/**
	 * @return the square root mod p of {@code y} in {@link ZqGroup} of same order as {@code encryptionGroup}.
	 */
	private ZqElement sqrtAndMod(final GqElement y) {
		final GqGroup gqGroup = y.getGroup();
		final ZqGroup zqGroup = ZqGroup.sameOrderAs(gqGroup);
		final BigInteger p = gqGroup.getP();

		// Computes sqrt(y) mod p
		final BigInteger x = IntegerFunctions.ressol(y.getValue(), p);

		// Takes the result in zqGroup
		final BigInteger xInZqGroup = zqGroup.isGroupMember(x) ? x : p.subtract(x);

		return ZqElement.create(xInZqGroup, zqGroup);
	}
}
