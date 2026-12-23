package com.college.complaintmanagement.util;

public final class CsvExportUtil {

    private CsvExportUtil() {}

    /**
     * Escapes CSV fields and neutralizes spreadsheet formula injection (=, +, -, @, tab, CR).
     */
    public static String escape(Object value) {
        if (value == null) {
            return "\"\"";
        }
        String str = String.valueOf(value).replace("\r\n", " ").replace("\n", " ");
        if (!str.isEmpty()) {
            char first = str.charAt(0);
            if (first == '=' || first == '+' || first == '-' || first == '@' || first == '\t' || first == '\r') {
                str = "'" + str;
            }
        }
        return "\"" + str.replace("\"", "\"\"") + "\"";
    }
}
