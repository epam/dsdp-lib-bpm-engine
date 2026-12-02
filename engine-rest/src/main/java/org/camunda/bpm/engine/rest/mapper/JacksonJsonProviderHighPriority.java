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
package org.camunda.bpm.engine.rest.mapper;

import jakarta.annotation.Priority;
import jakarta.ws.rs.ext.Provider;
import tools.jackson.jakarta.rs.json.JacksonJsonProvider;

/**
 * A high-priority JAX-RS {@link JacksonJsonProvider} wrapper that ensures the Jackson 3
 * ({@code tools.jackson}) provider is selected over any Jackson 2
 * ({@code com.fasterxml.jackson}) provider that may be auto-discovered from the classpath
 * via {@code META-INF/services}.
 *
 * <p>JAX-RS selects the {@link jakarta.ws.rs.ext.MessageBodyReader} /
 * {@link jakarta.ws.rs.ext.MessageBodyWriter} with the highest priority (lowest value) when
 * multiple candidates match. Registering this class in an {@link jakarta.ws.rs.core.Application}
 * guarantees that Jackson 3 wins the {@code application/json} content negotiation regardless
 * of classpath ordering.
 */
@Provider
@Priority(1)
public class JacksonJsonProviderHighPriority extends JacksonJsonProvider {
}
