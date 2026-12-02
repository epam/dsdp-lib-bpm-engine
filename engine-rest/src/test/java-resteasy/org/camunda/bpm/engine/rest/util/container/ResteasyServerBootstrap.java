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

import jakarta.ws.rs.core.Application;
import org.jboss.shrinkwrap.api.spec.WebArchive;
import org.jboss.shrinkwrap.resolver.api.maven.PomEquippedResolveStage;
import org.jboss.shrinkwrap.resolver.api.maven.ScopeType;
import org.jboss.shrinkwrap.resolver.api.maven.coordinate.MavenDependencies;

/**
 * RESTEasy-based test server bootstrap using embedded Tomcat.
 *
 * <p>Previously used {@code resteasy-netty4} as the embedded server, which was removed in
 * RESTEasy 6.x. This implementation delegates to {@link ResteasyTomcatServerBootstrap} using a
 * default web.xml that configures the RESTEasy {@code HttpServlet30Dispatcher} with
 * {@link org.camunda.bpm.engine.rest.util.container.JaxrsApplication}.
 */
public class ResteasyServerBootstrap extends ResteasyTomcatServerBootstrap {

  public ResteasyServerBootstrap(Application application) {
    super("resteasy-default-web.xml");
  }

  @Override
  protected void addRuntimeSpecificLibraries(WebArchive wa, PomEquippedResolveStage resolver) {
    String restEasyVersion = System.getProperty("restEasyVersion");

    wa.addAsLibraries(resolver.addDependencies(
      MavenDependencies.createDependency("org.jboss.resteasy:resteasy-core:" + restEasyVersion,
        ScopeType.TEST, false)).resolve()
      .withTransitivity().asFile());
  }
}
