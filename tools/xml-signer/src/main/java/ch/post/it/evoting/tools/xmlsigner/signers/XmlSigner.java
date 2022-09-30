/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.xmlsigner.signers;

import java.nio.file.Path;
import java.security.SignatureException;
import java.util.function.BiConsumer;
import java.util.function.Function;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;

import ch.post.it.evoting.cryptoprimitives.domain.signature.Alias;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystore;
import ch.post.it.evoting.domain.xmlns.evotingconfig.Configuration;

public abstract class XmlSigner<T> {

	private final SignatureKeystore<Alias> signatureKeystore;
	private final BiConsumer<T, byte[]> signatureSetter;
	private final Function<T, byte[]> signatureGetter;
	private final Function<T, Hashable> hashGetter;
	private final Function<T, Hashable> additionalHashGetter;
	private final Alias verifyAlias;

	protected XmlSigner(SignatureKeystore<Alias> signatureKeystore,
			BiConsumer<T, byte[]> signatureSetter,
			Function<T, byte[]> signatureGetter,
			Function<T, Hashable> hashGetter,
			Function<T, Hashable> additionalHashGetter,
			Alias verifyAlias) {
		this.signatureKeystore = signatureKeystore;
		this.signatureSetter = signatureSetter;
		this.signatureGetter = signatureGetter;
		this.hashGetter = hashGetter;
		this.additionalHashGetter = additionalHashGetter;
		this.verifyAlias = verifyAlias;
	}

	protected T load(final Path path) throws JAXBException {
		JAXBContext jaxbContext = JAXBContext.newInstance(Configuration.class);
		return (T) jaxbContext.createUnmarshaller().unmarshal(path.toFile());
	}

	protected void save(final Path path, T document) throws JAXBException {
		JAXBContext jaxbContext = JAXBContext.newInstance(Configuration.class);
		jaxbContext.createMarshaller().marshal(document, path.toFile());
	}

	public void sign(final Path path) throws JAXBException, SignatureException {

		T document = load(path);

		final Hashable hash = hashGetter.apply(document);
		final Hashable additionalHash = additionalHashGetter.apply(document);

		byte[] signature = signatureKeystore.generateSignature(hash, additionalHash);

		signatureSetter.accept(document, signature);

		save(path, document);
	}

	public boolean verify(final Path path) throws JAXBException, SignatureException {
		T document = load(path);

		final Hashable hash = hashGetter.apply(document);
		final Hashable additionalHash = additionalHashGetter.apply(document);
		final byte[] signature = signatureGetter.apply(document);

		return signatureKeystore.verifySignature(verifyAlias, hash, additionalHash, signature);
	}
}
