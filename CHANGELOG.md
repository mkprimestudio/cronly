# Changelog

## v1.0.0 — 2026-12-29

- First release. Paste a five-field cron expression and read it back in English.
- Next five run times in the phone's own time zone, with the weekday spelled out.
- Presets for the expressions people actually write: every 15 minutes, weekdays at 09:00, first of the month, Sunday 02:30, every six hours, two named days.
- Supports `*`, numbers, ranges, steps, lists, and three-letter month and weekday names.
- No permissions at all, not even internet. 19 JVM tests on the parser and the scheduler.
