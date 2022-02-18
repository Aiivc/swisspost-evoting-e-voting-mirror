/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.commons.application;

import java.util.Properties;

import org.apache.commons.dbcp2.BasicDataSource;

import ch.post.it.evoting.configuration.core.commons.application.properties.PropertiesLoader;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;

/**
 * The Class ConnectionConfigPropertyProvider.
 */
class ConnectionConfigPropertyProvider {

	/**
	 * The Constant DB_NAME.
	 */
	private static final String DB_NAME_H2 = "db.h2.name";

	/**
	 * The Constant DB_MODE_ORACLE.
	 */
	private static final String DB_MODE_ORACLE = "oracle";

	/**
	 * The Constant DB_MODE_H2.
	 */
	private static final String DB_MODE_H2 = "h2";

	/**
	 * The constant DB_MODE_H2 test
	 */
	private static final String DB_MODE_H2_TEST = "h2_test";

	/**
	 * Additional h2 properties.
	 *
	 * @return the properties
	 */
	protected Properties additionalH2Properties(final String dbMode) {

		LogUtil.info("Setting H2 properties...");

		final Properties properties = new Properties();
		properties.setProperty("hibernate.dialect", "org.hibernate.dialect.H2Dialect");
		properties.setProperty("hibernate.format_sql", "true");
		properties.setProperty("hibernate.show_sql", "false");
		if (dbMode.equals(DB_MODE_H2_TEST)) {
			properties.setProperty("hibernate.default_schema", PropertiesLoader.getProperty(DB_NAME_H2));
		}
		return properties;
	}

	/**
	 * Additional oracle properties.
	 *
	 * @return the properties
	 */
	protected Properties additionalOracleProperties() {

		LogUtil.info("Setting Oracle properties...");

		final Properties properties = new Properties();
		properties.setProperty("hibernate.dialect", "org.hibernate.dialect.Oracle10gDialect");
		properties.setProperty("packagesToScan", "ch.post.it.evoting.configuration.model.entity");

		properties.setProperty("hibernate.format_sql", "false");
		properties.setProperty("hibernate.show_sql", "false");

		properties.setProperty("hibernate.default_schema", PropertiesLoader.getProperty("db.oracle.username"));

		properties.put("hibernate.jdbc.batch_size", "100");
		properties.put("hibernate.generate_statistics", "false");

		return properties;
	}

	/**
	 * Checks if is DB mode supported.
	 *
	 * @param dbMode the db mode
	 * @return true, if is DB mode supported
	 */
	protected boolean isDBModeSupported(final String dbMode) {
		boolean isSupported = false;

		if (dbMode.equals(DB_MODE_ORACLE) || dbMode.equals(DB_MODE_H2) || dbMode.equals(DB_MODE_H2_TEST)) {
			isSupported = true;
		}

		return isSupported;
	}

	/**
	 * Load oracle driver.
	 *
	 * @return the driver manager data source
	 */
	protected BasicDataSource loadOracleDriver() {

		final BasicDataSource driverManagerDataSource = new BasicDataSource();

		LogUtil.info("Driver Class Name: " + PropertiesLoader.getProperty("db.oracle.driverClassName"));

		driverManagerDataSource.setDriverClassName(PropertiesLoader.getProperty("db.oracle.driverClassName"));

		driverManagerDataSource.setUrl(PropertiesLoader.getProperty("db.oracle.url"));

		LogUtil.info("Url: " + PropertiesLoader.getProperty("db.oracle.url"));

		driverManagerDataSource.setUsername(PropertiesLoader.getProperty("db.oracle.username"));

		LogUtil.info("Username: " + PropertiesLoader.getProperty("db.oracle.username"));

		driverManagerDataSource.setPassword(PropertiesLoader.getProperty("db.oracle.password"));

		driverManagerDataSource.setInitialSize(10);

		return driverManagerDataSource;
	}

	/**
	 * Load h2 driver.
	 *
	 * @return the driver manager data source
	 */
	protected BasicDataSource loadH2Driver() {

		final BasicDataSource basicDataSource = new BasicDataSource();

		basicDataSource.setDriverClassName(PropertiesLoader.getProperty("db.h2.driverClassName"));

		LogUtil.info("Driver Class Name: " + PropertiesLoader.getProperty("db.h2.driverClassName"));

		final String dbName = PropertiesLoader.getProperty(DB_NAME_H2);
		final String url = "jdbc:h2:mem:" + dbName + ";MODE=ORACLE;" + "INIT=CREATE SCHEMA IF NOT EXISTS " + dbName + "\\;SET SCHEMA " + dbName;

		LogUtil.info("Url: " + url);

		basicDataSource.setUrl(url);

		basicDataSource.setUsername(PropertiesLoader.getProperty("db.h2.username"));

		LogUtil.info("Username: " + PropertiesLoader.getProperty("db.h2.username"));

		basicDataSource.setPassword(PropertiesLoader.getProperty("db.h2.password"));

		return basicDataSource;
	}

	/**
	 * Load h2 driver.
	 *
	 * @return the driver manager data source
	 */
	protected BasicDataSource loadLocalH2Driver() {

		final BasicDataSource basicDataSource = new BasicDataSource();

		basicDataSource.setDriverClassName(PropertiesLoader.getProperty("db.h2.driverClassName"));

		LogUtil.info("Driver Class Name: " + PropertiesLoader.getProperty("db.h2.driverClassName"));

		final String databaseLocation = PathProvider.getH2DatabaseFolder();
		final String url = "jdbc:h2:" + databaseLocation + "DB;MODE=ORACLE";

		LogUtil.info("Url: " + url);

		basicDataSource.setUrl(url);

		basicDataSource.setUsername(PropertiesLoader.getProperty("db.h2.username"));

		LogUtil.info("Username: " + PropertiesLoader.getProperty("db.h2.username"));

		basicDataSource.setPassword(PropertiesLoader.getProperty("db.h2.password"));

		return basicDataSource;
	}

}
