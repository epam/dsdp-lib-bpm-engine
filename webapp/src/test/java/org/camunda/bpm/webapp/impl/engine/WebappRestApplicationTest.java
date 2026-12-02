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
package org.camunda.bpm.webapp.impl.engine;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Set;

import jakarta.ws.rs.core.Application;
import org.camunda.bpm.engine.rest.exception.ExceptionHandler;
import org.camunda.bpm.engine.rest.exception.RestExceptionHandler;
import org.camunda.bpm.engine.rest.mapper.JacksonConfigurator;
import org.camunda.bpm.engine.rest.mapper.JacksonJsonProviderHighPriority;
import org.junit.Test;
import org.camunda.bpm.admin.plugin.spi.AdminPlugin;
import org.camunda.bpm.admin.Admin;
import org.camunda.bpm.admin.AdminRuntimeDelegate;
import org.camunda.bpm.admin.impl.web.AdminApplication;
import org.camunda.bpm.cockpit.plugin.spi.CockpitPlugin;
import org.camunda.bpm.cockpit.Cockpit;
import org.camunda.bpm.cockpit.CockpitRuntimeDelegate;
import org.camunda.bpm.cockpit.impl.web.CockpitApplication;
import org.camunda.bpm.tasklist.plugin.spi.TasklistPlugin;
import org.camunda.bpm.tasklist.Tasklist;
import org.camunda.bpm.tasklist.TasklistRuntimeDelegate;
import org.camunda.bpm.tasklist.impl.web.TasklistApplication;
import org.camunda.bpm.welcome.plugin.spi.WelcomePlugin;
import org.camunda.bpm.welcome.Welcome;
import org.camunda.bpm.welcome.WelcomeRuntimeDelegate;
import org.camunda.bpm.welcome.impl.web.WelcomeApplication;

public class WebappRestApplicationTest {

  @Test
  public void shouldRegisterAdminProviders() {
    AdminRuntimeDelegate previous = Admin.getRuntimeDelegate();
    try {
      AdminRuntimeDelegate delegate = mock(AdminRuntimeDelegate.class, RETURNS_DEEP_STUBS);
      AdminPlugin plugin = mock(AdminPlugin.class);
      when(plugin.getResourceClasses()).thenReturn(Set.of(PluginResource.class));
      when(delegate.getAppPluginRegistry().getPlugins()).thenReturn(List.of(plugin));
      Admin.setAdminRuntimeDelegate(delegate);
      assertProviders(new AdminApplication());
    } finally {
      Admin.setAdminRuntimeDelegate(previous);
    }
  }

  @Test
  public void shouldRegisterCockpitProviders() {
    CockpitRuntimeDelegate previous = Cockpit.getRuntimeDelegate();
    try {
      CockpitRuntimeDelegate delegate = mock(CockpitRuntimeDelegate.class, RETURNS_DEEP_STUBS);
      CockpitPlugin plugin = mock(CockpitPlugin.class);
      when(plugin.getResourceClasses()).thenReturn(Set.of(PluginResource.class));
      when(delegate.getPluginRegistry().getPlugins()).thenReturn(List.of(plugin));
      Cockpit.setCockpitRuntimeDelegate(delegate);
      assertProviders(new CockpitApplication());
    } finally {
      Cockpit.setCockpitRuntimeDelegate(previous);
    }
  }

  @Test
  public void shouldRegisterTasklistProviders() {
    TasklistRuntimeDelegate previous = Tasklist.getRuntimeDelegate();
    try {
      TasklistRuntimeDelegate delegate = mock(TasklistRuntimeDelegate.class, RETURNS_DEEP_STUBS);
      TasklistPlugin plugin = mock(TasklistPlugin.class);
      when(plugin.getResourceClasses()).thenReturn(Set.of(PluginResource.class));
      when(delegate.getAppPluginRegistry().getPlugins()).thenReturn(List.of(plugin));
      Tasklist.setTasklistRuntimeDelegate(delegate);
      assertProviders(new TasklistApplication());
    } finally {
      Tasklist.setTasklistRuntimeDelegate(previous);
    }
  }

  @Test
  public void shouldRegisterWelcomeProviders() {
    WelcomeRuntimeDelegate previous = Welcome.getRuntimeDelegate();
    try {
      WelcomeRuntimeDelegate delegate = mock(WelcomeRuntimeDelegate.class, RETURNS_DEEP_STUBS);
      WelcomePlugin plugin = mock(WelcomePlugin.class);
      when(plugin.getResourceClasses()).thenReturn(Set.of(PluginResource.class));
      when(delegate.getAppPluginRegistry().getPlugins()).thenReturn(List.of(plugin));
      Welcome.setRuntimeDelegate(delegate);
      assertProviders(new WelcomeApplication());
    } finally {
      Welcome.setRuntimeDelegate(previous);
    }
  }

  public static class PluginResource {
  }

  private void assertProviders(Application application) {
    assertThat(application.getClasses()).contains(JacksonConfigurator.class,
        JacksonJsonProviderHighPriority.class, ExceptionHandler.class, RestExceptionHandler.class,
        PluginResource.class);
    // Each call must return its own mutable registration set.
    application.getClasses().clear();
    assertThat(application.getClasses()).contains(JacksonJsonProviderHighPriority.class);
  }
}
