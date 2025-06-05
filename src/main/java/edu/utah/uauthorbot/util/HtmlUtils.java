package edu.utah.uauthorbot.util;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;

import java.util.regex.Pattern;

public class HtmlUtils {
    // Accepts things like: <tag>, </tag>, <tag attr="v">, <br/>
    private static final Pattern TAG_PATTERN = Pattern.compile("<\\/?[a-zA-Z][^>]*>");


    private HtmlUtils() { /* utility – no instances */ }

    /**
     * Returns {@code true} when the supplied text contains what really looks
     * like HTML markup.  It is intentionally conservative: plain e-mails that
     * merely contain “< 3” or angle-bracket math will not be treated as HTML.
     */
    public static boolean isHtml(String candidate) {
        if (candidate == null || candidate.isBlank()) {
            return false;
        }

        // 1.  Very quick heuristic: any tag-shaped token?
        String trimmed = candidate.trim();
        if (!TAG_PATTERN.matcher(trimmed).find()) {
            return false;                              // no angle-bracket tokens
        }

        // 2.  Deeper verification with JSoup
        //     If JSoup finds at least one element inside <body> we can be
        //     reasonably certain the input is HTML and not plain text that
        //     happens to contain angle brackets.
        Document doc = Jsoup.parse(trimmed);
        return doc.body().children().size() > 0;
    }


    /**
     * Strips HTML markup and returns only the text that a user would see.
     * If the input does not look like HTML, it is returned unchanged.
     */
    public static String stripHtmlIfPresent(String input) {
        if (!isHtml(input)) {
            return input;                     // nothing to do
        }
        Document doc = Jsoup.parse(input);    // full HTML parser
        return doc.text();                    // visible text only
    }

}
