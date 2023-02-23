/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.hashable;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;

import javax.xml.XMLConstants;
import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Unmarshaller;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParserFactory;
import javax.xml.transform.Source;
import javax.xml.transform.sax.SAXSource;

import org.junit.jupiter.api.Test;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.domain.xmlns.evotingconfig.Configuration;

class HashableContestConfigurationFactoryTest {

	@Test
	void fromConfiguration() throws JAXBException, ParserConfigurationException, SAXException {
		try (final InputStream inputXml = this.getClass().getClassLoader().getResourceAsStream("configuration-anonymized.xml")) {
			final JAXBContext context = JAXBContext.newInstance(Configuration.class);
			final Unmarshaller unmarshaller = context.createUnmarshaller();

			final SAXParserFactory spf = SAXParserFactory.newInstance();
			spf.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
			spf.setFeature("http://xml.org/sax/features/external-general-entities", false);
			spf.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
			spf.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
			spf.setNamespaceAware(true);
			final Source xmlSource = new SAXSource(spf.newSAXParser().getXMLReader(), new InputSource(inputXml));

			final Configuration configuration = (Configuration) unmarshaller.unmarshal(xmlSource);
			final Hashable hashableConfiguration = HashableCantonConfigFactory.fromConfiguration(configuration);

			assertNotNull(hashableConfiguration);
		} catch (final IOException e) {
			throw new UncheckedIOException(e);
		}
	}
}