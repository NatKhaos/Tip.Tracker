# TipTracker — Outline Report

- **Course:** Mobile App Development
- **Developer:** Natasha Merangoli Pounds
- **Application:** TipTracker, a shift and tip tracking app for restaurant servers
- **Language / Platform:** Java · Android (Android Studio)
- **GitHub Repository:** [https://github.com/NatKhaos/Tip.Tracker](https://github.com/NatKhaos/Tip.Tracker)
- **README:** [https://github.com/NatKhaos/Tip.Tracker/blob/master/README.md](https://github.com/NatKhaos/Tip.Tracker/blob/master/README.md)
- **Wiki:** [https://github.com/NatKhaos/Tip.Tracker/wiki](https://github.com/NatKhaos/Tip.Tracker/wiki)

---

This report outlines the TipTracker application developed this term. It covers what the app is, the problem it solves, the platform it runs on, how the front end and back end work, its features, and its screen design.

---

### I. Project Description
- **A. Overview**
  1. TipTracker is an Android app that lets restaurant servers and bartenders log each shift and the tips they earn.
  2. Users record hours worked, cash tips, credit card tips, and tip-outs, and the app totals them automatically.
- **B. Purpose**
  1. Give tipped workers one simple place to track their real income.
  2. Replace notebooks, notes apps, and guesswork with organized records.
- **C. Target Users**
  1. Servers, bartenders, bussers, and other tipped restaurant staff.
  2. Workers who want to budget, check their pay, or prepare for taxes.

### II. Problem Addressing
- **A. The Problem**
  1. Tipped income changes every shift, so it is hard to know what you really earn.
  2. Cash tips are easy to forget and are often never written down.
  3. Tip-outs to bussers, bartenders, and the kitchen lower take-home pay but are rarely tracked.
  4. Without records, budgeting and reporting tips at tax time are difficult.
- **B. The Solution**
  1. Fast shift entry right after clocking out, in under a minute.
  2. Automatic totals: net tips, total earnings, and effective hourly rate.
  3. Weekly and monthly summaries that show trends.
- **C. Value Provided**
  1. Clear picture of income for budgeting.
  2. An accurate record for tax reporting.
  3. Insight into which shifts and days earn the most.

### III. Platform
- **A. Operating System**
  1. Android (minimum SDK: API 24 / Android 7.0 — adjust to match the project).
- **B. Development Tools**
  1. Language: Java
  2. IDE: Android Studio
  3. Testing: Android Emulator (Pixel device profile) and physical device
  4. Version Control: Git and GitHub
- **C. Devices**
  1. Android phones (primary)
  2. Android tablets (supported layout)

### IV. Front-End / Back-End Support
- **A. Front End (User Interface)**
  1. Built with XML layouts and four Java Activities: MainActivity (dashboard), AddShiftActivity, HistoryActivity, and SummaryActivity.
  2. Material Design components (buttons, cards, text fields, toggle buttons).
  3. RecyclerView with a custom ShiftAdapter to display the list of past shifts.
- **B. Back End (Data and Logic)**
  1. Local database: SQLite, managed by a ShiftDbHelper class (Android's built-in SQLiteOpenHelper) that handles create, read, update, and delete.
  2. Java classes handle calculations: Shift (net tips, total, hourly rate) and ShiftSummary (weekly, monthly, and all-time totals).
  3. SharedPreferences saves the weekly goal and remembers the last job and hourly wage entered.
  4. CsvExporter class writes shift data to a CSV file through Android's "Save as" screen (Storage Access Framework), so no storage permissions are needed.
  5. Data stays on the device, so no internet connection is required.
- **C. Data Model (Shift record)**
  1. Date, job/restaurant, and shift type (lunch, dinner, double, brunch, other)
  2. Hours worked and hourly wage
  3. Gross sales and net sales
  4. Cash tips and credit card tips
  5. Tip-out amount
  6. Notes (section, events, slow/busy)
- **D. Future Back-End Options**
  1. Cloud backup (for example, Firebase) so data is not lost if the phone is replaced.

### V. Functionality
- **A. Core Features**
  1. **Add Shift:** enter the date, job, shift type, hours, wage, gross and net sales, cash tips, card tips, tip-out, and notes.
  2. **Shift History:** scrollable list of all logged shifts.
  3. **Edit / Delete Shift:** tap any shift to fix mistakes or remove it.
  4. **Automatic Calculations:**
     - a. Net tips = cash tips + card tips − tip-out
     - b. Total earnings = (hours × wage) + net tips
     - c. Effective hourly rate = total earnings ÷ hours
     - d. Tip % = (cash tips + card tips) ÷ net sales × 100 (uses gross sales if net sales is blank)
- **B. Tracking Features**
  1. **Weekly Goal:** set an earnings goal; the home screen shows a progress bar and how much is left.
  2. **Multiple Jobs:** tag each shift with a job; the app suggests jobs already used, and the Summary screen can filter by job.
  3. **Summary:** week, month, and all-time totals, gross and net sales, average tip %, averages per shift and per hour, and best-earning day.
  4. **Live Preview:** shows total, net tips, hourly rate, and tip % while entering a shift.
- **C. Convenience Features**
  1. **Search:** find shifts by month, day, date, job, shift type, or notes.
  2. **Export to CSV:** a small download button on the History screen saves shifts to a spreadsheet file for taxes or records.
  3. **Dark Mode:** colors switch automatically with the phone's dark mode setting.

### VI. Design (Wireframes)
- **A. Design Goals**
  1. Simple and fast. A server should be able to log a shift with tired hands at the end of the night.
  2. Large buttons, clear numbers, and few screens.
  3. Emerald green and gold color scheme (money colors), rounded cards, icons on buttons, and a custom coin app icon.
- **B. Screens**
  1. **Home / Dashboard:** greeting, this week's earnings, weekly goal progress bar, quick stats (per hour, tip %, net tips), last shift, and buttons.
  2. **Add / Edit Shift:** form grouped into Shift info, Sales, and Tips cards, with shift-type chips, a job dropdown, and a live preview.
  3. **Shift History:** search bar, export button, and shift cards showing the date, job, hours, total, and tip % badge.
  4. **Summary:** Week / Month / All toggle, job filter, total earned, and detailed stats.
- **C. Wireframe Sketches**

```
 ┌──────────────────────┐   ┌──────────────────────┐
 │   TipTracker          │   │  < Add Shift         │
 │──────────────────────│   │──────────────────────│
 │  This Week           │   │ Date      [11/30/26] │
 │  $642.50             │   │ Shift     [Dinner ▼] │
 │  Avg $24.71 / hr     │   │ Hours     [ 6.5    ] │
 │──────────────────────│   │ Wage      [ 4.25   ] │
 │  Last Shift          │   │ Cash Tips [ 85.00  ] │
 │  Sat · Dinner $168   │   │ Card Tips [ 112.00 ] │
 │                      │   │ Tip-Out   [ 22.00  ] │
 │   [ + ADD SHIFT ]    │   │ Notes     [        ] │
 │──────────────────────│   │                      │
 │ Home History Summary │   │      [  SAVE  ]      │
 └──────────────────────┘   └──────────────────────┘
      Home / Dashboard            Add / Edit Shift

 ┌──────────────────────┐   ┌──────────────────────┐
 │  Shift History       │   │  Summary             │
 │──────────────────────│   │──────────────────────│
 │ ┌──────────────────┐ │   │  [ Week ] [ Month ]  │
 │ │ Sat 11/28 Dinner │ │   │                      │
 │ │ 6.5 hrs   $168   │ │   │ Total     $642.50    │
 │ └──────────────────┘ │   │ Shifts    5          │
 │ ┌──────────────────┐ │   │ Hours     26.0       │
 │ │ Fri 11/27 Double │ │   │ Avg/Shift $128.50    │
 │ │ 10 hrs    $241   │ │   │ Avg/Hour  $24.71     │
 │ └──────────────────┘ │   │ Best Day  Saturday   │
 │          ...         │   │                      │
 │──────────────────────│   │──────────────────────│
 │ Home History Summary │   │ Home History Summary │
 └──────────────────────┘   └──────────────────────┘
       Shift History                 Summary
```

### VII. Development Timeline & Changelog
- **A. Milestones**
  1. Original project idea (mobile game) selected — *early term*
  2. Project changed from a game to TipTracker, a shift and tip tracker for servers — *October 2026*
  3. Outline report and wireframes completed — *December 2026*
  4. Core features coded in Java (Add Shift, History, calculations) — *December 2026*
  5. Testing in the Android Emulator and final submission — *December 2026*
- **B. Version Changelog**

| Status | Version | Date | Changes |
|---|---|---|---|
| Previous | v0.1 | Oct 2026 | Project changed from a mobile game to TipTracker; app concept and target users defined. |
| Previous | v0.2 | Dec 2026 | Outline report, data model, and wireframes added to the README and Wiki. |
| Previous | v1.0 | Dec 2026 | Core app built in Java: Add/Edit Shift, Shift History, Summary screen, and SQLite database; tested in the Android Emulator. |
| **Current** | **v1.1** | **Dec 2026** | **New look; gross/net sales; tip %; weekly goal; multiple jobs; history search; CSV export.** |
| Future | v1.2 | Planned | Earnings charts on the Summary screen; reminder to log a shift; browser demo link (Appetize) in the README. |
| Future | v2.0 | Planned | Cloud backup so data is not lost when changing phones; manual dark mode switch. |

### VIII. Changes in This Update (v1.0 → v1.1)
- **A. Design Changes**
  1. Replaced the default look with an emerald green and gold color theme.
  2. Added rounded cards, a gradient header, and icons on buttons.
  3. Added a custom app icon (gold coin with a dollar sign).
  4. Added automatic dark mode that follows the phone's setting.
  5. Redesigned the Add Shift form into Shift info, Sales, and Tips sections with tap-to-select shift type chips.
- **B. New Features**
  1. **Gross and net sales** fields on each shift.
  2. **Tip percentage** for each shift and an average tip % on the Home and Summary screens.
  3. **Weekly goal** with a progress bar on the Home screen.
  4. **Multiple jobs**: a job field with suggestions, and a job filter on the Summary screen.
  5. **Search** on the Shift History screen (month, day, job, shift type, notes).
  6. **Export to CSV** button on the Shift History screen.
- **C. Technical Changes**
  1. Database upgraded from version 1 to version 2 (new job, gross sales, and net sales columns) without deleting existing shifts.
  2. Added the CsvExporter class and new helper methods for tip %, goals, and search.
  3. Updated the Shift, ShiftSummary, ShiftDbHelper, and ShiftAdapter classes and all screen layouts.

### IX. How to Run the App
1. Clone this repository: `git clone https://github.com/NatKhaos/Tip.Tracker.git`
2. Open the project folder in Android Studio.
3. Let Gradle sync finish.
4. Select an emulator (for example, Pixel 7, API 34) or connect an Android phone.
5. Click **Run ▶**.

### X. References
- Android Developers. (n.d.). *Save data using SQLite.* https://developer.android.com/training/data-storage/sqlite
- Android Developers. (n.d.). *Material Design for Android.* https://developer.android.com/develop/ui/views/theming/look-and-feel
- GitHub. (n.d.). *Hello World.* https://docs.github.com/en/get-started/start-your-journey/hello-world
