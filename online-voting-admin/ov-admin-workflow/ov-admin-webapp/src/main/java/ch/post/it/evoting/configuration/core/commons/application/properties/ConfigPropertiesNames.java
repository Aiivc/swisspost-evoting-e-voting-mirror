/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.commons.application.properties;

public enum ConfigPropertiesNames {

	DB_ORACLE_DRIVERCLASSNAME("db.oracle.driverClassName"), //
	DB_ORACLE_URL("db.oracle.url"), //
	DB_ORACLE_USERNAME("db.oracle.username"), //
	DB_ORACLE_PASSWORD("db.oracle.password"), //
	DB_H2_DRIVERCLASSNAME("db.h2.driverClassName"), //
	DB_H2_NAME("db.h2.name"), //
	DB_H2_USERNAME("db.h2.username"), //
	DB_H2_PASSWORD("db.h2.password"), //
	DB_MODE("db.mode"), //
	IMPORT_STRATEGY("import.strategy"), //
	VOTER_MATERIAL_CONTEXT_URL("VOTER_MATERIAL_CONTEXT_URL"), //
	VOTER_MATERIAL_CREDENTIALS_PATH("VOTER_MATERIAL_CREDENTIALS_PATH"), //
	VOTING_WORKFLOW_CONTEXT_URL("VOTING_WORKFLOW_CONTEXT_URL"), //
	VOTING_WORKFLOW_INFORMATIONS_PATH("VOTING_WORKFLOW_INFORMATIONS_PATH"), //
	TENANT_ID("tenant.id");

	private String nameKeyword;

	ConfigPropertiesNames(final String nameKeyword) {
		setNameKeyword(nameKeyword);
	}

	public String getNameKeyword() {
		return nameKeyword;
	}

	public void setNameKeyword(final String statusKeyWord) {
		this.nameKeyword = statusKeyWord;
	}

}
