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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

import org.camunda.bpm.engine.ProcessEngineException;
import org.camunda.bpm.engine.impl.bpmn.diagram.ProcessDiagramLayoutFactory;
import org.camunda.bpm.engine.impl.cfg.ProcessEngineConfigurationImpl;
import org.camunda.bpm.engine.repository.DiagramNode;
import org.camunda.bpm.engine.test.ProcessEngineRule;
import org.camunda.bpm.engine.test.util.ProvidedProcessEngineRule;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

/**
 * Covers the error-handling branches of {@link ProcessDiagramLayoutFactory}
 * which are not exercised by {@code ProcessDiagramRetrievalTest} /
 * {@code ProcessDiagramParseTest}:
 * <ul>
 *   <li>the {@code catch} block in {@code getConfiguredDocumentBuilderFactory()}</li>
 *   <li>the {@code catch (XPathExpressionException)} block in
 *       {@code fixFlowNodePositionsIfModelFromAdonis(..)}</li>
 *   <li>the {@code catch (IOException)} block in
 *       {@code getDiagramBoundsFromImage(InputStream, int, int)}</li>
 * </ul>
 */
public class ProcessDiagramLayoutFactoryTest {

    private static final String ADONIS_BPMN_PATH =
            "src/test/resources/org/camunda/bpm/engine/test/api/repository/diagram/testProcessFromAdonis.bpmn";

    @Rule
    public ProcessEngineRule engineRule = new ProvidedProcessEngineRule();

    protected ProcessEngineConfigurationImpl processEngineConfiguration;

    protected TestProcessDiagramLayoutFactory factory = new TestProcessDiagramLayoutFactory();

    @Before
    public void setUp() {
        processEngineConfiguration = engineRule.getProcessEngineConfiguration();
    }

    private Document parseAdonisModel() {
        try (InputStream bpmnXmlStream = new FileInputStream(ADONIS_BPMN_PATH)) {
            return processEngineConfiguration.getCommandExecutorTxRequired().execute(
                    commandContext -> factory.callParseXml(bpmnXmlStream));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @After
    public void tearDown() {
        System.clearProperty("javax.xml.parsers.DocumentBuilderFactory");
    }

    // getConfiguredDocumentBuilderFactory() -> catch (Exception e) --------------

    @Test
    public void shouldWrapExceptionWhenConfiguringDocumentBuilderFactoryFails() {
        // given: a JAXP DocumentBuilderFactory implementation whose setFeature(..) throws
        System.setProperty("javax.xml.parsers.DocumentBuilderFactory",
                FailingDocumentBuilderFactory.class.getName());

        // when / then: must run inside the engine context, the method reads
        // Context.getProcessEngineConfiguration().isEnableXxeProcessing()
        assertThatThrownBy(() ->
                processEngineConfiguration.getCommandExecutorTxRequired().execute(
                        commandContext -> factory.callGetConfiguredDocumentBuilderFactory()))
                .isInstanceOf(ProcessEngineException.class)
                .hasMessageContaining("Error while configuring BPMN parser.");
    }

    // fixFlowNodePositionsIfModelFromAdonis() -> happy path ---------------------

    @Test
    public void shouldFixFlowNodePositionsForAdonisModel() {
        // given: a real Adonis-exported model (exporter=ADONIS, exporterVersion=5.0)
        Document bpmnModel = parseAdonisModel();

        Map<String, DiagramNode> bounds = new HashMap<>();
        // "_16615" is a task => its position must be shifted by -width/2, -height/2
        bounds.put("_16615", new DiagramNode("_16615", 661.0, 151.0, 127.0, 68.0));

        // when
        Map<String, DiagramNode> result = factory.callFixFlowNodePositions(bpmnModel, bounds);

        // then
        DiagramNode fixed = result.get("_16615");
        assertThat(fixed.getX()).isEqualTo(661.0 - 127.0 / 2);
        assertThat(fixed.getY()).isEqualTo(151.0 - 68.0 / 2);
    }

    // fixFlowNodePositionsIfModelFromAdonis() -> catch (XPathExpressionException)

    @Test
    public void shouldWrapExceptionWhenXPathEvaluationFails() {
        // given: an Adonis-flagged document whose DOM traversal fails while the (fixed,
        // parameterized) XPath expression is being evaluated. The XPath engine wraps the
        // failure into an XPathExpressionException, which the method under test re-wraps.
        Document brokenModel = mock(Document.class, invocation -> {
            String name = invocation.getMethod().getName();
            if ("getDocumentElement".equals(name)) {
                Element documentElement = mock(Element.class);
                when(documentElement.getAttribute("exporter")).thenReturn("ADONIS");
                when(documentElement.getAttribute("exporterVersion")).thenReturn("5.0");
                return documentElement;
            }
            // any DOM-navigation call issued by the XPath engine blows up
            throw new RuntimeException("broken DOM");
        });

        Map<String, DiagramNode> bounds = new HashMap<>();
        bounds.put("someElement", new DiagramNode("someElement", 10.0, 10.0, 20.0, 20.0));

        // when / then
        assertThatThrownBy(() -> factory.callFixFlowNodePositions(brokenModel, bounds))
                .isInstanceOf(ProcessEngineException.class)
                .hasMessageContaining("Error while evaluating the following XPath expression");
    }

    // getDiagramBoundsFromImage(InputStream, int, int) -> catch (IOException) ----

    @Test
    public void shouldWrapIoExceptionWhenReadingDiagramImageFails() {
        // given: a stream that starts with a valid PNG signature (so ImageIO selects the
        // PNG reader and actually starts decoding), then fails with an IOException. The
        // PNG reader propagates that IOException, which the method under test wraps.
        final byte[] pngSignature = new byte[] {
                (byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n'
        };

        InputStream failingStream = new InputStream() {
            private int index = 0;

            @Override
            public int read() throws IOException {
                if (index < pngSignature.length) {
                    return pngSignature[index++] & 0xff;
                }
                throw new IOException("boom");
            }

            @Override
            public int read(byte[] b, int off, int len) throws IOException {
                if (index < pngSignature.length) {
                    int n = 0;
                    while (n < len && index < pngSignature.length) {
                        b[off + n++] = pngSignature[index++];
                    }
                    return n;
                }
                throw new IOException("boom");
            }
        };

        // when / then
        assertThatThrownBy(() -> factory.callGetDiagramBoundsFromImage(failingStream, 0, 0))
                .isInstanceOf(ProcessEngineException.class)
                .hasMessageContaining("Error while reading process diagram image.");
    }

    /**
     * Test-only subclass that exposes the {@code protected} methods under test
     * without reflection.
     */
    static class TestProcessDiagramLayoutFactory extends ProcessDiagramLayoutFactory {

        public javax.xml.parsers.DocumentBuilderFactory callGetConfiguredDocumentBuilderFactory() {
            return getConfiguredDocumentBuilderFactory();
        }

        public Document callParseXml(InputStream bpmnXmlStream) {
            return parseXml(bpmnXmlStream);
        }

        public Map<String, DiagramNode> callFixFlowNodePositions(Document bpmnModel,
                                                                 Map<String, DiagramNode> bounds) {
            return fixFlowNodePositionsIfModelFromAdonis(bpmnModel, bounds);
        }

        public DiagramNode callGetDiagramBoundsFromImage(InputStream imageStream,
                                                         int offsetTop,
                                                         int offsetBottom) {
            return getDiagramBoundsFromImage(imageStream, offsetTop, offsetBottom);
        }
    }
}