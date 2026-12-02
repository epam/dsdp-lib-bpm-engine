/*
 * Copyright 2026 EPAM Systems.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.camunda.bpm.cockpit.impl.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Collections;
import java.util.Set;

import org.camunda.bpm.cockpit.Cockpit;
import org.camunda.bpm.cockpit.CockpitRuntimeDelegate;
import org.camunda.bpm.cockpit.plugin.PluginRegistry;
import org.camunda.bpm.cockpit.plugin.spi.CockpitPlugin;
import org.camunda.bpm.engine.rest.exception.ExceptionHandler;
import org.camunda.bpm.engine.rest.exception.RestExceptionHandler;
import org.camunda.bpm.engine.rest.mapper.JacksonConfigurator;
import org.camunda.bpm.engine.rest.mapper.JacksonJsonProviderHighPriority;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import tools.jackson.jakarta.rs.json.JacksonJsonProvider;

public class CockpitApplicationTest {

    protected CockpitApplication application = new CockpitApplication();

    protected CockpitRuntimeDelegate previousDelegate;
    protected CockpitRuntimeDelegate runtimeDelegate;
    protected PluginRegistry pluginRegistry;

    @Before
    public void setUp() {
        previousDelegate = Cockpit.getRuntimeDelegate();

        runtimeDelegate = mock(CockpitRuntimeDelegate.class);
        pluginRegistry = mock(PluginRegistry.class);
        when(runtimeDelegate.getPluginRegistry()).thenReturn(pluginRegistry);

        Cockpit.setCockpitRuntimeDelegate(runtimeDelegate);
    }

    @After
    public void tearDown() {
        Cockpit.setCockpitRuntimeDelegate(previousDelegate);
    }

    @Test
    public void shouldRegisterDefaultClassesWhenNoPlugins() {
        // given
        when(pluginRegistry.getPlugins()).thenReturn(Collections.<CockpitPlugin>emptyList());

        // when
        Set<Class<?>> classes = application.getClasses();

        // then
        assertThat(classes).containsExactlyInAnyOrder(
                JacksonConfigurator.class,
                JacksonJsonProviderHighPriority.class,
                ExceptionHandler.class,
                RestExceptionHandler.class);
    }

    @Test
    public void shouldRegisterPluginResourceClasses() {
        // given
        CockpitPlugin plugin = mock(CockpitPlugin.class);
        Set<Class<?>> pluginResourceClasses = Collections.<Class<?>>singleton(MyPluginResource.class);
        when(plugin.getResourceClasses()).thenReturn(pluginResourceClasses);
        when(pluginRegistry.getPlugins()).thenReturn(Collections.singletonList(plugin));

        // when
        Set<Class<?>> classes = application.getClasses();

        // then
        assertThat(classes).containsExactlyInAnyOrder(
                JacksonConfigurator.class,
                JacksonJsonProviderHighPriority.class,
                ExceptionHandler.class,
                RestExceptionHandler.class,
                MyPluginResource.class);
    }

    /** Dummy plugin resource class used to verify plugin resource registration. */
    public static class MyPluginResource {
    }
}