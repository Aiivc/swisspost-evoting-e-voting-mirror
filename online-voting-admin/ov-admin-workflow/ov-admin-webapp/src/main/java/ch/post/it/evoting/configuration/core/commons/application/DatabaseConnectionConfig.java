/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.commons.application;

import java.sql.SQLException;

import javax.sql.DataSource;

import org.apache.commons.dbcp2.BasicDataSource;
import org.h2.tools.Server;
import org.springframework.context.ResourceLoaderAware;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.jdbc.datasource.init.DataSourceInitializer;
import org.springframework.jdbc.datasource.init.DatabasePopulator;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.orm.jpa.JpaVendorAdapter;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;

import ch.post.it.evoting.configuration.core.commons.application.exception.DBConfigException;
import ch.post.it.evoting.configuration.core.commons.application.properties.PropertiesLoader;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;

/**
 * The Class DatabaseConnectionConfig.
 */
@Configuration
public class DatabaseConnectionConfig extends ConnectionConfigPropertyProvider implements ResourceLoaderAware {

	/**
	 * The Constant DB_MODE.
	 */
	private static final String DB_MODE = "db.mode";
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
	 * The resource loader.
	 */
	private ResourceLoader resourceLoader;

	/**
	 * Entity manager factory.
	 *
	 * @return the local container entity manager factory bean
	 */
	@Bean
	public LocalContainerEntityManagerFactoryBean entityManagerFactory() {

		LogUtil.info("Creating Entity Manager Factory...");

		final String dbMode = PropertiesLoader.getProperty(DB_MODE);

		final LocalContainerEntityManagerFactoryBean em = new LocalContainerEntityManagerFactoryBean();
		em.setDataSource(dataSource());
		em.setPackagesToScan("org.baeldung.persistence.model");

		final JpaVendorAdapter vendorAdapter = new HibernateJpaVendorAdapter();
		em.setJpaVendorAdapter(vendorAdapter);

		if (dbMode.equals(DB_MODE_ORACLE)) {
			em.setJpaProperties(additionalOracleProperties());
		} else if (dbMode.equals(DB_MODE_H2) || dbMode.equals(DB_MODE_H2_TEST)) {
			em.setJpaProperties(additionalH2Properties(dbMode));
		}

		return em;
	}

	/**
	 * Data source.
	 *
	 * @return the driver manager data source
	 */
	@Bean
	public BasicDataSource dataSource() {

		LogUtil.info("Loading Datasource...");

		final BasicDataSource basicDataSource;
		final String dbMode = PropertiesLoader.getProperty(DB_MODE);

		if (!isDBModeSupported(dbMode)) {
			LogUtil.error("DB Mode is not supported: " + dbMode);
			throw new DBConfigException("DB Mode is not supported: " + dbMode);
		}

		LogUtil.info("Database Mode: " + dbMode);

		LogUtil.info("Loading DB connection properties...");

		if (dbMode.equals(DB_MODE_ORACLE)) {
			basicDataSource = loadOracleDriver();
		} else if (dbMode.equals(DB_MODE_H2)) {
			basicDataSource = loadLocalH2Driver();
		} else {
			basicDataSource = loadH2Driver();
		}

		return basicDataSource;
	}

	/**
	 * Data source initializer.
	 *
	 * @param dataSource the data source
	 * @return the data source initializer
	 */
	@Bean
	public DataSourceInitializer dataSourceInitializer(final DataSource dataSource) {

		final String dbMode = PropertiesLoader.getProperty(DB_MODE);

		final DataSourceInitializer initializer = new DataSourceInitializer();
		initializer.setDataSource(dataSource);
		if (dbMode != null && dbMode.equals(DB_MODE_H2_TEST)) {
			initializer.setDatabasePopulator(databasePopulator());
		}
		return initializer;
	}

	/**
	 * H2 web server.
	 *
	 * @return the server
	 * @throws SQLException the SQL exception
	 */
	@Bean(initMethod = "start", destroyMethod = "stop")
	public Server h2WebServer() throws SQLException {
		return Server.createWebServer("-web", "-webAllowOthers", "-webPort", "8082");
	}

