package com.capmtrainings.dbboot.configuration;

import java.util.HashMap;
import java.util.Map;

import javax.sql.DataSource;

import org.springframework.instrument.classloading.SimpleLoadTimeWeaver;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.EclipseLinkJpaVendorAdapter;

public class EntityManagerFactoryProvider {

    public static LocalContainerEntityManagerFactoryBean get(
            DataSource dataSource,
            String... packagesToScan) {

        LocalContainerEntityManagerFactoryBean factoryBean =
                new LocalContainerEntityManagerFactoryBean();

        factoryBean.setPackagesToScan(packagesToScan);
        factoryBean.setDataSource(dataSource);

        factoryBean.setJpaPropertyMap(
                getJPAProperties(dataSource.getClass().getClassLoader())
        );

        factoryBean.setLoadTimeWeaver(new SimpleLoadTimeWeaver());
        factoryBean.setJpaVendorAdapter(new EclipseLinkJpaVendorAdapter());

        factoryBean.afterPropertiesSet();

        return factoryBean;
    }

    private static Map<String, Object> getJPAProperties(ClassLoader classLoader) {

        Map<String, Object> properties = new HashMap<>();

        properties.put("eclipselink.ddl-generation", "drop-and-create");
        properties.put("eclipselink.ddl-generation.output-mode", "database");
        properties.put("eclipselink.classloader", classLoader);
        properties.put("eclipselink.logging.level", "INFO");

        // Disable cache (important for cloud apps)
        properties.put("eclipselink.cache.shared.default", "false");

        return properties;
    }
}