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
package org.camunda.bpm.engine.impl.util;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import org.camunda.bpm.engine.ProcessEngine;
import org.junit.Test;

public class ClassLoaderUtilTest {

  @Test
  public void switchesAndRestoresContextClassloader() {
    ClassLoader original = Thread.currentThread().getContextClassLoader();
    ClassLoader application = new ClassLoader(original) {};
    try {
      ClassLoaderUtil.setContextClassloader(application);
      assertThat(ClassLoaderUtil.getContextClassloader()).isSameAs(application);
      assertThat(ClassLoaderUtil.switchToProcessEngineClassloader()).isSameAs(application);
      assertThat(Thread.currentThread().getContextClassLoader()).isSameAs(ProcessEngine.class.getClassLoader());
      assertThat(ClassLoaderUtil.getClassloader(String.class)).isNull();
    } finally {
      Thread.currentThread().setContextClassLoader(original);
    }
  }

  @Test
  public void bothServletAccessorsUseTheApplicationClassloader() {
    ServletContext context = mock(ServletContext.class);
    ClassLoader application = new ClassLoader() {};
    when(context.getClassLoader()).thenReturn(application);
    ServletContextEvent event = new ServletContextEvent(context);

    assertThat(ClassLoaderUtil.getServletContextClassloader(event)).isSameAs(application);
    assertThat(JakartaClassLoaderUtil.getServletContextClassloader(event)).isSameAs(application);
  }
}
