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
package org.summerb.webappboilerplate.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.SimpleDateFormat;
import java.util.Locale;
import java.util.TimeZone;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.context.request.ServletWebRequest;
import org.summerb.utils.spring.MessageSourceExposableImpl;

public class AllMessagesControllerTest {
  private static final Locale LOCALE = Locale.US;
  private static final String BUNDLE_NAME = "messages";

  @TempDir Path tempDir;

  private AllMessagesController controller;
  private Path bundleFile;

  @BeforeEach
  public void setUp() throws IOException {
    bundleFile = tempDir.resolve(BUNDLE_NAME + ".properties");
    writeBundle("greeting=Hello");

    MessageSourceExposableImpl messageSource = new MessageSourceExposableImpl();
    messageSource.setBasename("file:" + tempDir.resolve(BUNDLE_NAME));
    // NOTE: a cache window below a second results in a zero-seconds reload interval, so the
    // controller's cache entry is expired on every request, messages get reloaded and the
    // controller re-detects the actual file mtime each time
    messageSource.setCacheMillis(500);

    controller = new AllMessagesController();
    controller.allMessagesProvider = messageSource;
    controller.afterPropertiesSet();

    LocaleContextHolder.setLocale(LOCALE);
  }

  @AfterEach
  public void tearDown() {
    RequestContextHolder.resetRequestAttributes();
    LocaleContextHolder.resetLocaleContext();
  }

  @Test
  public void testExpectFirstGetReturnsMessagesAndLastModifiedOfBundleFile() {
    MockHttpServletResponse response = new MockHttpServletResponse();
    ResponseEntity<String> result = doGet(0, response);

    assertEquals(HttpStatus.OK, result.getStatusCode());
    assertEquals("var msgs = {\"greeting\":\"Hello\"}", result.getBody());
    // Last-Modified is served at second precision
    assertEquals(
        bundleFile.toFile().lastModified() / 1000 * 1000, response.getDateHeader("Last-Modified"));
  }

  @Test
  public void testExpectGetWithIfModifiedSinceMatchingLastModifiedReturns304() {
    doGet(0, new MockHttpServletResponse());
    long mtime = bundleFile.toFile().lastModified() / 1000 * 1000;

    MockHttpServletResponse response = new MockHttpServletResponse();
    ResponseEntity<String> result = doGet(mtime, response);

    assertEquals(HttpStatus.NOT_MODIFIED, result.getStatusCode());
    assertEquals(mtime, response.getDateHeader("Last-Modified"));
  }

  @Test
  public void testExpectGetAfterBundleFileChangedReturnsNewContentAndLastModified()
      throws IOException {
    long mtimeBefore = bundleFile.toFile().lastModified() / 1000 * 1000;
    doGet(0, new MockHttpServletResponse());
    writeBundle("greeting=Hello2");
    assertTrue(bundleFile.toFile().setLastModified(mtimeBefore + 60000));

    MockHttpServletResponse response = new MockHttpServletResponse();
    ResponseEntity<String> result = doGet(mtimeBefore, response);

    assertEquals(HttpStatus.OK, result.getStatusCode());
    assertEquals("var msgs = {\"greeting\":\"Hello2\"}", result.getBody());
    assertEquals(mtimeBefore + 60000, response.getDateHeader("Last-Modified"));
  }

  private ResponseEntity<String> doGet(long ifModifiedSince, MockHttpServletResponse response) {
    MockHttpServletRequest request = new MockHttpServletRequest("GET", "/msgs.js");
    if (ifModifiedSince > 0) {
      request.addHeader("If-Modified-Since", formatHttpDate(ifModifiedSince));
    }
    RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));

    try {
      return controller.getMessageBundleJs(new ServletWebRequest(request, response), response);
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
  }

  private void writeBundle(String content) throws IOException {
    Files.writeString(bundleFile, content, StandardCharsets.UTF_8);
  }

  private String formatHttpDate(long millis) {
    SimpleDateFormat format = new SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss zzz", Locale.US);
    format.setTimeZone(TimeZone.getTimeZone("GMT"));
    return format.format(millis);
  }
}
