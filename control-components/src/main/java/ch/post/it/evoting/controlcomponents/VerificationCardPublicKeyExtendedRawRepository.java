/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents;

import org.springframework.data.repository.CrudRepository;

import ch.post.it.evoting.controlcomponents.domain.primarykey.VerificationCardPublicKeyExtendedRawPrimaryKey;

interface VerificationCardPublicKeyExtendedRawRepository
		extends CrudRepository<VerificationCardPublicKeyExtendedRaw, VerificationCardPublicKeyExtendedRawPrimaryKey> {
}
