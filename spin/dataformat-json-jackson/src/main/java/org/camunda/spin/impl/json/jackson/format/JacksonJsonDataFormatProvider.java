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

package org.camunda.spin.impl.json.jackson.format;

import org.camunda.spin.spi.DataFormat;
import org.camunda.spin.spi.DataFormatProvider;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.cfg.DateTimeFeature;
import tools.jackson.databind.ext.javatime.deser.LocalDateTimeDeserializer;
import tools.jackson.databind.ext.javatime.ser.LocalDateTimeSerializer;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.module.SimpleModule;

import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import static org.camunda.spin.DataFormats.JSON_DATAFORMAT_NAME;

/**
 * Provides the {@link JacksonJsonDataFormat} with default configuration.
 *
 * @author Daniel Meyer
 */
public class JacksonJsonDataFormatProvider implements DataFormatProvider {

  public static final String DEFAULT_DATE_FORMAT = "yyyy-MM-dd'T'HH:mm:ss.SSSXX";
  public static final String LOCAL_DATE_TIME_FORMAT = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'";

  public String getDataFormatName() {
    return JSON_DATAFORMAT_NAME;
  }

  public DataFormat<?> createInstance() {
    var localDateTimeFormatter = DateTimeFormatter.ofPattern(LOCAL_DATE_TIME_FORMAT);
    var localDateTimeModule = new SimpleModule()
        .addSerializer(LocalDateTime.class, new LocalDateTimeSerializer(localDateTimeFormatter))
        .addDeserializer(LocalDateTime.class, new LocalDateTimeDeserializer(localDateTimeFormatter));

    var jsonMapper = JsonMapper.builder()
        .defaultDateFormat(new SimpleDateFormat(DEFAULT_DATE_FORMAT, Locale.US))
        .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
        .disable(DateTimeFeature.WRITE_DATES_AS_TIMESTAMPS)
        .addModule(localDateTimeModule)
        .build();

    return new JacksonJsonDataFormat(JSON_DATAFORMAT_NAME, jsonMapper);
  }
}
