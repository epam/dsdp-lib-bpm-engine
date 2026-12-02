/*
 * Copyright Camunda Services GmbH and/or licensed to Camunda Services GmbH
 * under one or more contributor license agreements. See the NOTICE file
 * distributed with this work for additional information regarding copyright
 * ownership. Camunda licenses this file to you under the Apache License,
 * Version 2.0; you may not use this file except in compliance with the License.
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

/*
 * Modified by EPAM Systems, 2026
 */

package org.camunda.bpm.engine.rest.util.container;

import org.jboss.shrinkwrap.api.spec.WebArchive;
import org.jboss.shrinkwrap.resolver.api.maven.PomEquippedResolveStage;

public class JerseyTomcatServerBootstrap extends TomcatServerBootstrap {

  public JerseyTomcatServerBootstrap(String webXmlPath) {
    super(webXmlPath);
  }

  protected void addRuntimeSpecificLibraries(WebArchive wa, PomEquippedResolveStage resolver) {
    // All libraries that register SPI implementations (via META-INF/services) or implement
    // interfaces defined by a library bundled inside the WAR must also be bundled here.
    // Otherwise Tomcat's parent-first classloading causes two different Class objects for the
    // same type — one from the WAR classloader, one from the parent 'app' classloader — leading
    // to ClassCastException or LinkageError at runtime.
    //
    // Specifically:
    // - jersey-hk2: not transitive from jersey-container-servlet (provided/test-scoped in Jersey
    //   poms); its META-INF/services registers Hk2InjectionManagerFactory against
    //   InjectionManagerFactory which is loaded from jersey-common inside the WAR.
    // - jackson-jakarta-rs-json-provider: compile-scoped, on the parent classloader; implements
    //   JAX-RS interfaces (MessageBodyReader/Writer) whose MediaType signature type is loaded
    //   from jakarta.ws.rs-api inside the WAR → LinkageError.
    // - spring-test: registers SpringMockResolver as a Mockito plugin via META-INF/services;
    //   MockResolver.class comes from mockito-core bundled in the WAR → ClassCastException.
    wa.addAsLibraries(resolver.resolve(
        "org.glassfish.jersey.containers:jersey-container-servlet:4.0.2",
        "org.glassfish.jersey.inject:jersey-hk2:4.0.2",
        "tools.jackson.jakarta.rs:jackson-jakarta-rs-json-provider:3.1.4",
        "org.springframework:spring-test:7.0.8"
    ).withTransitivity().asFile());
  }
}
