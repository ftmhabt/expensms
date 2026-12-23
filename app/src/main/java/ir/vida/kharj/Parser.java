package ir.vida.kharj;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Finds the spent amount (rial) in an Iranian bank SMS; returns -1 if it is not a withdrawal. */
public class Parser {
    private static final Pattern NUM = Pattern.compile("([+-])?\\s*(\\d{1,3}(?:,\\d{3})+|\\d{4,})\\s*([+-])?");

    static String normalize(String s) {
        StringBuilder b = new StringBuilder();
        for (char c : s.toCharArray()) {
            if (c >= '۰' && c <= '۹') c = (char) ('0' + c - '۰');
            else if (c >= '٠' && c <= '٩') c = (char) ('0' + c - '٠');
            else if (c == '٬' || c == '،') c = ',';
            else if (c == '−' || c == '–') c = '-';
            else if (c == 'ي') c = 'ی';
            if (c != '\u200e' && c != '\u200f') b.append(c);
        }
        return b.toString();
    }

    public static long parse(String sms) {
        String t = normalize(sms);
        if (!t.contains("مانده") && !t.contains("موجودی")) return -1;
        boolean outWord = t.matches("(?s).*(برداشت|خرید|انتقال|کارمزد).*");
        for (String line : t.split("\n")) {
            if (line.contains("مانده") || line.contains("موجودی")) continue;
            boolean lineOut = line.matches(".*(برداشت|خرید|انتقال|مبلغ|کارمزد).*");
            Matcher m = NUM.matcher(line);
            while (m.find()) {
                String sign = m.group(1) != null ? m.group(1) : m.group(3);
                // dates and account numbers have no thousands separator
                if (!m.group(2).contains(",") && !lineOut) continue;
                if ("+".equals(sign)) return -1;
                boolean rial = line.substring(m.end()).trim().startsWith("ریال");
                if ("-".equals(sign) || (outWord && (lineOut || rial) && !t.contains("واریز"))) {
                    try { return Long.parseLong(m.group(2).replace(",", "")); }
                    catch (NumberFormatException e) { return -1; }
                }
            }
        }
        return -1;
    }
}
