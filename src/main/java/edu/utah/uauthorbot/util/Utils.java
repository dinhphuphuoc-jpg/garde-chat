package edu.utah.uauthorbot.util;

import edu.utah.uauthorbot.model.ChatbotMessage;
import edu.utah.uauthorbot.model.MessageContent;

import java.text.SimpleDateFormat;
import java.time.Instant;
import java.util.Date;
import java.util.List;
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
                    final String modifiedText = matcher.replaceAll("\n");


                    messageContent.setText(modifiedText);
                    return messageContent;
                })
                .collect(Collectors.toList())
        );
    }
}
