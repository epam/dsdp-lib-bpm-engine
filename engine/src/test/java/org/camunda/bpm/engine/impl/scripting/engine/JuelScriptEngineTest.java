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
package org.camunda.bpm.engine.impl.scripting.engine;

import static org.assertj.core.api.Assertions.assertThat;

import javax.script.ScriptException;
import org.junit.Test;

public class JuelScriptEngineTest {

  @Test
  public void importsFunctionsIntoTheCurrentScriptContext() throws ScriptException {
    JuelScriptEngine engine = new JuelScriptEngine();
    engine.eval("${lang:import(context, 'numbers', 'java.lang.Integer')}");

    assertThat(engine.eval("${numbers:toHexString(255)}")).isEqualTo("ff");
    assertThat(new JuelScriptEngine().get("numbers:toHexString")).isNull();
  }
}
