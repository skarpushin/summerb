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
package org.summerb.validation;

/**
 * List of message codes used by validation errors. Translations are provided in
 * summerb-validation-messages.properties
 *
 * @author sergey.karpushin
 */
public abstract class ValidationMessageCodes {

  // Common validation errors
  public static final String AGGREGATED_OBJECT_ERROR = "validation.aggregatedObjectError";
  public static final String AGGREGATED_OBJECTS_ERROR = "validation.aggregatedObjectsError";
  public static final String DUPLICATE_RECORD = "validation.duplicateRecord";
  public static final String VALIDATION_ERROR = "validation.error";

  // Text validations
  public static final String MUST_BE_EMAIL_FORMAT = "validation.mustBe.emailFormat";
  public static final String MUST_CONTAIN = "validation.must.contain";
  public static final String MUST_END_WITH = "validation.must.endWith";
  public static final String MUST_HAVE_TEXT = "validation.must.haveText";
  public static final String MUST_MATCH_PATTERN = "validation.must.matchPattern";
  public static final String MUST_NOT_CONTAIN = "validation.mustNot.contain";
  public static final String MUST_NOT_END_WITH = "validation.mustNot.endWith";
  public static final String MUST_NOT_HAVE_DUPLICATE_NAME = "validation.mustNot.haveDuplicateName";
  public static final String MUST_NOT_START_WITH = "validation.mustNot.startWith";
  public static final String MUST_START_WITH = "validation.must.startWith";

  // Length validations
  public static final String LENGTH_MUST_BE_BETWEEN = "validation.length.mustBe.between";
  public static final String LENGTH_MUST_BE_GREATER = "validation.length.mustBe.greater";
  public static final String LENGTH_MUST_BE_GREATER_OR_EQUAL =
      "validation.length.mustBe.greaterOrEqual";
  public static final String LENGTH_MUST_BE_LESS = "validation.length.mustBe.less";
  public static final String LENGTH_MUST_BE_LESS_OR_EQUAL = "validation.length.mustBe.lessOrEqual";
  public static final String LENGTH_MUST_NOT_BE_BETWEEN = "validation.length.mustNotBe.between";

  // Comparable validations
  public static final String MUST_BE_BETWEEN = "validation.mustBe.between";
  public static final String MUST_BE_GREATER = "validation.mustBe.greater";
  public static final String MUST_BE_GREATER_OR_EQUAL = "validation.mustBe.greaterOrEqual";
  public static final String MUST_BE_LESS = "validation.mustBe.less";
  public static final String MUST_BE_LESS_OR_EQ = "validation.mustBe.lessOrEq";
  public static final String MUST_NOT_BE_BETWEEN = "validation.mustNotBe.between";

  // Equality validations
  public static final String MUST_BE_EQUAL_TO = "validation.mustBe.equalTo";
  public static final String MUST_BE_EQUALS_TO_EACH_OTHER = "validation.mustBe.equalsToEachOther";
  public static final String MUST_BE_IN = "validation.mustBe.in";
  public static final String MUST_NOT_BE_EQUAL = "validation.mustNotBe.equal";
  public static final String MUST_NOT_BE_IN = "validation.mustNotBe.in";

  // Presence validations
  public static final String MUST_BE_EMPTY = "validation.mustBe.empty";
  public static final String MUST_BE_NULL = "validation.mustBe.null";
  public static final String MUST_NOT_BE_EMPTY = "validation.mustNotBe.empty";
  public static final String MUST_NOT_BE_NULL = "validation.mustNotBe.null";

  // Boolean validations
  public static final String MUST_BE_FALSE = "validation.mustBe.false";
  public static final String MUST_BE_TRUE = "validation.mustBe.true";

  // Temporal validations
  public static final String MUST_BE_IN_FUTURE = "validation.mustBe.inFuture";
  public static final String MUST_BE_IN_FUTURE_OR_PRESENT = "validation.mustBe.inFutureOrPresent";
  public static final String MUST_BE_IN_PAST = "validation.mustBe.inPast";
  public static final String MUST_BE_IN_PAST_OR_PRESENT = "validation.mustBe.inPastOrPresent";
}
