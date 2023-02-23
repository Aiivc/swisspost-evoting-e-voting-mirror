/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlSchemaType;
import javax.xml.bind.annotation.XmlType;
import javax.xml.bind.annotation.adapters.CollapsedStringAdapter;
import javax.xml.bind.annotation.adapters.XmlJavaTypeAdapter;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import ch.post.it.evoting.domain.xml.XmlUtils;

class XmlFileRepositoryTest {

	@TempDir
	static Path tempDir;
	private static String schemaPathString;
	private static TestXmlFileRepository xmlFileRepository;

	@BeforeAll
	static void setup() {
		schemaPathString = "/XmlFileRepositoryTest/test.xsd";
		xmlFileRepository = new TestXmlFileRepository();
	}

	@Test
	void cycleThroughFileRepresentationIsNotEquivalent() throws IOException {
		Path tempFile = Files.createFile(tempDir.resolve("test1.xml"));

		TestXmlClass dataToWrite = new TestXmlClass().withToken("test  two spaces");

		xmlFileRepository.write(dataToWrite, schemaPathString, tempFile);
		TestXmlClass readData = xmlFileRepository.read(tempFile, schemaPathString, TestXmlClass.class);

		assertNotEquals(dataToWrite.getToken(), readData.getToken());
	}

	@Test
	void cycleThroughFileRepresentationWithNormalisationIsEquivalent() throws IOException {
		Path tempFile = Files.createFile(tempDir.resolve("test2.xml"));

		TestXmlClass data = new TestXmlClass().withToken("test  two spaces");
		data.setToken(XmlUtils.xsTokenNormalize(data.getToken()));

		final TestXmlFileRepository xmlFileRepository = new TestXmlFileRepository();
		xmlFileRepository.write(data, schemaPathString, tempFile);
		TestXmlClass readData = xmlFileRepository.read(tempFile, schemaPathString, TestXmlClass.class);
		assertEquals(data.getToken(), readData.getToken());
	}


	static class TestXmlFileRepository extends XmlFileRepository<TestXmlClass> {}

	@XmlRootElement(name = "test")
	@XmlAccessorType(XmlAccessType.FIELD)
	@XmlType(name = "test", propOrder = { "token" })
	static public class TestXmlClass {

		@XmlElement(required = true)
		@XmlJavaTypeAdapter(CollapsedStringAdapter.class)
		@XmlSchemaType(name = "token")
		protected String token;

		public String getToken() {
			return token;
		}

		public void setToken(String value) {
			this.token = value;
		}

		public TestXmlClass withToken(String value) {
			setToken(value);
			return this;
		}

	}

}
