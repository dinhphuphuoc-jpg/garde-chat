package edu.utah.uauthorbot.util;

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
     * This methode parses the text of each message content list replaces HTML tags like <br> by %0a and removes all markdown annotations. This way when the phone gets an sms, the text should be clear.
     * @param messageContentList The list of message contents to process.
     * @return The processed list of message contents.
     */
    public static List<MessageContent> processMessageStringForSMSMessaging(List<MessageContent> messageContentList) {
        return messageContentList.stream()
                .map(messageContent -> {
                    final String text = messageContent.getText();

                    Pattern pattern = Pattern.compile("<br/?>", Pattern.CASE_INSENSITIVE);
                    Matcher matcher = pattern.matcher(text);

                    // Replace matched patterns with \n
                    final String modifiedText = matcher.replaceAll("\n");


                    messageContent.setText(modifiedText);
                    return messageContent;
                })
                .collect(Collectors.toList());
    }
}
