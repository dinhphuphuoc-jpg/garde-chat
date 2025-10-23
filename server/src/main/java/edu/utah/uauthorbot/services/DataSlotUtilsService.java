package edu.utah.uauthorbot.services;

import edu.utah.uauthorbot.model.entities.ChatbotSession;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class DataSlotUtilsService {
    private final Pattern slotPattern;

    public DataSlotUtilsService(Pattern slotPattern) {
        this.slotPattern = slotPattern;
    }

    /**
     * Replaces placeholders in the given input string with their corresponding values
     * from the chatbot session's data slots.
     *
     * The input string may contain placeholders enclosed in a specific pattern, such as {slotName}.
     * These placeholders will be replaced with the values retrieved from the chatbot session's
     * data slots. If a placeholder is not found or its value is null, it will be replaced with an
     * empty string.
     *
     * @param inputString the string containing placeholders to be replaced
     * @param chatbotSession the chatbot session object containing the data slots with placeholder values
     * @return the input string with placeholders replaced by their corresponding slot values
     */
    public String replaceStringWithSlotValue(String inputString, ChatbotSession chatbotSession) {
        if (inputString == null || inputString.isBlank())
            return "";
        Matcher matcher = slotPattern.matcher(inputString);
        StringBuffer result = new StringBuffer();

        while (matcher.find()) {
            String placeholder = matcher.group(1);
            String replacement = "";
            if (chatbotSession.getDataSlots().get(placeholder) instanceof Boolean)
            {
                replacement = Boolean.toString( (Boolean) chatbotSession.getDataSlots().get(placeholder) );
            } else if (chatbotSession.getDataSlots().get(placeholder) instanceof Date) {
                //need to test this.
                replacement =  chatbotSession.getDataSlots().get(placeholder).toString();
            } else if (chatbotSession.getDataSlots().get(placeholder) instanceof Double) {

                replacement =  formatDouble((double)chatbotSession.getDataSlots().get(placeholder));

            } else if (chatbotSession.getDataSlots().get(placeholder) != null) {
                replacement = chatbotSession.getDataSlots().get(placeholder).toString();
            }

            if (replacement != null) {
                matcher.appendReplacement(result, replacement);
            }
        }
        matcher.appendTail(result);
        return result.toString();
    }

    /**
     * Formats a double value into a string. If the double value can be represented
     * as an integer (i.e., without a fractional part), the string will contain only
     * the integer part. Otherwise, the string will represent the original double
     * value with its fractional part.
     *
     * @param number the double value to be formatted
     * @return a string representation of the double value, formatted to exclude
     *         the fractional part if it is equivalent to an integer
     */
    private String formatDouble(double number) {
        // Check if the double can be represented as an integer
        if (number == (int) number) {
            // It's an integer, return the integer part without .0
            return String.valueOf((int) number);
        } else {
            // It's a decimal, return the original double as a string
            return String.valueOf(number);
        }
    }
}
