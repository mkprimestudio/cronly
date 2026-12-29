package app.cronly;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

/**
 * A five-field cron expression (minute, hour, day-of-month, month, day-of-week),
 * parsed into sets, explained in plain English, and turned into the next run times.
 *
 * Supported syntax: *, numbers, a-b ranges, *&#47;n and a-b/n steps, comma lists,
 * and three-letter month and weekday names (JAN..DEC, SUN..SAT).
 */
public final class Cron {

    public static final String[] MONTH_NAMES = {"JAN", "FEB", "MAR", "APR", "MAY", "JUN",
            "JUL", "AUG", "SEP", "OCT", "NOV", "DEC"};
    public static final String[] DAY_NAMES = {"SUN", "MON", "TUE", "WED", "THU", "FRI", "SAT"};

    private final String expression;
    private final boolean[] minutes = new boolean[60];
    private final boolean[] hours = new boolean[24];
    private final boolean[] days = new boolean[32];
    private final boolean[] months = new boolean[13];
    private final boolean[] weekdays = new boolean[8];
    private final boolean dayRestricted;
    private final boolean weekdayRestricted;

    private Cron(String expression, String[] fields) {
        this.expression = expression;
        parseField(fields[0], 0, 59, null, minutes);
        parseField(fields[1], 0, 23, null, hours);
        parseField(fields[2], 1, 31, null, days);
        parseField(fields[3], 1, 12, MONTH_NAMES, months);
        parseField(fields[4], 0, 7, DAY_NAMES, weekdays);
        if (weekdays[7]) weekdays[0] = true;
        dayRestricted = !fields[2].equals("*");
        weekdayRestricted = !fields[4].equals("*");
    }

    public static Cron parse(String text) {
        if (text == null) throw new IllegalArgumentException("Empty expression");
        String trimmed = text.trim().replaceAll("\\s+", " ");
        if (trimmed.isEmpty()) throw new IllegalArgumentException("Empty expression");
        String[] fields = trimmed.split(" ");
        if (fields.length != 5) {
            throw new IllegalArgumentException("A cron expression has five fields, this one has " + fields.length);
        }
        return new Cron(trimmed, fields);
    }

    public String expression() {
        return expression;
    }

    private static void parseField(String field, int min, int max, String[] names, boolean[] out) {
        if (field.isEmpty()) throw new IllegalArgumentException("Empty field");
        for (String part : field.split(",")) {
            if (part.isEmpty()) throw new IllegalArgumentException("Empty list item in " + field);
            int step = 1;
            String range = part;
            int slash = part.indexOf('/');
            if (slash >= 0) {
                range = part.substring(0, slash);
                String stepText = part.substring(slash + 1);
                step = number(stepText, part);
                if (step <= 0) throw new IllegalArgumentException("Step must be 1 or more: " + part);
            }
            int from;
            int to;
            if (range.equals("*")) {
                from = min;
                to = max;
            } else if (range.indexOf('-') > 0) {
                String[] ends = range.split("-");
                if (ends.length != 2) throw new IllegalArgumentException("Bad range: " + part);
                from = value(ends[0], names, part);
                to = value(ends[1], names, part);
            } else {
                from = value(range, names, part);
                to = slash >= 0 ? max : from;
            }
            if (from < min || from > max) throw new IllegalArgumentException("Out of range (" + min + "-" + max + "): " + part);
            if (to < min || to > max) throw new IllegalArgumentException("Out of range (" + min + "-" + max + "): " + part);
            if (to < from) throw new IllegalArgumentException("Range runs backwards: " + part);
            for (int i = from; i <= to; i += step) out[i] = true;
        }
    }

