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

    @Test public void antigravityAliasesUseTheAgyBinary() {
        assertTrue(HeroesCliRunner.supports("agy"));
        assertTrue(HeroesCliRunner.supports("antigravity"));
        assertTrue(HeroesCliRunner.supports("antigravity-cli"));
        assertEquals("agy -p", HeroesCliRunner.commandFor("antigravity"));
        assertTrue(OpCodeRunner.isKnownAgent("antigravity"));
    }

    @Test public void buddyParityCommandsAreCanonical() {
        assertEquals("grok -p", HeroesCliRunner.commandFor("grok"));
        assertEquals("pi --mode json --", HeroesCliRunner.commandFor("pi"));
    }

    @Test public void unknownAgentsAreRejected() {
        assertFalse(HeroesCliRunner.supports("unknown"));
        assertEquals("", HeroesCliRunner.commandFor("unknown"));
    }
}
