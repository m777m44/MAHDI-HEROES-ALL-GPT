package com.heroes.gpt;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.util.List;

import org.junit.Test;

public class LongMemoryTest {

    @Test public void correctionsAreExtractedFromUserMessages() {
        List<String> notes = LongMemory.fromCorrection("use Java instead\nplease remember my project name");
        assertFalse(notes.isEmpty());
        assertTrue(notes.get(0).toLowerCase().contains("java"));
    }

    @Test public void correctionReplacesSimilarEarlierNote() throws Exception {
        File file = File.createTempFile("heroes-memory", ".jsonl");
        assertTrue(file.delete());
        try {
            LongMemory memory = new LongMemory(file);
            memory.add("always use Python", LongMemory.KIND_USER);
            LongMemory.Note corrected = memory.correct("always use Java instead");
            assertEquals(LongMemory.KIND_CORRECTION, corrected.kind);
            assertTrue(corrected.text.contains("Java"));
            assertEquals(1, memory.all().size());
            String block = LongMemory.promptBlock(memory.recall("Java project", 4, 1000));
            assertTrue(block.contains("Correction"));
        } finally {
            file.delete();
            new File(file.getPath() + ".tmp").delete();
        }
    }

    @Test public void secretsAreNotSavedAsCorrections() throws Exception {
        File file = File.createTempFile("heroes-memory", ".jsonl");
        assertTrue(file.delete());
        try {
            LongMemory memory = new LongMemory(file);
            assertNull(memory.correct("token=abcdefghijklmnopqrstuvwxyz123456"));
            assertEquals(0, memory.size());
        } finally {
            file.delete();
            new File(file.getPath() + ".tmp").delete();
        }
    }
}
