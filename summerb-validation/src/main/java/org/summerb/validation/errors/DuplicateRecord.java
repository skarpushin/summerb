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
import org.summerb.validation.ValidationError;
import org.summerb.validation.ValidationMessageCodes;

/**
 * This {@link ValidationError} will indicate that record duplication is detected. It could either
 * be detected by DAO layer or implemented in you business logic
 */
public class DuplicateRecord extends ValidationError {
  @Serial private static final long serialVersionUID = 9024133364770713306L;

  public static final String MESSAGE_CODE = ValidationMessageCodes.DUPLICATE_RECORD;

  /**
   * @deprecated used only for serialization
   */
  public DuplicateRecord() {}

  public DuplicateRecord(String propertyName) {
    super(propertyName, MESSAGE_CODE);
  }
}
