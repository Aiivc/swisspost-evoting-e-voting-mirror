/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.signers;

import java.net.URL;
import java.nio.file.Path;
import java.security.SignatureException;
import java.util.function.BiConsumer;
import java.util.function.Function;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Unmarshaller;
import javax.xml.validation.SchemaFactory;

import org.xml.sax.SAXException;

import ch.post.it.evoting.cryptoprimitives.domain.signature.Alias;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystore;

public abstract class XmlSigner<T> {

	private final SignatureKeystore<Alias> signatureKeystore;
	private final BiConsumer<T, byte[]> signatureSetter;
	private final Function<T, byte[]> signatureGetter;
	private final Function<T, Hashable> hashGetter;
	private final Function<T, Hashable> additionalContextDataHashGetter;
	private final Class<T> clazz;
	private final Alias verifyAlias;
	private final URL schema;

	protected XmlSigner(final SignatureKeystore<Alias> signatureKeystore,
			final BiConsumer<T, byte[]> signatureSetter,
			final Function<T, byte[]> signatureGetter,
			final Function<T, Hashable> hashGetter,
			final Function<T, Hashable> additionalContextDataHashGetter,
			final Alias verifyAlias,
			final Class<T> clazz,
			final URL schema) {
		this.signatureKeystore = signatureKeystore;
		this.signatureSetter = signatureSetter;
		this.signatureGetter = signatureGetter;
		this.hashGetter = hashGetter;
		this.additionalContextDataHashGetter = additionalContextDataHashGetter;
		this.clazz = clazz;
		this.verifyAlias = verifyAlias;
		this.schema = schema;
	}

	protected T load(final Path path) throws JAXBException, SAXException {
		final JAXBContext jaxbContext = JAXBContext.newInstance(this.clazz);
		Unmarshaller unmarshaller = jaxbContext.createUnmarshaller();
		if (this.schema != null) {
			unmarshaller.setSchema(SchemaFactory.newDefaultInstance().newSchema(this.schema));
		}
		return (T) unmarshaller.unmarshal(path.toFile());
	}

	protected void save(final Path path, final T document) throws JAXBException {
		final JAXBContext jaxbContext = JAXBContext.newInstance(this.clazz);
		jaxbContext.createMarshaller().marshal(document, path.toFile());
	}

	public void sign(final Path path) throws JAXBException, SignatureException, SAXException {

		final T document = load(path);

		final Hashable hash = hashGetter.apply(document);
		final Hashable additionalHash = additionalContextDataHashGetter.apply(document);

		final byte[] signature = signatureKeystore.generateSignature(hash, additionalHash);

		signatureSetter.accept(document, signature);

		save(path, document);
	}

	public boolean verify(final Path path) throws JAXBException, SignatureException, SAXException {
		final T document = load(path);

		final Hashable hash = hashGetter.apply(document);
		final Hashable additionalHash = additionalContextDataHashGetter.apply(document);
		final byte[] signature = signatureGetter.apply(document);

		return signatureKeystore.verifySignature(verifyAlias, hash, additionalHash, signature);
	}
}
