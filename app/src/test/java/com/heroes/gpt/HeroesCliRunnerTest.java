package com.heroes.gpt;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class HeroesCliRunnerTest {

    @Test public void hermesIsSupportedWithOfficialSingleQueryCommand() {
        assertTrue(HeroesCliRunner.supports("hermes"));
        assertTrue(HeroesCliRunner.supports(" HERMES "));
        assertEquals("hermes chat -q", HeroesCliRunner.commandFor("hermes"));
        assertTrue(OpCodeRunner.isKnownAgent("hermes"));
    }

    @Test public void unknownAgentsAreRejected() {
        assertFalse(HeroesCliRunner.supports("unknown"));
        assertEquals("", HeroesCliRunner.commandFor("unknown"));
    }
}