	/**
	 * H2 server.
	 *
	 * @return the org.h2.tools. server
	 * @throws SQLException the SQL exception
	 */
	@Bean(initMethod = "start", destroyMethod = "stop")
	@DependsOn(value = "h2WebServer")
	public Server h2Server() throws SQLException {
		return Server.createTcpServer("-tcp", "-tcpAllowOthers", "-tcpPort", "9092");
	}

	/**
	 * Sets the resource loader.
	 *
	 * @param resourceLoader the new resource loader
	 * @see org.springframework.context.ResourceLoaderAware#setResourceLoader(org.springframework.core.io.ResourceLoader)
	 */
	@Override
	public void setResourceLoader(final ResourceLoader resourceLoader) {
		this.resourceLoader = resourceLoader;
	}

	/**
	 * Database populator.
	 *
	 * @return the database populator
	 */
	protected DatabasePopulator databasePopulator() {
		final ResourceDatabasePopulator populator = new ResourceDatabasePopulator();
		populator.addScript(loadSQLResource("create_schema.sql"));
		populator.addScript(loadSQLResource("alter_statements.sql"));
		populator.addScript(loadSQLResource("configuration_workflow/insert_default_users.sql"));
		populator.addScript(loadSQLResource("configuration_workflow/insert_default_roles.sql"));
		populator.addScript(loadSQLResource("configuration_workflow/insert_default_permissions.sql"));
		populator.addScript(loadSQLResource("configuration_workflow/insert_default_user_roles.sql"));
		populator.addScript(loadSQLResource("configuration_workflow/insert_default_role_permissions.sql"));
		populator.addScript(loadSQLResource("configuration_workflow/insert_default_tenants.sql"));
		populator.addScript(loadSQLResource("backoffice_election_Info/insert_default_administration_authorities_info.sql"));
		populator.addScript(loadSQLResource("configuration_workflow/insert_default_electionEventSettings.sql"));
		populator.addScript(loadSQLResource("configuration_workflow/insert_default_general_settings.sql"));
		populator.addScript(loadSQLResource("backoffice_election_Info/insert_default_electionEvents.sql"));
		populator.addScript(loadSQLResource("backoffice_election_Info/insert_default_electionEventsTranslations.sql"));
		populator.addScript(loadSQLResource("backoffice_election_Info/insert_default_electionEventCounters.sql"));
		populator.addScript(loadSQLResource("backoffice_election_Info/insert_default_contests.sql"));
		populator.addScript(loadSQLResource("backoffice_election_Info/insert_default_ballots.sql"));
		populator.addScript(loadSQLResource("backoffice_election_Info/insert_default_ballot_boxes.sql"));
		populator.addScript(loadSQLResource("backoffice_election_Info/insert_default_options_attributes.sql"));
		populator.addScript(loadSQLResource("backoffice_election_Info/insert_default_contests_ballots.sql"));
		populator.addScript(loadSQLResource("backoffice_election_Info/insert_default_voting_card_sets.sql"));
		populator.addScript(loadSQLResource("backoffice_election_Info/insert_default_electoral_authorities_info.sql"));
		populator.addScript(loadSQLResource("backoffice_election_Info/insert_default_contest_rules.sql"));
		populator.addScript(loadSQLResource("backoffice_election_Info/insert_default_proportional_representation.sql"));
		populator.addScript(loadSQLResource("backoffice_election_Info/insert_default_proportional_representation_data.sql"));
		populator.addScript(loadSQLResource("backoffice_election_Info/insert_default_proportional_representation_candidate.sql"));
		populator.addScript(loadSQLResource("backoffice_election_Info/insert_default_proportional_representation_candidate_data.sql"));
		populator.addScript(loadSQLResource("backoffice_election_Info/insert_default_contest_default_rules.sql"));

		return populator;
	}

	/**
	 * Load sql resource.
	 *
	 * @param sqlFileName the sql file name
	 * @return the resource
	 */
	protected Resource loadSQLResource(final String sqlFileName) {
		LogUtil.info("Loading " + sqlFileName + "...");
		return resourceLoader.getResource("classpath:db/" + sqlFileName);
	}
}
