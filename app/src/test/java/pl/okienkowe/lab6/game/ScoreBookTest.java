package pl.okienkowe.lab6.game;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ScoreBookTest {
    private final ScoreBook book = new ScoreBook(new MemoryStore());

    @Test
    public void emptyBookHasNoRecords() {
        assertEquals(ScoreBook.NO_TIME, book.getBestTimeMillis("level1"));
        assertEquals(0, book.getBestScore("level1"));
    }

    @Test
    public void firstResultIsRecord() {
        ScoreBook.Result r = book.submit("level1", 30000, 200);
        assertTrue(r.newBestTime);
        assertTrue(r.newBestScore);
        assertEquals(30000, book.getBestTimeMillis("level1"));
        assertEquals(200, book.getBestScore("level1"));
    }

    @Test
    public void onlyBetterValuesReplaceRecords() {
        book.submit("level1", 30000, 200);
        ScoreBook.Result faster = book.submit("level1", 25000, 150);
        assertTrue(faster.newBestTime);
        assertFalse(faster.newBestScore);
        ScoreBook.Result slower = book.submit("level1", 40000, 300);
        assertFalse(slower.newBestTime);
        assertTrue(slower.newBestScore);
        assertEquals(25000, book.getBestTimeMillis("level1"));
        assertEquals(300, book.getBestScore("level1"));
    }

    @Test
    public void levelsAreIndependentAndClearRemovesAll() {
        book.submit("level1", 30000, 200);
        assertEquals(ScoreBook.NO_TIME, book.getBestTimeMillis("level2"));
        book.clear();
        assertEquals(ScoreBook.NO_TIME, book.getBestTimeMillis("level1"));
    }

    @Test
    public void formatsTime() {
        assertEquals("1:05.3", ScoreBook.formatTime(65_350));
        assertEquals("0:00.0", ScoreBook.formatTime(0));
        assertEquals("–", ScoreBook.formatTime(ScoreBook.NO_TIME));
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsNegativeTime() {
        book.submit("level1", -5, 10);
    }
}
