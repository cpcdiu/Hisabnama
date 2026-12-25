# Hisabnama (Android App)

**Package**: `com.khata.ledger`  
**Language**: Java 11 / Android SDK 36 (Min SDK 24)  
**Architecture**: Android Material3, Single-Activity / Multi-Fragment, Standalone Adapters with ViewHolders, Models with getters & setters, Retrofit 2, Firebase Auth & Firestore, WorkManager.

Hisabnama is a complete daily accounts, business ledger, customer order, stock tracking, personal expense manager, price prediction, and weather forecast Android application. It connects with Firebase Firestore and shares the same database structure with its web application counterpart.

---

## Table of Contents
1. [App Structure & Architecture](#app-structure--architecture)
2. [Core App Features & Functions](#core-app-features--functions)
3. [Business & Accounting Logics](#business--accounting-logics)
4. [Firestore Data & Sync Model](#firestore-data--sync-model)
5. [Firestore Security Rules](#firestore-security-rules)
6. [Setup & Build Instructions](#setup--build-instructions)

---

## App Structure & Architecture

```
app/src/main/java/com/khata/ledger/
├── Activities
│   ├── LoginActivity.java         # Email/Password & Google Sign-In with password reset
│   ├── MainActivity.java          # Primary entry activity managing navigation tabs
│   ├── EntryActivity.java         # Add/Edit customer credit & debit ledger entries
│   ├── OrderEntryActivity.java    # Add/Edit customer orders
│   ├── StockEntryActivity.java    # Add/Edit commodity buy/sell stock records
│   ├── ExpenseEntryActivity.java  # Add/Edit personal income and expense records
│   ├── PredictionActivity.java   # Commodity price prediction dashboard & charts
│   ├── WeatherActivity.java      # Live weather & 7-day forecast for 64 Bangladesh districts
│   ├── ReportActivity.java       # Personal expense month-end breakdown & chart reports
│   └── AdminActivity.java        # Price history CSV bulk import & single-point entry
├── Fragments
│   ├── HomeFragment.java         # Dashboard card navigation (Business, Orders, Personal, Weather)
│   ├── LedgerFragment.java       # Customer business ledger view, filtering, statements & CSV export
│   ├── OrdersFragment.java       # Customer order management & ledger conversion
│   ├── StockFragment.java        # Stock buy/sell log, seasonal averages & trade signals
│   ├── PersonalFragment.java     # Personal expenses view, search & category breakdown
│   └── ProfileFragment.java      # User account info, admin access link & CSV exports
├── Adapters
│   ├── LedgerAdapter.java        # RecyclerView adapter for ledger transactions
│   ├── OrderAdapter.java         # RecyclerView adapter for customer orders
│   ├── StockAdapter.java         # RecyclerView adapter for stock inventory
│   └── ExpenseAdapter.java       # RecyclerView adapter for personal expenses
├── Models
│   ├── Ledger.java               # Customer transaction model (id, date, party, phone, commodity, qty, unit, rate, amount, type, note)
│   ├── Order.java                # Customer order model (id, date, party, phone, commodity, qty, unit, amount, status, note)
│   ├── Stock.java                # Stock inventory model (id, date, commodity, buyPrice, sellPrice, quantity, note)
│   ├── Expense.java              # Personal ledger model (id, date, category, type, amount, note)
│   ├── PricePoint.java           # Price observation model (date, price, weather)
│   ├── Weather.java              # Weather observation model (temp, feelsLike, humidity, rain, wind, code)
│   ├── ForecastDay.java          # 7-day weather forecast model
│   └── Place.java                # Geocoding search place result model
├── Services & Workers
│   ├── DataStore.java            # Centralized Firestore data manager & debounced cloud synchronization
│   ├── OverdueWorker.java        # WorkManager 24-hour periodic background worker for overdue notifications
│   ├── OverdueNotificationReceiver.java # BroadcastReceiver triggering overdue customer notifications
│   ├── ApiClient.java            # Retrofit HTTP client configuration for Open-Meteo REST API
│   ├── ApiService.java           # Retrofit endpoint interfaces (geocoding and weather forecast)
│   ├── Cb.java                   # Async callback interface used by DataStore
│   ├── Predictor.java            # Price prediction mathematical algorithm
│   ├── ShareUtil.java            # PDF statement & receipt generator & image sharing
│   ├── CsvExportUtil.java        # Local CSV file exporter for ledger, orders, stock, and expenses
│   ├── ReminderUtil.java         # SMS, Dial, and WhatsApp payment & order contact utilities
│   └── Util.java                 # General helpers (balance calculation, FIFO overdue, date formatting, UI binders)
└── Custom Views
    ├── ExpenseChartView.java     # Bar chart visualization for expense category breakdowns
    └── PriceChartView.java       # Line graph visualization for commodity price trends
```

---

## Core App Features & Functions

### 1. Business Ledger (`LedgerFragment`, `EntryActivity`, `LedgerAdapter`)
- **Credit vs Debit Entries**: Supports recording money received (**Credit**) or goods taken on credit (**Debit**).
- **Party Filtering & Search**: Instant filtering by party name, commodity, or notes.
- **Statement Summaries**: Displays total credit, total debit, and net customer balance labeled as **Due** (when debit > credit) or **Advance** (when credit > debit).
- **PDF Statements**: Generates multi-page PDF statements with chronological entry sorting, repeating table headers, and page numbers.
- **Payment Reminders**: Enables sending due payment reminders via SMS or WhatsApp with pre-filled party contact numbers.
- **CSV Export**: Exports ledger data locally to a structured `.csv` file.

### 2. Customer Orders (`OrdersFragment`, `OrderEntryActivity`, `OrderAdapter`)
- **Order Tracking**: Manages customer orders across status stages: *Order Received*, *Processing*, *Order Delivered*, and *Cancelled*.
- **Order Notifications**: Contacts customers via Call, SMS, or WhatsApp with order-specific status messages without incorrectly labeling order totals as due balances.
- **Ledger Conversion**: Converts delivered orders into Business Ledger Debit entries with a single tap.

### 3. Stock & Price Tracking (`StockFragment`, `StockEntryActivity`, `StockAdapter`)
- **Buy / Sell Inventory**: Records commodity buy prices, sell prices, and quantities.
- **Profit / Loss Realization**: Automatically calculates realized profit or loss per stock item.
- **Seasonal Analysis**: Displays monthly average buy prices for selected commodities across historical data.
- **Trade Signals**: Compares today's market price against seasonal averages to provide trade recommendations (*Good time to buy*, *Good time to sell*, or *Normal price*).

### 4. Personal Ledger (`PersonalFragment`, `ExpenseEntryActivity`, `ExpenseAdapter`, `ReportActivity`)
- **Income & Expense Tracking**: Automatically categorizes personal transactions (e.g. Salary, Rent, Transport, Groceries, Utility).
- **Monthly Category Reports**: Generates category breakdown charts (`ExpenseChartView`) and monthly net income/expense reports.

### 5. Price Prediction (`PredictionActivity`, `Predictor`, `PriceChartView`)
- **Trend & Seasonal Analysis**: Calculates commodity price predictions using a statistical formula combining 5-point recent trade trends (40% weight) and seasonal month-over-month averages (60% weight).
- **Interactive Price Graphs**: Renders smooth line charts (`PriceChartView`) showing price history over time.

### 6. Live Weather (`WeatherActivity`, `ApiClient`, `ApiService`)
- **64 Bangladesh Districts**: Includes all 64 districts of Bangladesh with mapped latitude/longitude coordinates for instant weather lookup.
- **Open-Meteo Integration**: Displays current temperature, feels-like temperature, humidity, precipitation, wind speed, and a 7-day forecast.
- **Smart Recommendations**: Warns business owners of incoming rain (to protect stock) or excessive heat.

### 7. Admin Panel (`AdminActivity`)
- **Bulk CSV Price History Import**: Enables admins to import historical commodity prices via CSV files.
- **Manual Price Point Addition**: Allows single price observation entries for specific dates and weather conditions.

---

## Business & Accounting Logics

### 1. Accounting Balance Due Logic
- **Debit** = Customer took goods on credit (money owed to shop).
- **Credit** = Customer paid cash (money received by shop).
- **Formula**: `balanceDue = totalDebit - totalCredit` (implemented in `Util.getPartyBalanceDue`).
- **Labeling Rule**:
  - `balanceDue > 0` -> Displayed as **Due: ৳ X** (Customer owes shop).
  - `balanceDue < 0` -> Displayed as **Advance: ৳ X** (Customer overpaid / advance deposit).
  - `balanceDue == 0` -> Displayed as **Due: ৳ 0.00**.

### 2. FIFO (First-In, First-Out) Overdue Calculation
To determine if a customer has overdue payments (>30 days), payments are allocated against the oldest debits first (`Util.getPartyOverdueDays`):
1. Collect all transaction entries for a party sorted chronologically (oldest first).
2. Sum all credit payments made by the customer (`totalCredit`).
3. Iterate through debit entries chronologically:
   - If `totalCredit >= debitAmount`, the debit is fully settled (`totalCredit -= debitAmount`).
   - If `totalCredit < debitAmount`, this debit is the **oldest unpaid debit**.
4. Calculate days since the oldest unpaid debit (`Util.daysSince`). If `balanceDue > 0` and `daysUnpaid >= 30`, the customer is flagged as overdue.

### 3. Background Overdue WorkManager Worker
- `OverdueWorker.java` extends `Worker` and is scheduled via `WorkManager.enqueueUniquePeriodicWork` to run every 24 hours.
- **Self-Loading & Security**: The worker checks `FirebaseAuth.getInstance().getCurrentUser()`. If signed out, it immediately succeeds without running. If signed in, it loads user data from Firestore and triggers `OverdueNotificationReceiver` to send system notifications even when the app is closed.

---

## Firestore Data & Sync Model

- **Document Path**: `users/{uid}/data/app`
- **Fields**: `entries[]`, `stockEntries[]`, `expenseEntries[]`, `orderEntries[]`, `partyContacts`, `shopName`, `updatedAt`.
- **Merge Options**: All write calls use `docRef().set(m, SetOptions.merge())`. This ensures fields that the mobile app does not modify (such as web app data fields) are never erased during saves.
- **Debounced Save**: `DataStore.save()` uses a 600ms Handler delay (`pushRun`) to debounce rapid user edits before pushing to the cloud.

---

## Firestore Security Rules

The repository contains `firestore.rules` for deployment to Firebase Console:

```rules
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {

    function isSignedIn() {
      return request.auth != null;
    }

    function isOwner(userId) {
      return isSignedIn() && request.auth.uid == userId;
    }

    function isAdmin() {
      return isSignedIn() && exists(/databases/$(database)/documents/admins/$(request.auth.uid));
    }

    // 1. Users access only their own data under users/{userId}
    match /users/{userId}/{document=**} {
      allow read, write: if isOwner(userId);
    }

    // 2. priceHistory: signed-in users can read, only admins can write
    match /priceHistory/{slug} {
      allow read: if isSignedIn();
      allow write: if isAdmin();
    }

    // 3. admins: users can check (get) only their own document; no client can write
    match /admins/{userId} {
      allow read: if isOwner(userId);
      allow write: if false;
    }
  }
}
```

---

## Setup & Build Instructions

1. Open this repository in Android Studio.
2. Ensure `google-services.json` is placed inside the `app/` folder.
3. Run unit tests via terminal:
   ```powershell
   ./gradlew :app:testDebugUnitTest
   ```
4. Build debug APK:
   ```powershell
   ./gradlew :app:assembleDebug
   ```
