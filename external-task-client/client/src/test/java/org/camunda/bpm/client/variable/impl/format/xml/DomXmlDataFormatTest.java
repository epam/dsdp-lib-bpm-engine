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

package org.camunda.bpm.client.variable.impl.format.xml;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.camunda.bpm.client.exception.DataFormatException;
import org.junit.Test;
import org.w3c.dom.Element;

import javax.xml.transform.TransformerFactory;

public class DomXmlDataFormatTest {

    protected DomXmlDataFormat dataFormat = new DomXmlDataFormat("xml");

    @Test
    public void shouldRejectDoctypeDeclarationWithExternalEntity() {
        // given
        String xmlWithExternalEntity =
                "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
                        + "<!DOCTYPE foo [<!ENTITY xxe SYSTEM \"file:///etc/passwd\">]>"
                        + "<root>&xxe;</root>";

        // when/then
        assertThatThrownBy(() -> dataFormat.readAsElement(xmlWithExternalEntity))
                .isInstanceOf(DataFormatException.class);
    }

    @Test
    public void shouldHaveXxeProtectionAttributesOnTransformerFactoryByDefault() {
        // given
        TransformerFactory factory = DomXmlDataFormat.defaultTransformerFactory();

        // then
        assertThat(factory.getAttribute(javax.xml.XMLConstants.ACCESS_EXTERNAL_DTD)).isEqualTo("");
        assertThat(factory.getAttribute(javax.xml.XMLConstants.ACCESS_EXTERNAL_STYLESHEET)).isEqualTo("");
    }

    @Test
    public void shouldAcceptDoctypeDeclarationWithoutExternalReference() {
        // given
        // a DOCTYPE without any reference to an external resource (e.g. an internal entity)
        // must still be accepted, to preserve backwards compatibility for previously supported input
        String xmlWithInternalDoctype =
                "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
                        + "<!DOCTYPE root [<!ENTITY label 'value'>]>"
                        + "<root>&label;</root>";

        // when
        Element element = dataFormat.readAsElement(xmlWithInternalDoctype);

        // then
        assertThat(element).isNotNull();
        assertThat(element.getTextContent()).isEqualTo("value");
    }

    @Test
    public void shouldParseValidXmlWithoutDoctype() {
        // given
        String validXml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?><root><child>value</child></root>";

        // when
        Element element = dataFormat.readAsElement(validXml);

        // then
        assertThat(element).isNotNull();
        assertThat(element.getTagName()).isEqualTo("root");
    }

    @Test
    public void shouldHaveXxeProtectionFeaturesEnabledByDefault() throws Exception {
        // given
        javax.xml.parsers.DocumentBuilderFactory factory = DomXmlDataFormat.defaultDocumentBuilderFactory();

        // then
        // external-general-entities is intentionally left at its default (true): the DocumentBuilder
        // returned by getDocumentBuilder() installs a rejecting EntityResolver instead, which blocks
        // external entity resolution with a clear error while still allowing internal DOCTYPE
        // declarations/entities to be parsed normally (see shouldAcceptDoctypeDeclarationWithoutExternalReference).
        assertThat(factory.getFeature("http://xml.org/sax/features/external-parameter-entities")).isFalse();
        assertThat(factory.getFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd")).isFalse();
        assertThat(factory.getAttribute(javax.xml.XMLConstants.ACCESS_EXTERNAL_DTD)).isEqualTo("");
    }

}