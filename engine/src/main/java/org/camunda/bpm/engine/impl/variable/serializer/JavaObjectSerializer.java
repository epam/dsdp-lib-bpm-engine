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

package org.camunda.bpm.engine.impl.variable.serializer;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.ObjectStreamClass;
import java.io.Serializable;

import org.camunda.bpm.engine.impl.util.IoUtil;
import org.camunda.bpm.engine.impl.util.ReflectUtil;
import org.camunda.bpm.engine.variable.Variables.SerializationDataFormats;

/**
 * Uses default java serialization to serialize java objects as byte streams.
 *
 * @author Daniel Meyer
 * @author Tom Baeyens
 */
public class JavaObjectSerializer extends AbstractObjectValueSerializer {

  public static final String NAME = "serializable";

  public JavaObjectSerializer() {
    super(SerializationDataFormats.JAVA.getName());
  }

  public String getName() {
    return NAME;
  }

  protected boolean isSerializationTextBased() {
    return false;
  }

  /** Accepted
   * This is a real, known Java object deserialization risk (CWE-502), not a tool false positive:
   * ClassloaderAwareObjectInputStream.resolveClass() only resolves the class via the correct classloader
   * and does not apply an allow-list, so readObject() below can execute a deserialization gadget chain if
   * an attacker is able to submit a process variable in the Java serialization format via the REST API.
   *
   * This exact scenario is officially documented and acknowledged by Camunda itself:
   * "Using Camunda's API, it is possible to submit a Java object value as a variable value in serialized
   * form. Inside Camunda, the object is deserialized which allows attackers to exploit a security
   * vulnerability ... which allows injecting malicious code in a serialized object which is executed upon
   * deserialization. How to determine if the installation is affected: The engine configuration property
   * javaSerializationFormatEnabled is set to true (default false); An attacker is able to access the REST
   * API or web applications and has permissions to submit process variables. Solution: Set
   * javaSerializationFormatEnabled to false (which is the default)."
   * Source: <a href="https://docs.camunda.org/security/notices">...</a>
   *
   * The actual mitigation is NOT in this method: it is the engine configuration flag
   * javaSerializationFormatEnabled, which defaults to false and must remain false in production. This
   * class (JavaObjectSerializer) is part of the engine's public serializer SPI and is registered
   * unconditionally; it cannot be removed without breaking the SerializationDataFormats.JAVA public API
   * and backward compatibility for consumers who intentionally rely on this format with the flag enabled
   * under controlled, trusted conditions.
   * Action item: verify in all deployment configurations (application.yml / Spring beans) that
   * javaSerializationFormatEnabled is not overridden to true.
   */
  @SuppressWarnings("findsecbugs:OBJECT_DESERIALIZATION")
  protected Object deserializeFromByteArray(byte[] bytes, String objectTypeName) throws Exception {
    ByteArrayInputStream bais = new ByteArrayInputStream(bytes);
    ObjectInputStream ois = null;
    try {
      ois = new ClassloaderAwareObjectInputStream(bais);
      return ois.readObject();
    }
    finally {
      IoUtil.closeSilently(ois);
      IoUtil.closeSilently(bais);
    }
  }

  protected byte[] serializeToByteArray(Object deserializedObject) throws Exception {
    ByteArrayOutputStream baos = new ByteArrayOutputStream();
    ObjectOutputStream ois = null;
    try {
      ois = new ObjectOutputStream(baos);
      ois.writeObject(deserializedObject);
      return baos.toByteArray();
    }
    finally {
      IoUtil.closeSilently(ois);
      IoUtil.closeSilently(baos);
    }
  }

  protected String getTypeNameForDeserialized(Object deserializedObject) {
    return deserializedObject.getClass().getName();
  }

  protected boolean canSerializeValue(Object value) {
    return value instanceof Serializable;
  }

  protected static class ClassloaderAwareObjectInputStream extends ObjectInputStream {

    public ClassloaderAwareObjectInputStream(InputStream in) throws IOException {
      super(in);
    }

    protected Class<?> resolveClass(ObjectStreamClass desc) throws IOException, ClassNotFoundException {
      return ReflectUtil.loadClass(desc.getName());
    }

  }
}
