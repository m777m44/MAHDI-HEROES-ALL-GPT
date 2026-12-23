package com.heroes.gpt;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import org.junit.Test;

public class BubbleStateTest {

    @Test public void defaultsAreNegative() {
        assertEquals(-1, BubbleState.x(null));
        assertEquals(-1, BubbleState.y(null));
        assertEquals(0, BubbleState.face(null));
        assertFalse(BubbleState.has(null));
    }

    @Test public void mutationsAreSafe() {
        BubbleState.save(null, 10, 20, 3);
        BubbleState.saveFace(null, 2);
        BubbleState.clear(null);
        assertFalse(BubbleState.has(null));
    }
}
