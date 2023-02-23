/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

import javax.xml.XMLConstants;
import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Marshaller;
import javax.xml.bind.Unmarshaller;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParserFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Source;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerConfigurationException;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.sax.SAXSource;
import javax.xml.transform.stream.StreamResult;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;

import org.springframework.stereotype.Repository;
import org.w3c.dom.Document;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

@Repository
public abstract class XmlFileRepository<T> {

	private static final String XML_EXTENSION = ".xml";
	private static final String XSD_EXTENSION = ".xsd";

	/**
	 * Reads the provided source file, validates it against the provided schema file and returns the object of type {@code clazz} representing the
	 * source file.
	 *
	 * @param sourceFilePath     the path to the source file.
	 * @param schemaResourceName the path to the schema file.
	 * @param clazz              the class of the object to be returned.
	 * @return the object of type {@code clazz} representing the source file.
	 * @throws NullPointerException     if any of the inputs is null.
	 * @throws IllegalArgumentException if
	 *                                  <ul>
	 *                                      <li>the source file has not the XML extension or does not exist.</li>
	 *                                      <li>the schema file has not the XSD extension or does not exist.</li>
	 *                                  </ul>
	 */
	protected T read(final Path sourceFilePath, final String schemaResourceName, final Class<T> clazz) {
		checkNotNull(sourceFilePath);
		checkNotNull(schemaResourceName);
		checkNotNull(clazz);

		checkArgument(sourceFilePath.toString().toLowerCase(Locale.ENGLISH).endsWith(XML_EXTENSION),
				"The provided source file path does not target an XML file. [sourceFilePath: %s]", sourceFilePath);
		checkArgument(Files.exists(sourceFilePath), "The provided source file does not exist. [sourceFilePath: %s]", sourceFilePath);

		checkArgument(schemaResourceName.toLowerCase(Locale.ENGLISH).endsWith(XSD_EXTENSION),
				"The provided schema file path does not target an XSD file. [schemaResourceName: %s]", schemaResourceName);

		final JAXBContext jaxbContext = newJaxbContext(clazz);
		final Schema schema = loadSchema(schemaResourceName);
		final Unmarshaller jaxbUnmarshaller = createUnmarshaller(jaxbContext, schema);

		try (final FileInputStream fis = new FileInputStream(sourceFilePath.toFile())) {
			final SAXParserFactory spf = SAXParserFactory.newInstance();
			spf.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
			spf.setFeature("http://xml.org/sax/features/external-general-entities", false);
			spf.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
			spf.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
			spf.setNamespaceAware(true);
			final Source xmlSource = new SAXSource(spf.newSAXParser().getXMLReader(), new InputSource(fis));

			return clazz.cast(jaxbUnmarshaller.unmarshal(xmlSource));
		} catch (final JAXBException | FileNotFoundException | ParserConfigurationException | SAXException e) {
			throw new IllegalStateException(String.format("Failed to read xml file. [sourceFilePath: %s]", sourceFilePath), e);
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	/**
	 * Writes the provided object in the provided destination path while validating it against the provided schema file.
	 *
	 * @param object              the object to be written.
	 * @param schemaResourceName  the path to the schema file.
	 * @param destinationFilePath the path to the destination file.
	 * @return the path to the written destination file.
	 * @throws NullPointerException     if any of the inputs is null.
	 * @throws IllegalArgumentException if
	 *                                  <ul>
	 *                                      <li>the schema file has not the XSD extension or does not exist.</li>
	 *                                      <li>the destination file has not the XML extension.</li>
	 *                                  </ul>
	 */
	protected Path write(final T object, final String schemaResourceName, final Path destinationFilePath) {
		checkNotNull(object);
		checkNotNull(schemaResourceName);
		checkNotNull(destinationFilePath);

		checkArgument(schemaResourceName.toLowerCase(Locale.ENGLISH).endsWith(XSD_EXTENSION),
				"The provided schema file path does not target an XSD file. [schemaResourceName: %s]", schemaResourceName);

		checkArgument(destinationFilePath.toString().toLowerCase(Locale.ENGLISH).endsWith(XML_EXTENSION),
				"The provided destination file path does not target an XML file. [destinationFilePath: %s]", destinationFilePath);

		final JAXBContext jaxbContext = newJaxbContext(object.getClass());
		final Schema schema = loadSchema(schemaResourceName);
		final Marshaller jaxbMarshaller = createMarshaller(jaxbContext, schema);
		final Document document = newDocument();

		try {
			jaxbMarshaller.marshal(object, document);
		} catch (final JAXBException e) {
			throw new IllegalStateException(e);
		}

		final Transformer transformer = newTransformer();

		try (final OutputStream fileOutput = Files.newOutputStream(destinationFilePath)) {
			transformer.transform(new DOMSource(document), new StreamResult(fileOutput));
		} catch (final TransformerException e) {
			throw new IllegalStateException("Unable to create XML file.", e);
		} catch (final IOException e) {
			throw new IllegalStateException("Failed to create xml output file.", e);
		}

		return destinationFilePath;
	}

	private static Unmarshaller createUnmarshaller(final JAXBContext jaxbContext, final Schema schema) {
		final Unmarshaller jaxbUnmarshaller;
		try {
			jaxbUnmarshaller = jaxbContext.createUnmarshaller();
		} catch (final JAXBException e) {
			throw new IllegalStateException("Failed to create unmarshaller", e);
		}
		jaxbUnmarshaller.setSchema(schema);
		return jaxbUnmarshaller;
	}

	private Schema loadSchema(final String schemaResourceName) {
		final URL schemaUrl = this.getClass().getResource(schemaResourceName);
		final SchemaFactory schemaFactory = SchemaFactory.newDefaultInstance();
		try {
			schemaFactory.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "");
			schemaFactory.setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "file");

			return schemaFactory.newSchema(schemaUrl);
		} catch (final SAXException e) {
			throw new IllegalStateException(String.format("Could not create new schema. [schemaResourceName: %s]", schemaResourceName), e);
		}

	}

	private static Transformer newTransformer() {
		final TransformerFactory transformerFactory = TransformerFactory.newDefaultInstance();
		transformerFactory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
		transformerFactory.setAttribute(XMLConstants.ACCESS_EXTERNAL_STYLESHEET, "");

		final Transformer transformer;
		try {
			transformer = transformerFactory.newTransformer();
		} catch (final TransformerConfigurationException e) {
			throw new IllegalStateException("Failed to create transformer.", e);
		}
		transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "2");
		transformer.setOutputProperty(OutputKeys.INDENT, "yes");
		return transformer;
	}

	private static Marshaller createMarshaller(final JAXBContext jaxbContext, final Schema schema) {
		final Marshaller jaxbMarshaller;
		try {
			jaxbMarshaller = jaxbContext.createMarshaller();
		} catch (final JAXBException e) {
			throw new IllegalStateException("Failed to create marshaller.", e);
		}
		jaxbMarshaller.setSchema(schema);
		return jaxbMarshaller;
	}

	private static JAXBContext newJaxbContext(final Class<?> clazz) {
		final JAXBContext jaxbContext;
		try {
			jaxbContext = JAXBContext.newInstance(clazz);
		} catch (final JAXBException e) {
			throw new IllegalStateException("Failed to create JAXBContext.", e);
		}
		return jaxbContext;
	}

	private static Document newDocument() {
		final Document document;
		try {
			document = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
		} catch (final ParserConfigurationException e) {
			throw new IllegalStateException("Failed to create Document.", e);
		}
		return document;
	}

}
