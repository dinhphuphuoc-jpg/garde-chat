package edu.utah.uauthorbot.services;

import org.apache.commons.jexl3.*;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class BooleanExpressionEvaluatorService {
    private final JexlEngine jexlEngine;

    public BooleanExpressionEvaluatorService(JexlEngine jexlEngine) {
        this.jexlEngine = jexlEngine;
    }

    public boolean evaluate(String rawExpression, Map<String, Object> variables) {
        if (rawExpression == null || rawExpression.trim().isEmpty()) {
            return true;
        }
        // Normalize the expression without converting to uppercase
        String expr = normalize(rawExpression);

        // Create the Jexl expression using the non-uppercase expression
        JexlExpression jexlExpression = jexlEngine.createExpression(expr);

        // Use a case-insensitive map wrapper for variables
        Map<String, Object> caseInsensitiveVariables = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        caseInsensitiveVariables.putAll(variables);

        // Create Jexl context and populate it with case-insensitive variables
        JexlContext ctx = new MapContext();
        caseInsensitiveVariables.forEach(ctx::set);

        // Evaluate the expression
        Object result = jexlExpression.evaluate(ctx);

        if (!(result instanceof Boolean)) {
            throw new IllegalArgumentException("Expression did not evaluate to boolean: " + rawExpression);
        }
        return (Boolean) result;
    }

    public Set<String> findVariables(String rawExpression) {
        if (rawExpression == null || rawExpression.trim().isEmpty()) {return Collections.emptySet();}
        String expr = normalize(rawExpression.toUpperCase());
        JexlScript jexlScript = jexlEngine.createScript(expr);

        // Variables are returned as parts (for dotted identifiers)
        Set<List<String>> vars = jexlScript.getVariables(); // may be null if none
        Set<String> variableNames = vars == null
                ? Collections.emptySet()
                : vars.stream()
                .map(parts -> String.join(".", parts))
                .collect(Collectors.toSet());
        return variableNames;
    }

    // Turn user input like "3x+y = 4z" into "3*x + y == 4*z"
    private String normalize(String input) {
        String s = input;

        // Replace single = with ==, but do not touch >=, <=, !=, ==.
        s = Pattern.compile("(?<![!<>=])=(?!=)").matcher(s).replaceAll("==");

        // Allow case-insensitive operators like 'and', 'or', 'not' by normalizing to JEXL ops (optional)
        s = s.replaceAll("(?i)\\band\\b", "&&")
                .replaceAll("(?i)\\bor\\b", "||")
                .replaceAll("(?i)\\bnot\\b", "!")
                .replaceAll("(?i)\\bAND\\b", "&&")
                .replaceAll("(?i)\\bOR\\b", "||")
                .replaceAll("(?i)\\bNOT\\b", "!");

        // Insert implicit multiplication: number followed by identifier => number*identifier
//        s = Pattern.compile("(?<=[0-9])(?=[A-Za-z_])").matcher(s).replaceAll("*");

        // Optional: close-parenthesis or identifier followed by identifier/number => insert *
        // For example: "(x+1)y" or "x y" => "(x+1)*y" or "x*y"
//        s = Pattern.compile("(?<=[)A-Za-z_])(?=[A-Za-z_])").matcher(s).replaceAll("*");
//        s = Pattern.compile("(?<=[)A-Za-z_])(?=[0-9])").matcher(s).replaceAll("*");

        return s;
    }

    /**
     * Parse-only validation of the expression (no evaluation).
     * Returns detailed error information if syntax is invalid.
     */
    public ValidationResult validateSyntax(String rawExpression) {
        if (rawExpression == null || rawExpression.trim().isEmpty()) {
            return ValidationResult.valid();
        }
        String expr = normalize(rawExpression);
        try {
            // Parse/compile only; this throws JexlException on syntax errors
            jexlEngine.createExpression(expr);
            return ValidationResult.valid();
        } catch (JexlException e) {
            JexlInfo info = e.getInfo();
            Integer line = (info != null) ? info.getLine() : null;
            Integer column = (info != null) ? info.getColumn() : null;
            String message = e.getLocalizedMessage();
            return ValidationResult.invalid(message, line, column);
        }
    }

    /**
     * Convenience method that returns true if the expression is syntactically valid.
     */
    public boolean isValidSyntax(String rawExpression) {
        return validateSyntax(rawExpression).isValid();
    }

    public static class ValidationResult {
        private final boolean valid;
        private final String errorMessage;
        private final Integer line;
        private final Integer column;

        private ValidationResult(boolean valid, String errorMessage, Integer line, Integer column) {
            this.valid = valid;
            this.errorMessage = errorMessage;
            this.line = line;
            this.column = column;
        }

        public static ValidationResult valid() {
            return new ValidationResult(true, null, null, null);
        }

        public static ValidationResult invalid(String errorMessage, Integer line, Integer column) {
            return new ValidationResult(false, errorMessage, line, column);
        }

        public boolean isValid() {
            return valid;
        }

        public String getErrorMessage() {
            return errorMessage;
        }

        public Integer getLine() {
            return line;
        }

        public Integer getColumn() {
            return column;
        }
    }



}