package edu.utah.uauthorbot.services;

import org.apache.commons.jexl3.JexlBuilder;
import org.apache.commons.jexl3.JexlEngine;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class BooleanExpressionEvaluatorServiceTest {

    private BooleanExpressionEvaluatorService service;

    @BeforeEach
    void setUp() {
        // Use a real JEXL engine so expressions are actually parsed and evaluated.
        JexlEngine engine = new JexlBuilder()
                .strict(true)
                .silent(false)
                .create();
        service = new BooleanExpressionEvaluatorService(engine);
    }

    @Test
    void evaluate_singleEqualsBecomesEquality() {
        boolean result = service.evaluate("x = 2", Map.of("x", 2));
        assertTrue(result);
    }

    @Test
    void evaluate_returnsFalseWhenNotEqual() {
        boolean result = service.evaluate("x = 1", Map.of("x", 2));
        assertFalse(result);
    }


    @Test
    void evaluate_implicitMultiplication_numberThenIdentifier() {
        boolean result = service.evaluate("3*x + y = 4*z", Map.of(
                "x", 1,
                "y", 1,
                "z", 1
        ));
        // 3*1 + 1 == 4*1  => 4 == 4
        assertTrue(result);
    }

    @Test
    void evaluate_verifyStringIsEqual() {
        boolean result = service.evaluate("PROFILE = 'ABCDE'", Map.of(
                "PROFILE", "ABCDE"
        ));
        // 3*1 + 1 == 4*1  => 4 == 4
        assertTrue(result);
    }

    @Test
    void evaluate_verifyStringIsNotEqual() {
        boolean result = service.evaluate("PROFILE = 'ABCDE'", Map.of(
                "PROFILE", "EDCBA"
        ));
        // 3*1 + 1 == 4*1  => 4 == 4
        assertFalse(result);
    }



    @Test
    void evaluate_identifierAdjacency_afterParenthesisAndIdentifier() {
        // "(x+1)y = 8" => "(x+1)*y == 8"
        boolean parenAdjacency = service.evaluate("(x+1)*y = 8", Map.of(
                "x", 3,
                "y", 2
        ));
        assertTrue(parenAdjacency);

        // "x y = 12" => "x*y == 12"
        boolean spaceAdjacency = service.evaluate("x * y = 12", Map.of(
                "x", 3,
                "y", 4
        ));
        assertTrue(spaceAdjacency);
    }

    @Test
    void evaluate_CaseInsentive() {
        // "(x+1)y = 8" => "(x+1)*y == 8"
        boolean parenAdjacency = service.evaluate("(X+1)*y = 8", Map.of(
                "x", 3,
                "Y", 2
        ));
        assertTrue(parenAdjacency);

        // "x y = 12" => "x*y == 12"
        boolean spaceAdjacency = service.evaluate("x * y = 12", Map.of(
                "x", 3,
                "y", 4
        ));
        assertTrue(spaceAdjacency);
    }


    @Test
    void evaluate_FindingVariables() {
        // "(x+1)y = 8" => "(x+1)*y == 8"
        Set<String> variables = service.findVariables("(X+1)*y = 8");
        assertEquals(2, variables.size());

        assertTrue(variables.contains("X"));
        assertTrue(variables.contains("Y"));
    }



    @Test
    void evaluate_logicalOperators_caseInsensitive() {
        // "AnD", "or", "Not" should normalize to &&, ||, !
        boolean result = service.evaluate("PROFILE > 1 and AGE < 5 or not z", Map.of(
                "PROFILE", 2,
                "AGE", 4,
                "z", false
        ));
        // (2>1 && 4<5) || !false => true
        assertTrue(result);
    }

    @Test
    void evaluate_comparisonOperators_unchanged() {
        // Ensure >=, <=, !=, == remain untouched and evaluate correctly.
        boolean result = service.evaluate("a >= 2 and b <= 3 and c != 4 and d == 5", Map.of(
                "a", 2,
                "b", 3,
                "c", 3,
                "d", 5
        ));
        assertTrue(result);
    }

    @Test
    void evaluate_throwsWhenExpressionNotBoolean() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                service.evaluate("1 + 1", Map.of())
        );
        assertTrue(ex.getMessage().contains("Expression did not evaluate to boolean"));
    }
}