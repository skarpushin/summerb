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

import com.google.common.collect.BoundType;
import com.google.common.collect.Range;
import java.io.Serial;
import org.summerb.validation.ValidationError;
import org.summerb.validation.ValidationMessageCodes;

public class MustBeBetween extends ValidationError {
  @Serial private static final long serialVersionUID = 1159149569870010322L;

  public static final String MESSAGE_CODE = ValidationMessageCodes.MUST_BE_BETWEEN;

  /**
   * @deprecated used only for serialization
   */
  public MustBeBetween() {}

  public <V> MustBeBetween(String propertyName, V lowerBorder, V upperBorder) {
    super(propertyName, MESSAGE_CODE, "[", lowerBorder, upperBorder, "]");
  }

  public MustBeBetween(String propertyName, Range<?> range) {
    super(
        propertyName,
        MESSAGE_CODE,
        range.lowerBoundType() == BoundType.CLOSED ? "[" : "(",
        range.lowerEndpoint(),
        range.upperEndpoint(),
        range.upperBoundType() == BoundType.CLOSED ? "]" : ")");
  }
}
