package com.college.srms.util;

import java.io.PrintWriter;

/**
 * Small helper for common HTML output in Servlets.
 */
public final class ServletHtmlHelper {

    private ServletHtmlHelper() {
    }

    public static void printPageStart(PrintWriter out, String title) {
        out.println("<!DOCTYPE html>");
        out.println("<html lang=\"en\">");
        out.println("<head>");
        out.println("<meta charset=\"UTF-8\">");
        out.println("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">");
        out.println("<title>" + escape(title) + "</title>");
        out.println("<link rel=\"stylesheet\" href=\"css/style.css\">");
        out.println("</head>");
        out.println("<body>");
        out.println("<div class=\"container\">");
    }

    public static void printPageEnd(PrintWriter out) {
        out.println("</div>");
        out.println("</body>");
        out.println("</html>");
    }

    public static void printMessage(PrintWriter out, String message, boolean success) {
        if (message != null && !message.trim().isEmpty()) {
            String cssClass = success ? "alert-success" : "alert-error";
            out.println("<div class=\"alert " + cssClass + "\">" + escape(message) + "</div>");
        }
    }

    public static String escape(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}
