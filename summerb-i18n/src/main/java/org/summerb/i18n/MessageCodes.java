/*******************************************************************************
 * Copyright 2015-2025 Sergey Karpushin
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not
 * use this file except in compliance with the License.  You may obtain a copy
 * of the License at
 *
 *   http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS, WITHOUT
 * WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.  See the
 * License for the specific language governing permissions and limitations under
 * the License.
 ******************************************************************************/
package org.summerb.i18n;

/**
 * This class contains constants for message codes which have translation in the respective message
 * files summerb-i18n-messages*.properties
 */
public abstract class MessageCodes {
  // Common exception translations
  public static final String ERROR_UNEXPECTED = "error.unexpected";
  public static final String UNKNOWN_HOST_EXCEPTION = "java.net.UnknownHostException";
  public static final String NULL_POINTER_EXCEPTION = "java.lang.NullPointerException";
  public static final String MALFORMED_JSON_EXCEPTION =
      "com.google.gson.stream.MalformedJsonException";
  public static final String JSON_SYNTAX_EXCEPTION = "com.google.gson.JsonSyntaxException";
  public static final String NO_CLASS_DEF_FOUND_ERROR = "java.lang.NoClassDefFoundError";
  public static final String CLASS_NOT_FOUND_EXCEPTION = "java.lang.ClassNotFoundException";
  public static final String FILE_NOT_FOUND_EXCEPTION = "java.io.FileNotFoundException";
  public static final String RUNTIME_EXCEPTION = "java.lang.RuntimeException";

  // Spring MVC common
  public static final String MESSAGE_SEVERITY_DANGER = "message.severity.danger";
  public static final String MESSAGE_SEVERITY_WARNING = "message.severity.warning";
  public static final String MESSAGE_SEVERITY_INFO = "message.severity.info";
  public static final String MESSAGE_SEVERITY_SUCCESS = "message.severity.success";
}
