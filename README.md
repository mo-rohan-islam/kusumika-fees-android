# 🏫 Kusumika Mission - School Fees Management App

An Android application for managing school fees for Kusumika Mission. This app provides a simple, offline-first solution for recording fee payments and generating receipts using an Excel file as the data source.

---

## ✨ Features

- 📁 **Load Excel File** - Works with your existing FEES-2025-new.xlsx file
- 🔍 **Quick Student Search** - Search by name or roll number
- 💰 **Fee Entry** - Record payments with automatic calculation
- 🧾 **Receipt Generation** - Digital receipts with screenshot capability
- 📊 **Real-time Balance Updates** - All calculations happen instantly
- 💾 **Excel Integration** - Direct read/write to Excel file
- 🔄 **OneDrive Sync** - Save changes back to OneDrive
- 📴 **Offline-First** - Works without internet connection

---

## 🚀 Getting Started

### Prerequisites

1. **Android Device**
   - Android 7.0 (API 24) or higher
   - Minimum 100 MB free storage

2. **Excel File**
   - Your FEES-2025-new.xlsx file
   - Stored in OneDrive or local storage

### Installation

#### Option A: Using Android Studio (Development)

1. **Clone/Download the Project**
   ```bash
   git clone <repository-url>
   cd KusumikaMissionFees
   ```

2. **Open in Android Studio**
   - Open Android Studio
   - File → Open → Select project folder
   - Wait for Gradle sync to complete

3. **Build and Run**
   - Connect Android device via USB (enable USB debugging)
   - Click Run (▶️) button
   - Select your device

#### Option B: Install APK (Production)

1. **Build APK** (if not already built)
   ```bash
   ./gradlew assembleRelease
   ```
   APK location: `app/build/outputs/apk/release/app-release.apk`

2. **Install on Device**
   - Transfer APK to device
   - Enable "Install from Unknown Sources" in Settings
   - Tap APK file to install

---

## 📖 User Guide

### First Time Setup

1. **Launch App**
   - Open "Kusumika Mission Fees" app

2. **Load Excel File**
   - Tap "Select Excel File"
   - Browse to your FEES-2025-new.xlsx location
   - Select the file
   - Wait for "File loaded successfully" message

### Recording a Fee Payment

#### Step 1: Search Student
- Type student name or roll number in search box
- Tap on the student from search results

#### Step 2: Review Details
- Check student information
- Review current balance and dues
- Note the "Payment Type" (e.g., "Orientation Payment", "January", etc.)

#### Step 3: Enter Amount
- Enter fee amount in ₹ (Rupees)
- Amount can be any value (overpayment is allowed)
- Tap "Record Payment"

#### Step 4: Receipt
- Payment confirmation appears
- Review receipt details
- Tap "Take Screenshot & Print" to capture receipt
- Share or print the screenshot

#### Step 5: Done
- Tap "Done" to return to search
- Excel file is automatically updated

### Syncing to OneDrive

**Automatic Sync:**
- If Excel file is in OneDrive-synced folder on device, changes sync automatically

**Manual Sync:**
- Changes are saved to local copy immediately
- OneDrive app will sync in background

---

## 🔧 Technical Details

### Architecture

```
┌─────────────────────────────────────┐
│         Presentation Layer          │
│  (Jetpack Compose UI Screens)       │
├─────────────────────────────────────┤
│          ViewModel Layer            │
│   (State Management + Logic)        │
├─────────────────────────────────────┤
│         Repository Layer            │
│    (Data Access Abstraction)        │
├─────────────────────────────────────┤
│      Data Layer                     │
│  ┌──────────────┐  ┌─────────────┐ │
│  │ Excel Manager│  │Fee Calculator│ │
│  └──────────────┘  └─────────────┘ │
└─────────────────────────────────────┘
           ↕
    Excel File (XLSX)
```

### Key Components

1. **FeeCalculator** - Replicates all Excel formulas in Kotlin
2. **ExcelFeeManager** - Handles Excel file read/write operations
3. **FeeRepository** - Provides clean API for data operations
4. **FeeViewModel** - Manages app state and coordinates operations
5. **UI Screens** - File Loader, Search, Fee Entry, Receipt

### How Formula Calculation Works

The app **manually calculates** all Excel formula values instead of relying on Apache POI's formula evaluator. This ensures:
- 100% accuracy
- Fast performance
- Compatibility with all Excel formulas

**Calculated Fields:**
- **T-PAY** (Total Paid) = Sum of all payment columns
- **T-DUE** (Total Due) = Total Amount - Total Paid - Concession
- **M-DUE** (Monthly Due) = Monthly Amount - Total Paid - Concession (min 0)
- **T-AM** (Total Amount) = Previous Due + Annual Amount
- **M-AM** (Monthly Amount) = Admission + Worked Months + Previous Due
- **AY** (Annual Amount) = Admission + (Monthly Fee × 12)
- **WM** (Worked Months) = Monthly Fee × Current Month
- **NO** (Current Month) = 1-12 based on today's date

