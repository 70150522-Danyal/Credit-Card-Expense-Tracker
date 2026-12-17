# Credit Card Expense Tracker

An Android app, written in Java, that tracks spending on one credit card shared by several people. It records who spent what and who paid back what, adds international fees automatically, and works out what each person owes before the bank due date on the 9th of each month.

Mobile Application Development (CS02310) semester project, Section 7W, BS Software Engineering, The University of Lahore, Fall 2026. Instructor: Sir Abdul Hanan.

## Team (Group MadRats)

| Name | SAP ID |
| --- | --- |
| Danyal Amin (Group Leader) | 70150522 |
| Fakiha Nadeem | 70150132 |
| Hafsa Rahman | 70150078 |
| Mohammad Hassan Nour | 70151880 |

## Main features

- Animated splash screen and a custom launcher icon
- Sign up, log in and log out with Firebase Authentication (email and password), with input validation
- Home screen with a Bottom Navigation bar and four fragments: Home, Expenses, Notices and Profile
- Expense list in a RecyclerView of CardViews with live search and sorting (newest, oldest, highest amount)
- Full CRUD on expenses in a Room (SQLite) database: add, view details, edit, and delete after an AlertDialog
- Due dates from the bank cut-off rule and automatic international fees (FTF, FED, advance tax, IT sales tax) with `BigDecimal`
- Member tabs with what is due, overdue and paid, and a Record Payment screen with an optional receipt image
- Admin area protected by a hashed PIN: members, expenses, card name and fee rates
- Notice board in Cloud Firestore with live updates (`addSnapshotListener`), search, add, edit and delete
- Profile stored in Firestore (view, edit, delete account) with an online avatar loaded by Glide
- Activity log in the Firebase Realtime Database, shown live on the Home screen
- Settings saved in SharedPreferences: dark mode, due date reminder, remember my email

## Lab coverage

| Lab | Topic | Where it is used |
| --- | --- | --- |
| Lab 1 & 2 | Java OOP | Model classes with constructors, getters and setters (`model/UserProfile`, `model/Notice`, `model/ActivityLog`, Room entities); `ArrayList` and `HashMap` in adapters and the repository; `try-catch` around Firebase and parsing code |
| Lab 3 | First Android app | XML layouts with TextView, EditText and Button; `findViewById`, `setOnClickListener` and Toast on every screen |
| Lab 4 | ImageView, Intent, lifecycle, wave UI | Local images and online images with Glide (`DashboardFragment`, `ProfileFragment`); Intent navigation with back; `onResume` refreshes the dashboard and expense details; wave background (`bg_wave.xml`) on Splash, Login and Sign Up |
| Lab 5 | Splash, app icon, SignUp and SignIn | `SplashActivity` with animations (`res/anim`); custom `ic_launcher`; `SignUpActivity` and `LoginActivity` with validation; `putExtra` / `getStringExtra` for the user's name and email |
| Lab 6 | Bottom Navigation and Fragments | `HomeActivity` with `BottomNavigationView`, vector icons and four fragments loaded through the `FragmentManager` |
| Lab 7 | RecyclerView and ScrollView | `ExpenseCardAdapter`, `NoticeAdapter` and others with ViewHolders and CardView items; ScrollView on forms and `ExpenseDetailActivity` |
| Lab 8 | Intent data and SharedPreferences | Expense id and member name passed to `ExpenseDetailActivity` and the edit screen; `AppSession` keeps the session and settings in SharedPreferences |
| Lab 9 | Firebase Realtime Database | `google-services.json`, Gradle plugin and INTERNET permission; `FirebaseHelper.logActivity` writes the activity log, shown live on Home |
| Lab 10 | Firestore integration | Notice title and message from EditText fields saved to Firestore and shown live with `addSnapshotListener` |
| Lab 11 | Firebase Authentication | Register and login with email and password, auth state check in `SplashActivity`, logout, profile stored in `users/{uid}` |
| Lab 12 | Firestore CRUD | Create, read, update and delete on notices and profiles; AlertDialog before delete; `orderBy` query and search filter |

## Tools and database

