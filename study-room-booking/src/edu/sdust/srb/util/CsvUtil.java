package edu.sdust.srb.util;

import java.util.ArrayList;
import java.util.List;

/**
 * Tiny CSV reader/writer for the data files in WEB-INF/data.
 * Fields that contain a comma, quote or line break are wrapped in quotes,
 * and quotes inside them are doubled (the usual CSV rule).
 */
public final class CsvUtil {
    private CsvUtil() { }

    public static List<String> parseLine(String line) {
        List<String> out = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean quoted = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (quoted) {
                if (c == '"' && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    cur.append('"');
                    i++;
                } else if (c == '"') {
                    quoted = false;
                } else {
                    cur.append(c);
                }
            } else if (c == '"') {
                quoted = true;
            } else if (c == ',') {
                out.add(cur.toString());
                cur.setLength(0);
            } else {
                cur.append(c);
            }
        }
        out.add(cur.toString());
        return out;
    }

    public static String toLine(Object... fields) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < fields.length; i++) {
            if (i > 0) sb.append(',');
            String s = fields[i] == null ? "" : String.valueOf(fields[i]);
            // keep one record per line
            s = s.replace("\r", " ").replace("\n", " ");
            if (s.contains(",") || s.contains("\"")) {
                sb.append('"').append(s.replace("\"", "\"\"")).append('"');
            } else {
                sb.append(s);
            }
        }
        return sb.toString();
    }
}
