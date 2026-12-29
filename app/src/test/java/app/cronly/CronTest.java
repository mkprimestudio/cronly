package app.cronly;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.junit.Test;

import java.util.Calendar;
import java.util.List;
import java.util.TimeZone;

public class CronTest {

    private static final TimeZone CAIRO = TimeZone.getTimeZone("Africa/Cairo");

    private static long at(int year, int month, int day, int hour, int minute) {
        Calendar c = Calendar.getInstance(CAIRO);
        c.clear();
        c.set(year, month - 1, day, hour, minute, 0);
        return c.getTimeInMillis();
    }

    private static String fmt(long millis) {
        Calendar c = Calendar.getInstance(CAIRO);
        c.setTimeInMillis(millis);
        return String.format("%04d-%02d-%02d %02d:%02d",
                c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH),
                c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE));
    }

    @Test
    public void everyFifteenMinutes() {
        Cron cron = Cron.parse("*/15 * * * *");
        List<Long> runs = cron.nextRuns(at(2026, 1, 1, 10, 7), CAIRO, 3);
        assertEquals("2026-01-01 10:15", fmt(runs.get(0)));
        assertEquals("2026-01-01 10:30", fmt(runs.get(1)));
        assertEquals("2026-01-01 10:45", fmt(runs.get(2)));
    }

    @Test
    public void weekdaysAtNineSkipsTheWeekend() {
        Cron cron = Cron.parse("0 9 * * 1-5");
        // 2026-01-02 is a Friday
        List<Long> runs = cron.nextRuns(at(2026, 1, 2, 10, 0), CAIRO, 2);
        assertEquals("2026-01-05 09:00", fmt(runs.get(0)));
        assertEquals("2026-01-06 09:00", fmt(runs.get(1)));
    }

    @Test
    public void firstOfTheMonthMidnight() {
        Cron cron = Cron.parse("0 0 1 * *");
        List<Long> runs = cron.nextRuns(at(2026, 3, 15, 12, 0), CAIRO, 2);
        assertEquals("2026-04-01 00:00", fmt(runs.get(0)));
        assertEquals("2026-05-01 00:00", fmt(runs.get(1)));
    }

    @Test
    public void sundayAtHalfPastTwo() {
        Cron cron = Cron.parse("30 2 * * 0");
        List<Long> runs = cron.nextRuns(at(2026, 6, 10, 9, 0), CAIRO, 1);
        assertEquals("2026-06-14 02:30", fmt(runs.get(0)));
    }

    @Test
    public void namesAndNumbersAgree() {
        Cron named = Cron.parse("0 9 * * MON-FRI");
        Cron numeric = Cron.parse("0 9 * * 1-5");
        long start = at(2026, 2, 1, 8, 0);
        assertEquals(named.nextRuns(start, CAIRO, 5), numeric.nextRuns(start, CAIRO, 5));
    }

    @Test
    public void sevenIsSunday() {
        Cron seven = Cron.parse("0 12 * * 7");
        Cron zero = Cron.parse("0 12 * * 0");
        long start = at(2026, 4, 1, 0, 0);
        assertEquals(zero.nextRuns(start, CAIRO, 3), seven.nextRuns(start, CAIRO, 3));
    }

    @Test
    public void everySixHours() {
        Cron cron = Cron.parse("0 */6 * * *");
        List<Long> runs = cron.nextRuns(at(2026, 5, 1, 7, 0), CAIRO, 3);
        assertEquals("2026-05-01 12:00", fmt(runs.get(0)));
        assertEquals("2026-05-01 18:00", fmt(runs.get(1)));
        assertEquals("2026-05-02 00:00", fmt(runs.get(2)));
    }

    @Test
    public void impossibleDateReturnsNothing() {
        Cron cron = Cron.parse("0 0 31 2 *");
        assertTrue(cron.nextRuns(at(2026, 1, 1, 0, 0), CAIRO, 3).isEmpty());
    }

    @Test
    public void runsAreStrictlyIncreasingAcrossDst() {
        // Egypt springs forward in late April; a 03:00 daily job must still fire once a day
        Cron cron = Cron.parse("0 3 * * *");
        List<Long> runs = cron.nextRuns(at(2026, 4, 20, 12, 0), CAIRO, 10);
        assertEquals(10, runs.size());
        for (int i = 1; i < runs.size(); i++) {
            assertTrue(runs.get(i) > runs.get(i - 1));
        }
    }

    @Test
    public void explainsEveryFifteenMinutes() {
        assertEquals("Every 15 minutes, every day.", Cron.parse("*/15 * * * *").explain());
    }

    @Test
    public void explainsWeekdayNine() {
        assertEquals("At 09:00, on weekdays.", Cron.parse("0 9 * * 1-5").explain());
    }

    @Test
    public void explainsFirstOfMonth() {
        assertEquals("At 00:00, on day 1 of the month.", Cron.parse("0 0 1 * *").explain());
    }

    @Test
    public void explainsEverySixHours() {
        assertEquals("Every 6 hours at :00, every day.", Cron.parse("0 */6 * * *").explain());
    }

    @Test
    public void explainsMonthlyOnWeekdays() {
        assertEquals("At 08:30, on day 1 of the month or on weekdays.",
                Cron.parse("30 8 1 * 1-5").explain());
    }

    @Test
    public void rejectsOutOfRange() {
        assertFails("60 * * * *");
        assertFails("* 24 * * *");
        assertFails("* * 32 * *");
        assertFails("* * * 13 *");
        assertFails("* * * * 8");
    }

    @Test
    public void rejectsMalformed() {
        assertFails("");
        assertFails("* * *");
        assertFails("* * * * * *");
        assertFails("abc * * * *");
        assertFails("5-1 * * * *");
        assertFails("*/0 * * * *");
    }

    @Test
    public void whitespaceIsForgiven() {
        Cron cron = Cron.parse("  0   9  *  *  1-5 ");
        assertEquals("At 09:00, on weekdays.", cron.explain());
        assertFalse(cron.nextRuns(at(2026, 1, 1, 0, 0), CAIRO, 1).isEmpty());
    }

    private static void assertFails(String expression) {
        try {
            Cron.parse(expression);
            fail("Expected a rejection for: " + expression);
        } catch (IllegalArgumentException expected) {
            // fine
        }
    }
}
