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
package org.summerb.users.api;

import org.summerb.spring.security.SecurityMessageCodes;

/**
 * This class contains constants for message codes which have translation in the respective message
 * files summerb-users-messages*.properties
 *
 * @author skarpushin
 */
public abstract class UsersMessageCodes {

  /**
   * @deprecated Use {@link org.summerb.spring.security.SecurityMessageCodes} instead
   */
  @Deprecated
  public static final String SECURITY_AUTHORIZATION_MISSING =
      SecurityMessageCodes.SECURITY_AUTHORIZATION_MISSING;

  /**
   * @deprecated Use {@link org.summerb.spring.security.SecurityMessageCodes} instead
   */
  @Deprecated
  public static final String SECURITY_AUTHORIZATION_MISSING_ON_SUBJECT =
      SecurityMessageCodes.SECURITY_AUTHORIZATION_MISSING_ON_SUBJECT;

  public static final String EXCEPTION_AUTH_TOKEN_NOT_FOUND = "exception.authToken.notFound";
  public static final String ERROR_LOGIN_INVALID_PASSWORD = "error.login.invalidPassword";
  public static final String ERROR_LOGIN_USER_NOT_FOUND = "error.login.userNotFound";
  public static final String ERROR_AUTHENTICATED_USER_EXPECTED = "error.authenticatedUserExpected";
  public static final String USER_SERVICE_UNEXPECTED_EXCEPTION = "userService.unexpectedException";
  public static final String DUPLICATE_USER = "duplicate.user";
}
