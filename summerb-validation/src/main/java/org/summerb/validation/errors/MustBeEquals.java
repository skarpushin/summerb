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
package org.summerb.validation.errors;

import java.io.Serial;
import org.summerb.i18n.HasMessageArgsConverters;
import org.summerb.i18n.MessageArgConverter;
import org.summerb.i18n.MessageCodeMessageArgConverter;
import org.summerb.validation.ValidationError;
import org.summerb.validation.ValidationMessageCodes;

public class MustBeEquals extends ValidationError implements HasMessageArgsConverters {
  @Serial private static final long serialVersionUID = 1269537536170054395L;

  public static final String MESSAGE_CODE = ValidationMessageCodes.MUST_BE_EQUALS_TO_EACH_OTHER;

  /**
   * @deprecated used only for serialization
   */
  @Deprecated
  public MustBeEquals() {}

  public MustBeEquals(String propertyName, String aMessageCode, String bMessageCode) {
    super(propertyName, MESSAGE_CODE, aMessageCode, bMessageCode);
  }

  @Override
  public MessageArgConverter[] getMessageArgsConverters() {
    return new MessageArgConverter[] {
      MessageCodeMessageArgConverter.INSTANCE, MessageCodeMessageArgConverter.INSTANCE
    };
  }
}
