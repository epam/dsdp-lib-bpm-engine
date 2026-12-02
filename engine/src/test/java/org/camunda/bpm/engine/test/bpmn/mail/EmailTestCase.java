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

package org.camunda.bpm.engine.test.bpmn.mail;

import com.icegreen.greenmail.util.GreenMail;
import com.icegreen.greenmail.util.ServerSetup;
import java.util.Arrays;
import java.util.List;
import javax.mail.internet.MimeMessage;
import org.camunda.bpm.engine.test.util.PluggableProcessEngineTest;
import org.junit.After;
import org.junit.Before;

import static org.junit.Assert.assertEquals;

/** Provides an isolated SMTP server for engine mail tests. */
public abstract class EmailTestCase extends PluggableProcessEngineTest {

  private GreenMail mailServer;
  private String originalHost;
  private int originalPort;

  @Before
  public void setUp() {
    originalHost = processEngineConfiguration.getMailServerHost();
    originalPort = processEngineConfiguration.getMailServerPort();
    mailServer = new GreenMail(new ServerSetup(0, "127.0.0.1", ServerSetup.PROTOCOL_SMTP));
    mailServer.start();
    processEngineConfiguration.setMailServerHost("127.0.0.1");
    processEngineConfiguration.setMailServerPort(mailServer.getSmtp().getPort());
  }

  @After
  public void tearDown() {
    processEngineConfiguration.setMailServerHost(originalHost);
    processEngineConfiguration.setMailServerPort(originalPort);
    if (mailServer != null) {
      mailServer.stop();
    }
  }

  protected List<MimeMessage> receivedMessages() {
    return Arrays.asList(mailServer.getReceivedMessages());
  }

  protected void assertDeliveredTo(String... recipients) throws Exception {
    assertEquals(recipients.length, receivedMessages().size());
    for (String address : recipients) {
      var user = mailServer.getUserManager().getUserByEmail(address);
      var inbox = mailServer.getManagers().getImapHostManager().getInbox(user);
      assertEquals(address, 1, inbox.getMessages().size());
    }
  }
}
