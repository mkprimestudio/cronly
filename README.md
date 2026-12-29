<div align="center">

<h1>Cronly</h1>

<p><b>Paste a cron expression. Get it in English, and the next five times it runs.</b></p>

<p>
  <a href="https://github.com/mkprimestudio/cronly"><img src="https://img.shields.io/badge/source-GitHub-181717?style=for-the-badge&logo=github&logoColor=white" alt="Source on GitHub"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-MIT-22C55E?style=for-the-badge" alt="License: MIT"></a>
  <a href="https://github.com/mkprimestudio/cronly/releases/latest"><img src="https://img.shields.io/badge/APK-v1%2E0%2E0%20%C2%B7%206%2E5%20MB-0F172A?style=for-the-badge&logo=android&logoColor=3DDC84" alt="Android APK, v1.0.0, 6.5 MB"></a>
</p>

</div>

`0 9 * * 1-5` is a sentence, and you should not have to decode it in your head every time. Cronly reads it back: **"At 09:00, on weekdays."** Then it shows the next five times that job will actually run, in your own time zone, with the weekday spelled out.

One screen, no account, no internet permission at all.

![Cronly](docs/screenshot-1.png)

## Who it's for

- Anyone who writes a cron line, pastes it into a server, and then wonders whether `30 2 * * 0` really means Sunday at half past two.
- People reviewing someone else's crontab and needing the plain-English version before they touch it.
- Anyone who wants to check the answer on the phone, offline, without handing a schedule to a web service.

## What it does

- **Reads the expression back in English**, e.g. `*/15 * * * *` → "Every 15 minutes, every day." / `0 0 1 * *` → "At 00:00, on day 1 of the month."
- **Shows the next five runs** in the phone's time zone, each with its weekday and date, so a mistake in the day field is obvious at a glance.
- **Six presets** for the expressions people actually write: every 15 minutes, weekdays at 09:00, first of the month, Sunday 02:30, every six hours, and two named weekdays.
- **Full five-field syntax**: `*`, numbers, ranges (`1-5`), steps (`*/15`, `0-30/10`), lists (`MON,WED,FRI`), and three-letter month and weekday names. `7` is accepted as Sunday.
- **Says what is wrong** instead of guessing: `60 * * * *` tells you the field is out of range, `* * *` tells you how many fields a cron expression has.

![Every 15 minutes](docs/screenshot-2.png)

## Install

1. Download `cronly-1.0.0.apk` (6.5 MB) from [Releases](https://github.com/mkprimestudio/cronly/releases/latest).
2. Open it on the phone and allow installing from that source when Android asks.
3. Install, open, type or tap an expression.

Requires Android 7.0 (API 24) or newer. No permissions at all, not even internet.

## Not in 1.0.0 (honestly)

- Five fields only: no seconds field, no `@daily` / `@reboot` macros.
- Quartz-style `?` and `L` are not supported.
- No cron editor wizard: you type the expression, it explains it.
- No saved list of expressions yet; the field keeps the last one for the session only.

## Build it yourself

Requirements: JDK 17, Android SDK with `build-tools;34.0.0` and `platforms;android-34`.

```bash
git clone https://github.com/mkprimestudio/cronly.git
cd cronly
gradle assembleDebug   # Gradle 8.7 + JDK 17
```

Kotlin + Jetpack Compose (Material 3). The parser and scheduler are plain Java (`app/src/main/java/app/cronly/Cron.java`), so they also run on a desktop JVM.

### Tests

```bash
gradle test
```

19 JVM tests cover the parser and the scheduler: `*/15` stepping, weekday ranges skipping the weekend, first-of-month rollover, Sunday-as-7, named fields, every-six-hours, an impossible date (`31 2 *`) returning nothing instead of hanging, runs staying strictly increasing across a DST switch, and the explainer's exact sentences. Malformed input is tested too: out-of-range values, wrong field counts, `*/0`, and backwards ranges.

Two Robolectric tests render the screen with Android's own graphics stack. Both screenshots above are those renders.

## What was and was not tested

- **Tested:** 19 JVM tests on parsing and next-run calculation, and Robolectric renders of both states (weekday expression and every-15-minutes).
- **Checked statically:** manifest (`app.cronly`, versionCode 1, versionName 1.0.0, minSdk 24, targetSdk 34, no permissions) via `aapt2 dump badging`, and the release signature.
- **Not tested:** installation on a physical device, because the build machine has no emulator. The app is arithmetic plus drawing, so the risk is low, but the first launch is yours.

## Privacy

No permissions in the manifest, no `INTERNET`, no analytics, no network code. The UI uses Jetpack Compose, which ships inside the app; nothing calls out. Nothing is stored: `android:allowBackup="false"`.

## License

MIT, see [`LICENSE`](LICENSE). Built by [Mohamed Kamal](https://github.com/mkprimestudio).

---

<div dir="rtl">

## بالعربي

**كرونلي** بيقرأ لك تعبير الكرون ويرجّعه إنجليزي مفهوم، ويوريك الخمس تشغيلات الجاية في توقيت تليفونك.

- اكتب التعبير زي `0 9 * * 1-5` فيطلع لك: "At 09:00, on weekdays." — يعني كل يوم شغل الساعة 9 الصبح.
- تحتيه الخمس معاديد الجاية باليوم والتاريخ، فتعرف لو الغلط في خانة اليوم على طول.
- 6 اختصارات جاهزة لأكتر تعبيرات بتتكتب: كل 15 دقيقة، أيام الشغل 9 الصبح، أول الشهر، الحد 2:30، كل 6 ساعات، ويومين بالأسماء.
- بيفهم `*` والأرقام والمدى `1-5` والخطوات `*/15` والقوايم `MON,WED,FRI` وأسماء الشهور والأيام بثلاث حروف.
- لو التعبير غلط بيقول لك الغلط فين بدل ما يخمّن.

**التحميل:** من صفحة [Releases](https://github.com/mkprimestudio/cronly/releases/latest)، ملف `cronly-1.0.0.apk`. أندرويد 7 وأحدث.

مفيش أي صلاحيات خالص، ولا حتى إنترنت. مفيش حساب، ومفيش حاجة بتتخزن على التليفون.

</div>
