/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.evoting.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.fields;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.library.GeneralCodingRules;

@AnalyzeClasses(packages = "ch.post.it.evoting")
public class SecurityRulesTests {

	@ArchTest
	static final ArchRule NO_CLASSES_SHOULD_CALL_TO_LOWER_CASE_WITHOUT_LOCALE = noClasses().should().callMethod(String.class, "toLowerCase");

	@ArchTest
	static final ArchRule NO_CLASSES_SHOULD_CALL_TO_UPPER_CASE_WITHOUT_LOCALE = noClasses().should().callMethod(String.class, "toUpperCase");

	@ArchTest
	static final ArchRule NON_STATIC_FIELDS_SHOULD_NOT_BE_PUBLIC = fields().that().areNotStatic().should().notBePublic();

	@ArchTest
	static final ArchRule TEST_CLASSES_SHOULD_RESIDE_IN_THE_SAME_PACKAGE_AS_IMPLEMENTATION = GeneralCodingRules.testClassesShouldResideInTheSamePackageAsImplementation();

}
