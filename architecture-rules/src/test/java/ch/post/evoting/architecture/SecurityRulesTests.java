/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.evoting.architecture;

import static com.tngtech.archunit.base.DescribedPredicate.describe;
import static com.tngtech.archunit.base.DescribedPredicate.not;
import static com.tngtech.archunit.core.domain.AccessTarget.Predicates.constructor;
import static com.tngtech.archunit.core.domain.JavaAccess.Predicates.target;
import static com.tngtech.archunit.core.domain.JavaAccess.Predicates.targetOwner;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.assignableTo;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.equivalentTo;
import static com.tngtech.archunit.core.domain.properties.HasName.Predicates.name;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.fields;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.methods;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import java.io.ObjectInputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.core.importer.Location;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTableEntry;

@AnalyzeClasses(packages = "ch.post.it.evoting", importOptions = { ExcludeSpecificPackages.class })
public class SecurityRulesTests {

	private static final DescribedPredicate<JavaClass> TEST_CODE = describe("test code",
			javaClass -> javaClass.getSource()
					.map(source -> source.getUri().toString())
					.filter(uri -> uri.contains("/test-classes/") || uri.contains("-tests.jar!"))
					.isPresent());

	@ArchTest
	static final ArchRule NO_CLASSES_SHOULD_CALL_TO_LOWER_CASE_WITHOUT_LOCALE = noClasses().should().callMethod(String.class, "toLowerCase");

	@ArchTest
	static final ArchRule NO_CLASSES_SHOULD_CALL_TO_UPPER_CASE_WITHOUT_LOCALE = noClasses().should().callMethod(String.class, "toUpperCase");

	@ArchTest
	static final ArchRule NO_CLASSES_SHOULD_CALL_LOCAL_DATE_NOW = noClasses().should().callMethod(LocalDate.class, "now");

	@ArchTest
	static final ArchRule NO_CLASSES_SHOULD_CALL_LOCAL_DATE_TIME_NOW = noClasses().should().callMethod(LocalDateTime.class, "now");

	@ArchTest
	static final ArchRule NON_STATIC_FIELDS_SHOULD_NOT_BE_PUBLIC = fields().that().areNotStatic().should().notBePublic();

	@ArchTest
	static final ArchRule TEST_CLASSES_SHOULD_USE_SETUP_ELECTION_UTILS_FOR_INSTANTIATING_PRIMES_MAPPING_TABLES = noClasses().that()
			.haveSimpleNameEndingWith("Test")
			.should().callMethod(PrimesMappingTable.class, "from", ImmutableList.class)
			.orShould().callConstructor(PrimesMappingTableEntry.class, String.class, PrimeGqElement.class, String.class, String.class);

	@ArchTest
	static final ArchRule NO_CLASSES_SHOULD_CALL_LOCAL_DATE_TIME_TO_STRING = noClasses().should().callMethod(LocalDateTime.class, "toString");

	@ArchTest
	static final ArchRule NO_CLASSES_SHOULD_CALL_CLASS_FOR_NAME = noClasses()
			.should().accessTargetWhere(targetOwner(equivalentTo(Class.class)).and(target(name("forName"))))
			.because("a class selected by an externally controlled name is an unsafe reflection (CWE-470), resolve it from an allowlist instead");

	@ArchTest
	static final ArchRule NO_CLASSES_SHOULD_CALL_CLASS_LOADER_LOAD_CLASS = noClasses()
			.should().accessTargetWhere(targetOwner(assignableTo(ClassLoader.class)).and(target(name("loadClass"))))
			.because("ClassLoader.loadClass selects a class by name just like Class.forName (CWE-470)");

	@ArchTest
	static final ArchRule JMS_LISTENERS_SHOULD_ONLY_TAKE_THE_RAW_JMS_MESSAGE = methods().that()
			.areAnnotatedWith("org.springframework.jms.annotation.JmsListener")
			.should().haveRawParameterTypes("jakarta.jms.Message")
			.because("a typed payload lets Spring convert, and so deserialize, a JMS ObjectMessage before the listener validates its type");

	@ArchTest
	static final ArchRule NO_CLASSES_SHOULD_CALL_OBJECT_MESSAGE_GET_OBJECT = noClasses()
			.should().accessTargetWhere(targetOwner(assignableTo("jakarta.jms.ObjectMessage")).and(target(name("getObject"))))
			.because("ObjectMessage.getObject() deserializes the message body with Java serialization (CWE-502)");

	@ArchTest
	static final ArchRule NO_NON_TEST_CLASSES_SHOULD_CONSTRUCT_OBJECT_INPUT_STREAM = noClasses().that(not(TEST_CODE))
			.should().accessTargetWhere(targetOwner(assignableTo(ObjectInputStream.class)).and(target(constructor())))
			.because("Java deserialization of untrusted data is unsafe (CWE-502), use JSON instead");

}

class ExcludeSpecificPackages implements ImportOption {
	@Override
	public boolean includes(final Location location) {
		return !location.contains("evotinglibraries") && !location.contains("cryptoprimitives");
	}
}