- Android Studio, Java 11, XML layouts, Material Components 3, Gradle (AGP 9.4.1)
- MVVM: ViewModel, LiveData, Repository
- Room (SQLite) for the main data, SharedPreferences for the session and settings
- Firebase Authentication, Cloud Firestore and Firebase Realtime Database
- Glide for online images, JUnit and Espresso for tests

## Screenshots

| Splash | Login | Home | Expenses |
| --- | --- | --- | --- |
| ![Splash](docs/screenshots/01_splash.png) | ![Login](docs/screenshots/02_login.png) | ![Home](docs/screenshots/05_home.png) | ![Expenses](docs/screenshots/06_expenses.png) |

| Expense details | Add expense | Notices | Profile |
| --- | --- | --- | --- |
| ![Details](docs/screenshots/10_expense_detail.png) | ![Add](docs/screenshots/09_add_expense.png) | ![Notices](docs/screenshots/13_notices.png) | ![Profile](docs/screenshots/15_profile.png) |

## Business rules

- Cut-off is the 21st in 31-day months and the 20th in all other months. Expenses on or before the cut-off are due on the 9th of the next month, later ones on the 9th of the month after
- International fees (defaults, editable): FTF 4% of the base, FED 16% of the FTF, advance tax 0.5% of the base, IT sales tax 5% of the base for IT/digital services. Each part is rounded to 2 decimals (half up)
- Payments linked to an expense pay that expense first. Other payments are applied to the oldest due expense first. Anything extra is credit
- All money is calculated with `BigDecimal` and stored in paisa

## Steps to run the app

1. Install Android Studio (a version that supports Android Gradle Plugin 9.4.1) and Android SDK Platform 37.
2. Clone the repository:
   `git clone https://github.com/70150522-Danyal/CS02310-CreditCardExpenseTracker-7W.git`
3. In Android Studio choose **File > Open** and select the cloned folder. Let Gradle sync finish.
4. Start an emulator or connect a phone running Android 7.0 (API 24) or newer, with internet access.
5. Select the `app` run configuration and press **Run**.
6. On the Login screen tap **New here? Create an account** and sign up. Then tap **Open member tabs** on Home to set up the card. On the Setup screen, **Use demo data instead** fills the app with sample data (admin PIN `1234`).

The Firebase project is already connected through `app/google-services.json`. To use your own Firebase project instead, replace that file and turn on Email/Password sign-in, Cloud Firestore and the Realtime Database in the Firebase console.

The APK is in `app/build/outputs/apk/debug/app-debug.apk` after **Build > Build APK(s)**.

## Running the tests

- Unit tests (due dates, fees, payment matching, summary figures, PIN hashing): right click `app/src/test` and choose **Run Tests**, or run `gradlew test`
- Instrumented tests (Room database and Espresso UI tests): start an emulator, then right click `app/src/androidTest` and choose **Run Tests**, or run `gradlew connectedAndroidTest`. These tests clear the app's data

## Project structure

| Path | Contents |
| --- | --- |
| `.../ui/` | Activities (Splash, Login, SignUp, Home, ExpenseDetail, AddEditExpense, AddEditNotice, Setup, WhoAreYou, MemberTab, RecordPayment, ReceiptViewer, Admin), PIN dialog, bottom sheet |
| `.../ui/fragments/` | Dashboard, Expenses, Notices and Profile fragments |
| `.../ui/adapters/` | RecyclerView adapters |
| `.../ui/viewmodel/` | ViewModels |
| `.../data/` | Room entities, DAOs, database and repository |
| `.../model/` | Firebase model classes |
| `.../logic/` | Due dates, fees, payment matching, summary figures, money and PIN helpers |
| `.../util/` | Session (SharedPreferences), Firebase helper, intent extras, formatting and insets helpers |
| `app/src/test/`, `app/src/androidTest/` | JUnit, Room and Espresso tests |

## Known limitations

- Expense data is stored on one phone, it is not shared between devices
- Notices, profiles and the activity log need internet
- Exchange rates are typed in by the admin, there is no live rate

Fakiha Nadeem: Notices screen layouts, use case description, testing of login and sign up