    private static int number(String text, String part) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Not a number: " + part);
        }
    }

    private static int value(String text, String[] names, String part) {
        String t = text.trim();
        if (names != null) {
            String upper = t.toUpperCase(Locale.US);
            for (int i = 0; i < names.length; i++) {
                if (names[i].equals(upper)) return i + (names == MONTH_NAMES ? 1 : 0);
            }
        }
        return number(t, part);
    }

    /** The next {@code count} run times after {@code startMillis}, in the given zone. */
    public List<Long> nextRuns(long startMillis, TimeZone zone, int count) {
        List<Long> runs = new ArrayList<>();
        Calendar c = Calendar.getInstance(zone, Locale.US);
        c.setTimeInMillis(startMillis);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        c.add(Calendar.MINUTE, 1);
        long limit = startMillis + 5L * 366L * 24L * 60L * 60L * 1000L;
        int guard = 0;
        while (runs.size() < count && c.getTimeInMillis() <= limit && guard++ < 200000) {
            if (!months[c.get(Calendar.MONTH) + 1]) {
                c.set(Calendar.DAY_OF_MONTH, 1);
                c.set(Calendar.HOUR_OF_DAY, 0);
                c.set(Calendar.MINUTE, 0);
                c.add(Calendar.MONTH, 1);
                continue;
            }
            if (!dayMatches(c)) {
                c.set(Calendar.HOUR_OF_DAY, 0);
                c.set(Calendar.MINUTE, 0);
                c.add(Calendar.DAY_OF_MONTH, 1);
                continue;
            }
            if (!hours[c.get(Calendar.HOUR_OF_DAY)]) {
                c.set(Calendar.MINUTE, 0);
                c.add(Calendar.HOUR_OF_DAY, 1);
                continue;
            }
            if (!minutes[c.get(Calendar.MINUTE)]) {
                c.add(Calendar.MINUTE, 1);
                continue;
            }
            runs.add(c.getTimeInMillis());
            c.add(Calendar.MINUTE, 1);
        }
        return runs;
    }

    private boolean dayMatches(Calendar c) {
        boolean byDay = days[c.get(Calendar.DAY_OF_MONTH)];
        boolean byWeekday = weekdays[c.get(Calendar.DAY_OF_WEEK) - 1];
        if (dayRestricted && weekdayRestricted) return byDay || byWeekday;
        if (dayRestricted) return byDay;
        if (weekdayRestricted) return byWeekday;
        return true;
    }

    /** A plain-English sentence for the expression. */
    public String explain() {
        String time = describeTime();
        String days = describeDays();
        String sentence = time + ", " + days;
        return Character.toUpperCase(sentence.charAt(0)) + sentence.substring(1) + ".";
    }

    private String describeTime() {
        int minuteCount = count(minutes);
        int hourCount = count(hours);
        if (minuteCount == 60 && hourCount == 24) return "every minute";
        if (hourCount == 24) {
            int step = uniformStep(minutes, 0);
            if (step > 1) return "every " + step + " minutes";
            if (minuteCount == 1) return "every hour at :" + twoDigits(first(minutes));
            return "every hour at " + listMinutes();
        }
        int hourStep = uniformStep(hours, 0);
        if (minuteCount == 1 && hourStep > 1) return "every " + hourStep + " hours at :" + twoDigits(first(minutes));
        if (minuteCount == 1 && hourCount == 1) {
            return "at " + twoDigits(first(hours)) + ":" + twoDigits(first(minutes));
        }
        if (minuteCount == 1) return "at :" + twoDigits(first(minutes)) + " past hours " + listHours();
        return "at minutes " + listMinutes() + " past hours " + listHours();
    }

    private String describeDays() {
        StringBuilder sb = new StringBuilder();
        if (!dayRestricted && !weekdayRestricted) {
            sb.append("every day");
        } else if (dayRestricted && !weekdayRestricted) {
            sb.append("on ").append(dayPhrase());
        } else if (!dayRestricted) {
            sb.append(describeWeekdays());
        } else {
            sb.append("on ").append(dayPhrase()).append(" or ").append(describeWeekdays());
        }
        if (count(months) < 12) {
            sb.append(", in ").append(listMonths());
        }
        return sb.toString();
    }

    private String dayPhrase() {
        int n = count(days);
        return n == 1 ? "day " + first(days) + " of the month" : "days " + listDays() + " of the month";
    }

    private String describeWeekdays() {
        if (isWeekdaysOnly()) return "on weekdays";
        if (isWeekendsOnly()) return "on weekends";
        int n = count(weekdays);
        if (n == 1) return "on " + fullDay(first(weekdays));
        return "on " + listWeekdayNames();
    }

    private boolean isWeekdaysOnly() {
        return weekdays[1] && weekdays[2] && weekdays[3] && weekdays[4] && weekdays[5]
                && !weekdays[0] && !weekdays[6];
    }

    private boolean isWeekendsOnly() {
        return weekdays[0] && weekdays[6] && !weekdays[1] && !weekdays[2] && !weekdays[3]
                && !weekdays[4] && !weekdays[5];
    }

    private String listWeekdayNames() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 7; i++) {
            if (weekdays[i]) {
                if (sb.length() > 0) sb.append(", ");
                sb.append(fullDay(i));
            }
        }
        return sb.toString();
    }

    private static String fullDay(int index) {
        String[] names = {"Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"};
        return names[index];
    }

    private String listMinutes() {
        return listValues(minutes, 0, "");
    }

    private String listHours() {
        return listValues(hours, 0, "h");
    }

    private String listDays() {
        StringBuilder sb = new StringBuilder();
        for (int i = 1; i < days.length; i++) {
            if (days[i]) {
                if (sb.length() > 0) sb.append(", ");
                sb.append(i);
            }
        }
        return sb.toString();
    }

    private String listMonths() {
        StringBuilder sb = new StringBuilder();
        for (int i = 1; i <= 12; i++) {
            if (months[i]) {
                if (sb.length() > 0) sb.append(", ");
                sb.append(title(MONTH_NAMES[i - 1]));
            }
        }
        return sb.toString();
    }

    private static String listValues(boolean[] set, int start, String suffix) {
        StringBuilder sb = new StringBuilder();
        for (int i = start; i < set.length; i++) {
            if (set[i]) {
                if (sb.length() > 0) sb.append(", ");
                sb.append(twoDigits(i)).append(suffix);
            }
        }
        return sb.toString();
    }

    private static String title(String upper) {
        return upper.charAt(0) + upper.substring(1).toLowerCase(Locale.US);
    }

    private static String twoDigits(int value) {
        return value < 10 ? "0" + value : String.valueOf(value);
    }

    private static int count(boolean[] set) {
        int n = 0;
        for (boolean b : set) if (b) n++;
        return n;
    }

    private static int first(boolean[] set) {
        for (int i = 0; i < set.length; i++) if (set[i]) return i;
        return -1;
    }

    /** The step when the set is exactly {start, start+step, start+2*step, ...}, else 0. */
    private static int uniformStep(boolean[] set, int start) {
        int step = 0;
        int last = -1;
        for (int i = start; i < set.length; i++) {
            if (!set[i]) continue;
            if (last >= 0) {
                int gap = i - last;
                if (step == 0) step = gap;
                else if (step != gap) return 0;
            }
            last = i;
        }
        if (step > 0 && first(set) == start && last + step >= set.length) return step;
        return 0;
    }
}
