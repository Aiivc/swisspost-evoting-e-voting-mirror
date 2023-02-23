/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

@AnalyzeClasses(packages = "ch.post.it.evoting.controlcomponent")
class ArchitectureTest {

	@ArchTest
	static final ArchRule noDepsFromConfigurationPackage = noClasses().that()
			.resideInAPackage("ch.post.it.evoting.controlcomponent.configuration..")
			.should().dependOnClassesThat()
			.resideInAnyPackage("ch.post.it.evoting.controlcomponent.voting..", "ch.post.it.evoting.controlcomponent.tally..");

	@ArchTest
	static final ArchRule noDepsFromTallyPackage = noClasses().that()
			.resideInAPackage("ch.post.it.evoting.controlcomponent.tally..")
			.should().dependOnClassesThat()
			.resideInAnyPackage("ch.post.it.evoting.controlcomponent.voting..", "ch.post.it.evoting.controlcomponent.configuration..");

	@ArchTest
	static final ArchRule noDepsFromVotingPackage = noClasses().that()
			.resideInAPackage("ch.post.it.evoting.controlcomponent.voting..")
			.should().dependOnClassesThat()
			.resideInAnyPackage("ch.post.it.evoting.controlcomponent.tally..", "ch.post.it.evoting.controlcomponent.configuration..");

}
