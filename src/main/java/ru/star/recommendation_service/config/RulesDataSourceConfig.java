package ru.star.recommendation_service.config;

import jakarta.persistence.EntityManagerFactory;
import liquibase.integration.spring.SpringLiquibase;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.jdbc.autoconfigure.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;

@Configuration
@EnableJpaRepositories(
        basePackages = "ru.star.recommendation_service.dynamicrule.repository",
        entityManagerFactoryRef = "rulesEntityManagerFactory",
        transactionManagerRef = "rulesTransactionManager"
)
public class RulesDataSourceConfig {

    // Свойства второй БД читаются из spring.datasource.rules.*
    @Bean
    @ConfigurationProperties("spring.datasource.rules")
    public DataSourceProperties rulesDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean(name = "rulesDataSource")
    public DataSource rulesDataSource(
            @Qualifier("rulesDataSourceProperties") DataSourceProperties properties
    ) {
        return properties.initializeDataSourceBuilder().build();
    }

    // Liquibase создаёт таблицы во второй БД
    @Bean
    public SpringLiquibase rulesLiquibase(
            @Qualifier("rulesDataSource") DataSource rulesDataSource
    ) {
        SpringLiquibase liquibase = new SpringLiquibase();
        liquibase.setDataSource(rulesDataSource);
        liquibase.setChangeLog("classpath:db/changelog/db.changelog-master.xml");
        return liquibase;
    }

    // @DependsOn: Hibernate проверяет схему только после работы Liquibase
    @Bean
    @DependsOn("rulesLiquibase")
    public LocalContainerEntityManagerFactoryBean rulesEntityManagerFactory(
            EntityManagerFactoryBuilder builder,
            @Qualifier("rulesDataSource") DataSource rulesDataSource
    ) {
        return builder
                .dataSource(rulesDataSource)
                .packages("ru.star.recommendation_service.dynamicrule.entity")
                .persistenceUnit("rules")
                .build();
    }

    @Bean
    public PlatformTransactionManager rulesTransactionManager(
            @Qualifier("rulesEntityManagerFactory")
            EntityManagerFactory rulesEntityManagerFactory
    ) {
        return new JpaTransactionManager(rulesEntityManagerFactory);
    }
}