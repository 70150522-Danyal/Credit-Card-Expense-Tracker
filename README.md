# Credit Card Expense Tracker

An Android app, written in Java, that tracks spending on one credit card shared by several people. It records who spent what and who paid back what, and works out what each person owes before the bank due date on the 9th of each month.

Mobile Application Development (CS02310) lab project, Section W, The University of Lahore, Fall 2026.

## Group members

| Name | SAP ID |
| --- | --- |
| Danyal Amin | 70150522 |
| Fakiha Nadeem | 70150132 |
| Hafsa Rahman | 70150078 |
| Mohammad Hassan Nour | 70151880 |

## Project status

| Milestone | Tag | Contents |
| --- | --- | --- |
| Task 1: UI and layouts | `task-1` | Every screen built as XML layouts, with menus, strings, colours (light and dark), dimensions, icons, Activity shells and manifest entries |
| Task 2: Java linking | | Activities linked to their views with `findViewById`, navigation with Intents, RecyclerView adapters, dialogs, date picker, screenshot picker and input validation, all running on in-memory sample data |
| Task 3: Logic | | Room database (entities, DAOs, repository), ViewModels with LiveData, SharedPreferences for the chosen user, due date rules, international fees, oldest-first payment matching, PIN hashing and permission checks |
| Task 4: Testing and finalization | | JUnit tests for the rules, Room and Espresso instrumented tests, change own name, app icon, README |

## Features

- First launch setup: the card holder enters their name, the card name and an admin PIN
- "Who are you?" screen; picking the admin asks for the PIN
- Every user's tab can be viewed by anyone. Other people's tabs are read only
- Summary card with what is due by the next 9th, what is overdue, and total outstanding (or credit)
- Expenses grouped by due date with Paid, Partial or Unpaid status, and a detail sheet with the fee breakdown
- Mark paid on your own expense, or record a lump sum payment with an optional screenshot
- Admin area (PIN): add, edit and delete expenses, add, rename and remove users, change fee rates, card name and PIN
- Foreign currency expenses use a fixed exchange rate and add FTF, FED, advance tax and IT sales tax automatically

## Business rules

- Cut-off is the 21st in 31-day months and the 20th in all other months. Expenses on or before the cut-off are due on the 9th of the next month, later ones on the 9th of the month after
- International fees (defaults, editable): FTF 4% of the base, FED 16% of the FTF, advance tax 0.5% of the base, IT sales tax 5% of the base for IT/digital services. Each part is rounded to 2 decimals (half up)
- Payments linked to an expense pay that expense first. Other payments are applied to the oldest due expense first. Anything extra is credit
- All money is calculated with `BigDecimal` and stored in paisa

## Required tools

- Android Studio (a version that supports Android Gradle Plugin 9.4.1)
- Android SDK Platform 37 (compile and target SDK 37, minimum SDK 24)
- An emulator or Android device running Android 7.0 (API 24) or newer. We test on the Medium Phone emulator, API 37.2
- JDK: Gradle provisions the JDK 25 daemon toolchain automatically on first sync, so no manual JDK setup is needed

## Setup and run

1. Clone the repository:
   `git clone https://github.com/70150522-Danyal/Credit-Card-Expense-Tracker.git`
2. In Android Studio choose **File > Open** and select the cloned folder.
3. Let Gradle sync finish. Android Studio creates `local.properties` with your SDK path automatically.
4. If prompted, install **Android SDK Platform 37** from the SDK Manager.
5. Create or start an emulator in **Device Manager**.
6. Select the `app` run configuration and press **Run**.

To check out exactly what was submitted for Task 1, run `git checkout task-1`.

## Demo data

- On a fresh install, tap **Use demo data instead** on the Setup screen. It creates the card "HBL Visa Gold", the admin Ali (PIN `1234`) and three members with sample expenses and payments
- On an install that already has members, open **Admin > Settings > Add demo data**. It adds sample expenses and payments for the members you already have and does not change anything you entered
- Dates are based on today's date, so there is always a mix of overdue, due soon and next month expenses, plus partial payments, a fully paid expense and a member in credit

## Running the tests

- Unit tests (due dates, fees, payment matching, summary figures, PIN hashing): right click `app/src/test` and choose **Run Tests**, or run `gradlew test`
- Instrumented tests (Room database and Espresso UI tests): start an emulator, then right click `app/src/androidTest` and choose **Run Tests**, or run `gradlew connectedAndroidTest`. These tests clear the app's data

## Database configuration

No database setup is needed. The app runs fully offline on one device using Room (SQLite). The database `cc_tracker.db` is created automatically in the app's private storage, so there is no server, account or connection string. Payment screenshots are copied into the app's own storage. The PIN is stored as a salted SHA-256 hash.

## Project structure

| Path | Contents |
| --- | --- |
| `app/src/main/java/com/example/creditcardexpensetracker/` | `MainActivity`, which decides which screen to open |
| `.../ui/` | Activities, the PIN dialog and the expense detail bottom sheet |
| `.../ui/adapters/` | RecyclerView adapters |
| `.../ui/viewmodel/` | ViewModels |
| `.../data/` | Room entities, DAOs, database and repository |
| `.../logic/` | Due dates, fees, payment matching, summary figures, money and PIN helpers |
| `.../util/` | Session, intent extras, formatting and insets helpers |
| `app/src/test/` | JUnit tests |
| `app/src/androidTest/` | Room and Espresso tests |
| `app/src/main/res/layout/` | Screen, list row, dialog and bottom sheet layouts |
| `app/src/main/res/menu/` | Toolbar and item menus |
| `app/src/main/res/values/`, `values-night/` | Strings, colours, dimensions and themes for light and dark mode |
| `app/src/main/res/drawable/` | Vector icons and shape backgrounds |

## Known limitations

- Data is stored on one phone only, it is not shared between devices
- Exchange rates are typed in by the admin, there is no live rate
- The Espresso tests use short waits for background database work, so they can be slow on a slow emulator
