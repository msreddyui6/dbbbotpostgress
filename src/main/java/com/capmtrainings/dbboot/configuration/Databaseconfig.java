package com.capmtrainings.dbboot.configuration;

import java.util.Arrays;
import java.util.List;

import jakarta.persistence.EntityManagerFactory;
import javax.sql.DataSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.config.java.AbstractCloudConfig;
import org.springframework.cloud.service.relational.DataSourceConfig;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import com.capmtrainings.dbboot.entities.*;



@Configuration
//@Profile({"local", "cf-test", "cf-dev", "cf-prod"})
public class Databaseconfig extends AbstractCloudConfig {

    Logger logger = LoggerFactory.getLogger(this.getClass());

    @Value("${vcap.services.mysql.credentials.username}")
    private String username;

    @Value("${vcap.services.mysql.credentials.password}")
    private String password;

    @Value("${vcap.services.mysql.credentials.hostname}")
    private String hostname;

    @Value("${vcap.services.mysql.credentials.port}")
    private String port;

    @Value("${vcap.services.mysql.credentials.dbname}")
    private String dbname;

    /**
     * Step 1:
     * Parse VCAP_SERVICES and create DataSource
     */
    @Bean
    public DataSource dataSource() {

        List<String> dataSourceNames = Arrays.asList(
                "BasicDbcpPooledDataSourceCreator",
                "TomcatJdbcPooledDataSourceCreator",
                "HikariCpPooledDataSourceCreator",
                "TomcatDbcpPooledDataSourceCreator"
        );

        DataSourceConfig dbConfig = new DataSourceConfig(dataSourceNames);

        DataSource dataSource = connectionFactory().dataSource(dbConfig);

        logger.info("Detected Host: " + hostname);
        logger.info("Detected Port: " + port);
        logger.info("Detected DB: " + dbname);

        return dataSource;
    }

    /**
     * Step 2a:
     * Create EntityManagerFactory
     */
    @Bean(name = "entityManagerFactory")
    public LocalContainerEntityManagerFactoryBean entityManagerFactory(DataSource dataSource) {

        return EntityManagerFactoryProvider.get(
                dataSource,
                Vendor.class.getPackage().getName()
        );
    }

    /**
     * Step 2b:
     * Create TransactionManager
     */
    @Bean(name = "transactionManager")
    public JpaTransactionManager transactionManager(
            EntityManagerFactory entityManagerFactory) {

        return new JpaTransactionManager(entityManagerFactory);
    }
}