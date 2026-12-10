package org.summerb.validation.errors;

import java.io.Serial;
import org.summerb.validation.ValidationError;
import org.summerb.validation.ValidationMessageCodes;

public class MustNotEndWith extends ValidationError {
  @Serial private static final long serialVersionUID = -5415374244230844232L;

  public static final String MESSAGE_CODE = ValidationMessageCodes.MUST_NOT_END_WITH;

  /**
   * @deprecated used only for serialization
   */
  public MustNotEndWith() {}

  public MustNotEndWith(String propertyName, String subString) {
    super(propertyName, MESSAGE_CODE, subString);
  }
}