### Data Flow

```
User enters payment
    ↓
Find next empty payment column (H, J, L, N, P...)
    ↓
Write payment amount to Excel
Write payment date (if empty)
    ↓
Calculate all derived values (T-PAY, T-DUE, etc.)
    ↓
Write calculated values to Excel
    ↓
Save Excel file
    ↓
Generate receipt
    ↓
Show receipt to user
```

---

## 🛠️ Development

### Project Structure

```
app/src/main/java/com/kusumika/fees/
├── data/
│   ├── model/          # Data classes
│   ├── excel/          # Excel operations
│   └── repository/     # Data access
├── domain/
│   └── calculator/     # Fee calculation logic
├── ui/
│   ├── screens/        # UI screens
│   ├── theme/          # App theme
│   └── FeeViewModel.kt # Main ViewModel
└── MainActivity.kt     # App entry point
```

### Dependencies

- **Jetpack Compose** - Modern UI toolkit
- **Apache POI** - Excel file manipulation
- **Kotlin Coroutines** - Async operations
- **ViewModel & LiveData** - State management

### Building

```bash
# Debug build
./gradlew assembleDebug

# Release build
./gradlew assembleRelease

# Run tests
./gradlew test
```

---

## 📝 Excel File Requirements

### Required Sheet

- Sheet name: **"Fees Data"**
- Header row: Row 1
- Data starts: Row 2

### Required Columns

| Column | Name | Type | Description |
|--------|------|------|-------------|
| A | Sl. No. | Number | Serial number |
| B | ROLL | Number | Roll number |
| C | STUDENT'S NAME | Text | Student name |
| D | CLASS | Text | Class |
| H-AH | Payment columns | Number | 14 payment amount columns |
| AN | AD-M | Number | Admission amount |
| AQ | 1-M | Number | Monthly fee |
| AJ | P-DUE | Number | Previous due |
| AK | CON | Number | Concession |

### Payment Columns

- **H**: Admission Payment
- **J**: Orientation Payment
- **L**: January
- **N**: February
- **P**: March
- **R**: April
- **T**: May
- **V**: June
- **X**: July
- **Z**: August
- **AB**: September
- **AD**: October
- **AF**: November
- **AH**: December

---

## ❓ Troubleshooting

### Excel file won't load

**Problem:** Error message "Sheet 'Fees Data' not found"

**Solution:**
- Ensure sheet is named exactly "Fees Data" (case-sensitive)
- Check file is .xlsx format (Excel 2007+)
- Try re-saving file in Excel

### Student search returns no results

**Problem:** No students appear when searching

**Solution:**
- Try searching with different query (name or roll number)
- Minimum 2 characters required for search
- Check student names in Excel have data in correct columns (B and C)

### Payment not recording

**Problem:** "All payment columns are filled" error

**Solution:**
- All 14 payment columns (H, J, L, N, P, R, T, V, X, Z, AB, AD, AF, AH) are full
- This student has reached maximum payments
- Contact administrator to add more payment columns in Excel

### Calculations seem wrong

**Problem:** Total Due or Monthly Due doesn't match Excel

**Solution:**
- WM (Worked Months) depends on current month - will differ from Excel if Excel was saved in different month
- This is normal and expected behavior
- Both calculations are correct for their respective time periods

### Can't sync to OneDrive

**Problem:** Changes not appearing in OneDrive

**Solution:**
- Ensure Excel file is in OneDrive-synced folder
- Check OneDrive app is installed and logged in
- Check device has internet connection
- Try manual file copy to OneDrive folder

---

## 🔒 Data Privacy & Security

- **Local Storage**: All data stored locally on device
- **No Cloud Backend**: No external servers involved
- **Excel File Only**: Data exists only in Excel file
- **No Internet Required**: App works fully offline
- **User Control**: You maintain full control of data

---

## 📜 License

This application is developed for Kusumika Mission.

---

## 👥 Support

For issues or questions:
1. Check Troubleshooting section
2. Review User Guide
3. Contact: [Support Contact]

---

## 🎯 Future Enhancements (Planned)

- [ ] Multi-device sync with conflict resolution
- [ ] Bulk payment import
- [ ] SMS receipt delivery
- [ ] Payment history reports
- [ ] Dashboard with analytics
- [ ] Backup/restore functionality
- [ ] Print integration via Bluetooth
- [ ] Parent portal (web interface)

---

## Version

**Version:** 1.0  
**Release Date:** February 2026  
**Minimum Android:** 7.0 (API 24)  
**Target Android:** 14 (API 34)

---

Built with ❤️ for Kusumika Mission
