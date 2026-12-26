package utils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Locale;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

class MobileLevelPanelTest {

  private static MockHttpServletRequest request(
      String scheme, String host, int port, String context) {
    MockHttpServletRequest request = new MockHttpServletRequest();
    request.setScheme(scheme);
    request.setServerName(host);
    request.setServerPort(port);
    request.setContextPath(context);
    return request;
  }

  @Test
  void serverAddress_dropsTheDefaultPort() {
    assertEquals(
        "https://shepherd.example.com",
        MobileLevelPanel.serverAddress(request("https", "shepherd.example.com", 443, "")));
  }

  @Test
  void serverAddress_keepsOtherPortsTheContextPathAndBracketsIpv6() {
    assertEquals(
        "https://shepherd.example.com:8443/shepherd",
        MobileLevelPanel.serverAddress(
            request("https", "shepherd.example.com", 8443, "/shepherd")));
    assertEquals(
        "https://[2001:db8::1]:8443",
        MobileLevelPanel.serverAddress(request("https", "2001:db8::1", 8443, "")));
  }

  @Test
  void html_onLocalhost_alsoGivesTheEmulatorAddress() {
    String local =
        MobileLevelPanel.html(
            request("https", "localhost", 8443, ""), Locale.ENGLISH, "Supply Chain Security", true);
    String remote =
        MobileLevelPanel.html(
            request("https", "shepherd.example.com", 443, ""),
            Locale.ENGLISH,
            "Supply Chain Security",
            true);

    assertTrue(local.contains("<code>https://localhost:8443</code>"));
    assertTrue(local.contains("<code>https://10.0.2.2:8443</code>"));
    assertTrue(remote.contains("<code>https://shepherd.example.com</code>"));
    assertFalse(remote.contains("10.0.2.2"));
    assertTrue(local.contains("<strong>Supply Chain Security</strong>"));
    assertTrue(local.contains("<strong>Lessons</strong>"));
  }

  @Test
  void html_encodesTheHostAndLevelName() {
    String html =
        MobileLevelPanel.html(
            request("https", "evil\"><script>", 443, ""), Locale.ENGLISH, "<b>x</b>", false);

    assertFalse(html.contains("<script>"));
    assertFalse(html.contains("<b>x</b>"));
    assertTrue(html.contains("<strong>Challenges</strong>"));
  }
}
