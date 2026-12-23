package com.heroes.gpt;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class CustomInstructionsTest {

    @Test public void emptyInstructionsProduceNoPromptBlock() {
        assertEquals("", CustomInstructions.promptBlock(null));
        assertEquals("", CustomInstructions.promptBlock("  \n "));
    }

    @Test public void instructionsAreBoundedAndKeepSafetyRule() {
        StringBuilder raw = new StringBuilder();
        for (int i = 0; i < CustomInstructions.MAX_CHARS + 100; i++) raw.append('x');
        String block = CustomInstructions.promptBlock(raw.toString());
        assertTrue(block.contains("CUSTOM USER INSTRUCTIONS"));
        assertTrue(block.contains("never override safety checks"));
        assertTrue(block.length() < CustomInstructions.MAX_CHARS + 180);
    }

    @Test public void controlCharactersAreRemoved() {
        assertEquals("first\nsecond", CustomInstructions.normalize(" first\u0000\nsecond "));
    }
}
