package utils;

import jakarta.servlet.http.HttpServletRequest;
import java.text.MessageFormat;
import java.util.Locale;
import java.util.ResourceBundle;
import org.owasp.encoder.Encode;

/**
 * Builds the "Playing this level in the mobile app" panel shown on every mobile level's page: how
 * to get the app, the server address to sign in with, where the level is in the app, and how to
 * submit the key.
 */
public final class MobileLevelPanel {

  private MobileLevelPanel() {}

  /**
   * The address players enter in the app's Server URL field: this request's scheme, host, port and
   * context path, without the default port.
   */
  static String serverAddress(HttpServletRequest request) {
    return serverAddress(request, request.getServerName());
  }

  private static String serverAddress(HttpServletRequest request, String host) {
    String scheme = request.getScheme();
    int port = request.getServerPort();
    boolean defaultPort =
        ("https".equalsIgnoreCase(scheme) && port == 443)
            || ("http".equalsIgnoreCase(scheme) && port == 80);
    if (host.contains(":") && !host.startsWith("[")) {
      host = "[" + host + "]";
    }
    return scheme + "://" + host + (defaultPort ? "" : ":" + port) + request.getContextPath();
  }

  /** The Android emulator reaches its host's loopback address as 10.0.2.2. */
  static boolean isLoopback(String host) {
    return "localhost".equalsIgnoreCase(host)
        || host.startsWith("127.")
        || "::1".equals(host)
        || "[::1]".equals(host);
  }

  /**
   * @param request the request for the level's page
   * @param locale the player's language
   * @param appLevelName the level's name in the app's menu, e.g. "Supply Chain Security"
   * @param lesson true for a lesson, false for a challenge
   * @return the panel's HTML
   */
  public static String html(
      HttpServletRequest request, Locale locale, String appLevelName, boolean lesson) {
    ResourceBundle bundle =
        ResourceBundle.getBundle("i18n.moduleGenerics.mobileGenericStrings", locale);
    String address = Encode.forHtml(serverAddress(request));
    String menu =
        bundle.getString(lesson ? "mobileBlurb.menu.lessons" : "mobileBlurb.menu.challenges");

    StringBuilder html = new StringBuilder();
    html.append("<div class=\"mobileLevelPanel\"><h3>")
        .append(bundle.getString("mobileBlurb.heading"))
        .append("</h3><ol><li>")
        .append(bundle.getString("mobileBlurb.install"))
        .append("</li><li>")
        .append(format(bundle, "mobileBlurb.signIn", "<code>" + address + "</code>"));
    if (isLoopback(request.getServerName())) {
      html.append(" ")
          .append(
              format(
                  bundle,
                  "mobileBlurb.signIn.emulator",
                  "<code>" + Encode.forHtml(serverAddress(request, "10.0.2.2")) + "</code>"));
    }
    html.append("</li><li>")
        .append(
            format(
                bundle,
                "mobileBlurb.open",
                "<strong>" + Encode.forHtml(appLevelName) + "</strong>",
                "<strong>" + Encode.forHtml(menu) + "</strong>"))
        .append("</li><li>")
        .append(bundle.getString("mobileBlurb.submit"))
        .append("</li></ol></div>");
    return html.toString();
  }

  private static String format(ResourceBundle bundle, String key, Object... args) {
    return new MessageFormat(bundle.getString(key), bundle.getLocale()).format(args);
  }
}
