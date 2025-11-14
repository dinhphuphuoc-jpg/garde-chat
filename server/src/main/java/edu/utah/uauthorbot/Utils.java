package edu.utah.uauthorbot;

import edu.utah.uauthorbot.model.ChatbotMessage;
import edu.utah.uauthorbot.model.MessageContent;

import java.text.SimpleDateFormat;
import java.time.Instant;
import java.util.Date;
import java.util.TimeZone;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class Utils {
    public static String dateToISO8601String(Date date) {
        SimpleDateFormat sdf;
        sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSXXX");
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        String formattedDatetime = sdf.format(date);
        return formattedDatetime;
    }

    public static Date now() {
        return Date.from( Instant.now() );
    }


    /**
     * Processes the message content within a ChatbotMessage object by replacing any occurrences of HTML line break tags
     * such as '<br>' or '<br/>' with newline characters ('\n'). This ensures that the text is properly formatted for SMS
     * messaging without HTML tags.
     *
     * The method iterates over each MessageContent in the ChatbotMessage's message content list, performs the replacement,
     * and then updates the message content list with the processed text.
     *
     * @param chatbotMessage The ChatbotMessage object whose message content list will be processed and modified.
     */
    public static void processMessageStringForSMSMessaging(ChatbotMessage chatbotMessage) {
        chatbotMessage.setMessageContentList( chatbotMessage.getMessageContentList().stream()
                .map(iMessageContent -> {
                    if (!(iMessageContent instanceof MessageContent)) {
                        return null;
                    }
                    MessageContent messageContent = (MessageContent) iMessageContent;
                    final String text = messageContent.getText();

                    Pattern pattern = Pattern.compile("<br/?>", Pattern.CASE_INSENSITIVE);
                    Matcher matcher = pattern.matcher(text);

                    // Replace matched patterns with \n
                    String modifiedText = matcher.replaceAll("\n");

//                    // Convert HTML anchor tags to plain text format
                    modifiedText = convertHtmlAnchorsToPlainText(modifiedText);

                    messageContent.setText(modifiedText);
                    return messageContent;
                })
                .collect(Collectors.toList())
        );
    }

    /**
     * Converts HTML anchor tags to plain text format by extracting the link text and URL,
     * and formatting them as "link text (URL)".
     *
     * For example: <a href="https://www.utah.edu" target="_blank">Click here</a>
     * becomes: Click here (https://www.utah.edu)
     *
     * @param text The text containing HTML anchor tags to be converted.
     * @return The text with anchor tags converted to plain text format.
     */
    private static String convertHtmlAnchorsToPlainText(String text) {
        // Pattern to match anchor tags with href attribute
        // Captures: href value and link text
        Pattern anchorPattern = Pattern.compile(
                "<a\\s+[^>]*href=[\"']([^\"']+)[\"'][^>]*>([^<]+)</a>",
                Pattern.CASE_INSENSITIVE
        );
        Matcher anchorMatcher = anchorPattern.matcher(text);
        StringBuffer result = new StringBuffer();

        while (anchorMatcher.find()) {
            String url = anchorMatcher.group(1);
            String linkText = anchorMatcher.group(2);
            // Replace with "link text (URL) "
            String replacement = linkText + " (" + url + ") ";
            anchorMatcher.appendReplacement(result, Matcher.quoteReplacement(replacement));
        }
        anchorMatcher.appendTail(result);

        return result.toString();
    }
}


// <a href="https://www.utah.edu" target="_blank">Click here to visit Utah State University</a>

// 1- Click here to visit Utah State University (https://www.utah.edu)
// 2- https://www.utah.edu

