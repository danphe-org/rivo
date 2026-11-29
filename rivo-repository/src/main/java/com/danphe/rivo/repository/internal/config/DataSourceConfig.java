package com.danphe.rivo.repository.internal.config;

import com.danphe.rivo.common.config.AppConfig;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import jakarta.annotation.PostConstruct;
import java.sql.SQLException;
import java.time.LocalDateTime;
import javax.sql.DataSource;
import org.apache.ibatis.session.SqlSessionFactory;
import org.flywaydb.core.Flyway;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;

@Configuration
@MapperScan("com.danphe.rivo.repository.internal")
public class DataSourceConfig {

  private final AppConfig appConfig;

  public DataSourceConfig(AppConfig appConfig) {
    this.appConfig = appConfig;
  }

  @PostConstruct
  void migrate() {
    if (appConfig.isFlywayEnabled()) {
      Flyway flyway = Flyway.configure()
          .dataSource(
              appConfig.getDbUrl(),
              appConfig.getDbUsername(),
              appConfig.getDbPassword())
          .schemas(appConfig.getFlywaySchemas())
          .defaultSchema("system")
          .locations(appConfig.getFlywayLocations())
          .baselineOnMigrate(appConfig.isFlywayBaselineOnMigrate())
          .baselineVersion(appConfig.getFlywayBaselineVersion())
          .outOfOrder(true)
          .load();
      movePublicFlywayHistory(flyway.getConfiguration().getDataSource());
      flyway.migrate();
    }
  }

  private void movePublicFlywayHistory(DataSource dataSource) {
    try (var connection = dataSource.getConnection();
         var statement = connection.createStatement()) {
      statement.execute("""
          DO $$
          BEGIN
              PERFORM pg_advisory_xact_lock(hashtext('rivo.flyway.history.location'));

              IF to_regclass('public.flyway_schema_history') IS NOT NULL THEN
                  IF to_regclass('system.flyway_schema_history') IS NOT NULL THEN
                      RAISE EXCEPTION 'Flyway history exists in both public and system';
                  END IF;

                  IF to_regnamespace('system') IS NULL THEN
                      CREATE SCHEMA system;
                  END IF;
                  ALTER TABLE public.flyway_schema_history SET SCHEMA system;
              END IF;
          END;
          $$;
          """);
    } catch (SQLException exception) {
      throw new IllegalStateException(
          "Could not ensure Flyway history is in the system schema", exception);
    }
  }

  @Bean
  @Primary
  public DataSource dataSource() {
    HikariConfig hikari = new HikariConfig();
    hikari.setDriverClassName("org.postgresql.Driver");
    hikari.setJdbcUrl(appConfig.getDbUrl());
    hikari.setUsername(appConfig.getDbUsername());
    hikari.setPassword(appConfig.getDbPassword());
    hikari.setMaximumPoolSize(appConfig.getDbPoolMaxSize());
    hikari.setMinimumIdle(appConfig.getDbPoolMinIdle());
    hikari.setConnectionTimeout(appConfig.getDbPoolConnectionTimeout());
    hikari.setIdleTimeout(appConfig.getDbPoolIdleTimeout());
    hikari.setMaxLifetime(appConfig.getDbPoolMaxLifetime());
    hikari.addDataSourceProperty("stringtype", "unspecified");
    return new HikariDataSource(hikari);
  }

  @Bean
  public SqlSessionFactory sqlSessionFactory(DataSource dataSource) throws Exception {
    SqlSessionFactoryBean factory = new SqlSessionFactoryBean();
    factory.setDataSource(dataSource);
    factory.setMapperLocations(
        new PathMatchingResourcePatternResolver().getResources("classpath:mapper/*.xml"));
    org.apache.ibatis.session.Configuration mybatis = new org.apache.ibatis.session.Configuration();
    mybatis.setMapUnderscoreToCamelCase(true);
    mybatis.getTypeHandlerRegistry().register(LocalDateTime.class, new RobustLocalDateTimeTypeHandler());
    factory.setConfiguration(mybatis);
    return factory.getObject();
  }
}
