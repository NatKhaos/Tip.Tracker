# TipTracker — Server Shift & Tip Tracker

**Course:** Mobile App Development
**Developer:** Natasha Merangoli Pounds
**Language / Platform:** Java · Android (Android Studio)
**Repository:** https://github.com/NatKhaos/Tip.Tracker
**Wiki:** https://github.com/NatKhaos/Tip.Tracker/wiki


---

## Outline Report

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
  3. SharedPreferences remembers the last hourly wage entered.
  4. Data stays on the device, so no internet connection is required.
- **C. Data Model (Shift record)**
  1. Date and shift type (lunch, dinner, double)
  2. Start time, end time, hours worked
  3. Hourly wage
  4. Cash tips and credit card tips
  5. Tip-out amount
  6. Notes (section, events, slow/busy)
- **D. Future Back-End Options**
  1. Cloud backup (for example, Firebase) so data is not lost if the phone is replaced.

### V. Functionality
- **A. Core Features**
  1. **Add Shift:** enter the date, hours, wage, cash tips, card tips, and tip-out.
  2. **Shift History:** scrollable list of all logged shifts.
  3. **Edit / Delete Shift:** fix mistakes or remove entries.
  4. **Automatic Calculations:**
     - a. Net tips = cash tips + card tips − tip-out
     - b. Total earnings = (hours × wage) + net tips
     - c. Effective hourly rate = total earnings ÷ hours
- **B. Summary Features**
  1. Week, month, and all-time totals.
  2. Average earnings per shift and per hour, and best-earning day.
  3. Live preview of net tips and total while entering a shift.
- **C. Additional Features (Stretch Goals)**
  1. Export shift history to a CSV file for taxes or spreadsheets.
  2. Reminder to log a shift after it ends.

### VI. Design (Wireframes)
- **A. Design Goals**
  1. Simple and fast. A server should be able to log a shift with tired hands at the end of the night.
  2. Large buttons, clear numbers, and few screens.
- **B. Screens**
  1. **Home / Dashboard:** this week's earnings, the effective hourly rate, and an "Add Shift" button.
  2. **Add / Edit Shift:** a form with fields for each part of the shift record and a Save button.
  3. **Shift History:** a list of shift cards showing the date, hours, and total earned.
  4. **Summary:** weekly and monthly totals and averages.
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
- **B. Changelog Highlights**
  - **v0.1** — Project changed from a game to TipTracker; app concept and target users defined.
  - **v0.2** — Outline report, data model, and wireframes added to the README and Wiki.
  - **v1.0** — *[to be added when the code is finished: core features working in the emulator]*

### VIII. How to Run the App
1. Clone this repository: 
2. Open the project folder in Android Studio.
3. Let Gradle sync finish.
4. Select an emulator (for example, Pixel 7, API 34) or connect an Android phone.
5. Click **Run ▶**.

### IX. References
- Android Developers. (n.d.). *Save data using SQLite.* https://developer.android.com/training/data-storage/sqlite
- Android Developers. (n.d.). *Material Design for Android.* https://developer.android.com/develop/ui/views/theming/look-and-feel
- GitHub. (n.d.). *Hello World.* https://docs.github.com/en/get-started/start-your-journey/hello-world
