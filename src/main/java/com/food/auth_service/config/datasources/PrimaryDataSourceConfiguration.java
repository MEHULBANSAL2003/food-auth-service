package com.food.auth_service.config.datasources;


import com.zaxxer.hikari.HikariDataSource;
import jakarta.persistence.EntityManagerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.Map;

@Configuration
@EnableTransactionManagement
@EnableJpaRepositories(
  basePackages = "com.food.auth_service.repository",
  entityManagerFactoryRef = "primaryEntityManagerFactory",
  transactionManagerRef = "primaryTransactionManager")
public class PrimaryDataSourceConfiguration {

@Bean
@ConfigurationProperties(prefix = "spring.datasource.primary")
  public HikariDataSource primaryDataSource() {
    return new HikariDataSource();
  }


  @Bean(name = "primaryEntityManagerFactory")
  @Primary
  public LocalContainerEntityManagerFactoryBean primaryEntityManagerFactory(
    @Qualifier("primaryDataSource") DataSource dataSource,
    @Value("${spring.jpa.ddl-auto}") String ddlAuto,
    @Value("${spring.jpa.show-sql:false}") boolean showSql,
    @Value("${spring.jpa.format-sql:false}") boolean formatSql) {

    LocalContainerEntityManagerFactoryBean emf = new LocalContainerEntityManagerFactoryBean();
    emf.setDataSource(dataSource);
    emf.setPackagesToScan("com.food.auth_service.entity");
    emf.setJpaVendorAdapter(new HibernateJpaVendorAdapter());

    Map<String, Object> props = new HashMap<>();
    props.put("hibernate.hbm2ddl.auto", ddlAuto);
    props.put("hibernate.show_sql", showSql);
    props.put("hibernate.format_sql", formatSql);
    props.put("hibernate.physical_naming_strategy",
      "org.hibernate.boot.model.naming.CamelCaseToUnderscoresNamingStrategy");
    emf.setJpaPropertyMap(props);

    return emf;
  }

  @Bean(name = "primaryTransactionManager")
  @Primary
  public PlatformTransactionManager primaryTransactionManager(
    @Qualifier("primaryEntityManagerFactory") EntityManagerFactory emf) {
    return new JpaTransactionManager(emf);
  }

}
