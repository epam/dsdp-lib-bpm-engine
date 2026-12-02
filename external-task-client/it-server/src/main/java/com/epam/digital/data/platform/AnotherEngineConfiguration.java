/*
 * Copyright 2026 EPAM Systems.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.epam.digital.data.platform;

import org.camunda.bpm.engine.ProcessEngine;
import org.camunda.bpm.engine.spring.ProcessEngineFactoryBean;
import org.camunda.bpm.engine.spring.SpringProcessEngineConfiguration;
import org.camunda.bpm.spring.boot.starter.spin.SpringBootSpinProcessEnginePlugin;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;

/**
 * Spring configuration that registers the second Camunda process engine ({@code another-engine})
 * alongside the auto-configured {@code default} engine.
 *
 * <p>The Camunda Spring Boot starter auto-configures exactly one {@code ProcessEngineFactoryBean}.
 * Every additional engine must be wired manually via a {@code @Configuration} class that produces
 * its own {@link SpringProcessEngineConfiguration} and {@link ProcessEngineFactoryBean} beans with
 * unique names.
 *
 * <p>Both engines share the same H2 in-memory database ({@code jdbc:h2:mem:camunda1}) to match
 * the topology originally defined in {@code bpm-platform.xml}. The only functional difference
 * between the two engines is that {@code another-engine} has Java serialization enabled
 * ({@code javaSerializationFormatEnabled=true}).
 *
 * <p>The starter's {@code AbstractCamundaConfiguration} beans (datasource, metrics, job executor,
 * etc.) implement {@link org.camunda.bpm.engine.impl.cfg.ProcessEnginePlugin} and are stateful —
 * they must not be re-applied to a second engine. All settings for {@code another-engine} are
 * therefore applied directly on the {@link SpringProcessEngineConfiguration} instance.
 *
 * <p>The {@link SpringProcessEngineConfiguration} for {@code another-engine} is intentionally
 * <em>not</em> exposed as a Spring bean, because {@code SpringProcessEngineConfiguration} extends
 * {@code ProcessEngineConfigurationImpl} and the starter's
 * {@code CamundaBpmConfiguration#processEngineConfigurationImpl} is guarded by
 * {@code @ConditionalOnMissingBean(ProcessEngineConfigurationImpl.class)}. Exposing it as a bean
 * would suppress the auto-configuration of the {@code default} engine entirely.
 *
 * <p>{@link org.camunda.bpm.spring.boot.starter.telemetry.CamundaIntegrationDeterminator} and
 * other starter beans that autowire a single {@link ProcessEngine} by type would fail with an
 * ambiguity error when two engines are present. A {@link Primary} {@link ProcessEngine} bean
 * backed by the auto-configured {@code processEngineFactoryBean} resolves the ambiguity in favour
 * of the {@code default} engine.
 */
@Configuration
public class AnotherEngineConfiguration {

  /**
   * Name of the second process engine, matching the original {@code bpm-platform.xml} descriptor.
   */
  static final String ENGINE_NAME = "another-engine";

  /**
   * {@link ProcessEngineFactoryBean} that builds and owns the {@code another-engine}
   * {@link ProcessEngine} instance.
   *
   * <p>The {@link SpringProcessEngineConfiguration} is constructed inline rather than exposed as a
   * separate {@code @Bean}, to avoid triggering the starter's
   * {@code @ConditionalOnMissingBean(ProcessEngineConfigurationImpl.class)} guard that would
   * prevent the {@code default} engine from being auto-configured.
   *
   * <p>{@link SpringProcessEngineConfiguration} implements
   * {@link org.springframework.context.ApplicationContextAware} and requires the
   * {@link ApplicationContext} to be set manually when the configuration object is not itself a
   * Spring-managed bean, otherwise {@code initScripting()} throws a {@link NullPointerException}
   * while constructing {@link org.camunda.bpm.engine.spring.SpringBeansResolverFactory}.
   *
   * <p>SPIN is applied via {@link SpringBootSpinProcessEnginePlugin}, which registers SPIN
   * serializers, function mappers, value types, and script resolvers into
   * {@code another-engine}.
   *
   * @param dataSource         the primary application {@link DataSource} (H2 in-memory)
   * @param transactionManager the primary {@link PlatformTransactionManager}
   * @param applicationContext the current {@link ApplicationContext}
   * @return factory bean for the second process engine
   */
  @Bean("anotherEngine")
  public ProcessEngineFactoryBean anotherEngine(
      DataSource dataSource,
      PlatformTransactionManager transactionManager,
      ApplicationContext applicationContext) {
    SpringProcessEngineConfiguration cfg = new SpringProcessEngineConfiguration();
    cfg.setApplicationContext(applicationContext);
    cfg.setProcessEngineName(ENGINE_NAME);
    cfg.setDataSource(dataSource);
    cfg.setTransactionManager(transactionManager);
    cfg.setTransactionsExternallyManaged(true);
    cfg.setDatabaseSchemaUpdate("true");
    cfg.setHistory("activity");
    cfg.setAuthorizationEnabled(true);
    cfg.setJobExecutorActivate(false);
    cfg.setMetricsEnabled(false);
    cfg.setEnforceHistoryTimeToLive(false);
    cfg.setJavaSerializationFormatEnabled(true);

    cfg.getProcessEnginePlugins().add(new SpringBootSpinProcessEnginePlugin());

    ProcessEngineFactoryBean factory = new ProcessEngineFactoryBean();
    factory.setProcessEngineConfiguration(cfg);
    return factory;
  }

  /**
   * Re-exposes the auto-configured {@code default} {@link ProcessEngine} as the {@link Primary}
   * bean so that starter components that autowire a single {@link ProcessEngine} by type (e.g.
   * {@code CamundaIntegrationDeterminator}) resolve to the {@code default} engine and not to
   * {@code another-engine}.
   *
   * @param defaultEngine the {@link ProcessEngine} produced by the auto-configured
   *                      {@code processEngineFactoryBean}
   * @return the same {@code default} {@link ProcessEngine} instance, marked primary
   */
  @Bean
  @Primary
  public ProcessEngine primaryProcessEngine(
      @Qualifier("processEngineFactoryBean") ProcessEngine defaultEngine) {
    return defaultEngine;
  }
}
