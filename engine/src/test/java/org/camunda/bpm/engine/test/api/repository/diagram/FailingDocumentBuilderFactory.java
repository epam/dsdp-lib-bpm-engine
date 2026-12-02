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
package org.camunda.bpm.engine.test.api.repository.diagram;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

/**
 * Test-only {@link DocumentBuilderFactory} whose {@code setFeature(..)} always
 * throws {@link ParserConfigurationException}. Used to trigger the
 * {@code catch} block in
 * {@code ProcessDiagramLayoutFactory#getConfiguredDocumentBuilderFactory()}.
 *
 * Activated via the system property
 * {@code javax.xml.parsers.DocumentBuilderFactory}.
 */
public class FailingDocumentBuilderFactory extends DocumentBuilderFactory {

    @Override
    public void setFeature(String name, boolean value) throws ParserConfigurationException {
        throw new ParserConfigurationException("Feature not supported (test): " + name);
    }

    @Override
    public boolean getFeature(String name) throws ParserConfigurationException {
        throw new ParserConfigurationException("Feature not supported (test): " + name);
    }

    @Override
    public DocumentBuilder newDocumentBuilder() throws ParserConfigurationException {
        throw new ParserConfigurationException("not used in test");
    }

    @Override
    public void setAttribute(String name, Object value) {
        // no-op
    }

    @Override
    public Object getAttribute(String name) {
        return null;
    }
}