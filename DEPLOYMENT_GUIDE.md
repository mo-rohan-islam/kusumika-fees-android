# 📱 Kusumika Mission Fees App - Deployment Guide

Complete guide for deploying the app to production.

---

## 🎯 Pre-Deployment Checklist

### 1. Code Review
- [ ] All features tested and working
- [ ] No hardcoded test data
- [ ] Error handling implemented
- [ ] Code commented and documented

### 2. Excel File Preparation
- [ ] FEES-2025-new.xlsx available
- [ ] Sheet named "Fees Data"
- [ ] All required columns present
- [ ] Sample data tested

### 3. Device Requirements
- [ ] Android 7.0+ device available
- [ ] Minimum 100MB free storage
- [ ] OneDrive app installed (if using cloud sync)

---

## 🔨 Building the APK

### Option A: Using Android Studio (Recommended)

1. **Open Project in Android Studio**
   ```
   File → Open → Select KusumikaMissionFees folder
   ```

2. **Generate Signed APK**
   ```
   Build → Generate Signed Bundle / APK → APK
   ```

3. **Create Keystore (First Time Only)**
   - Click "Create new..."
   - Key store path: `kusumika-release-key.jks`
   - Password: [Choose strong password]
   - Alias: `kusumika-fees`
   - Validity: 25 years
   - Fill certificate information

4. **Build Configuration**
   - Select: `release`
   - Signature Versions: ✓ V1 ✓ V2
   - Click "Finish"

5. **Locate APK**
   ```
   app/build/outputs/apk/release/app-release.apk
   ```

### Option B: Using Command Line

1. **Navigate to Project**
   ```bash
   cd KusumikaMissionFees
   ```

2. **Build Release APK**
   ```bash
   ./gradlew assembleRelease
   ```

3. **APK Location**
   ```
   app/build/outputs/apk/release/app-release-unsigned.apk
   ```

4. **Sign APK** (if not auto-signed)
   ```bash
   # Create keystore (first time only)
   keytool -genkey -v -keystore kusumika-release-key.jks \
     -alias kusumika-fees -keyalg RSA -keysize 2048 -validity 10000
   
   # Sign APK
   jarsigner -verbose -sigalg SHA256withRSA -digestalg SHA-256 \
     -keystore kusumika-release-key.jks \
     app/build/outputs/apk/release/app-release-unsigned.apk \
     kusumika-fees
   
   # Align APK
   zipalign -v 4 app-release-unsigned.apk kusumika-mission-fees.apk
   ```

---

## 📦 Installation on Device

### Method 1: Direct Install via USB

1. **Enable Developer Options on Device**
   - Settings → About Phone
   - Tap "Build Number" 7 times
   - Developer Options now enabled

2. **Enable USB Debugging**
   - Settings → Developer Options
   - Enable "USB Debugging"

3. **Connect Device**
   - Connect via USB cable
   - Allow debugging permission

4. **Install via ADB**
   ```bash
   adb install app/build/outputs/apk/release/app-release.apk
   ```

### Method 2: Transfer and Install

1. **Transfer APK to Device**
   - Email to yourself
   - Google Drive
   - USB file transfer
   - OneDrive

2. **Install on Device**
   - Settings → Security → Enable "Unknown Sources"
   - Open File Manager
   - Navigate to APK location
   - Tap APK file
   - Tap "Install"

---

## 🔧 First-Time Configuration

### 1. Place Excel File

**Option A: OneDrive (Recommended)**
1. Upload FEES-2025-new.xlsx to OneDrive
2. Open OneDrive app on device
3. Download file for offline access
4. Note file location (usually `/storage/emulated/0/Android/media/com.microsoft.skydrive/`)

**Option B: Local Storage**
1. Connect device to PC
2. Copy FEES-2025-new.xlsx to Downloads folder
3. Or email file to device and download

### 2. Grant Permissions

When app first opens:
- Grant "Storage" permission (required to read Excel file)
- Grant "Photos and media" permission (for screenshot feature)

### 3. Load Excel File

1. Open app
2. Tap "Select Excel File"
3. Navigate to Excel file location
4. Select FEES-2025-new.xlsx
5. Wait for "File loaded successfully"

### 4. Test with Sample Payment

1. Search for a student
2. Select student
3. Enter small test amount (₹1)
4. Record payment
5. Verify receipt shows correctly
6. Check Excel file manually to confirm payment recorded

---

## 👥 User Training

### Training Session Outline (30 minutes)

**Introduction (5 min)**
- App purpose and benefits
- Overview of features
- Safety of data

**Loading Excel File (5 min)**
- Where to find Excel file
- How to select file
- What "success" looks like

**Recording Payments (10 min)**
- Searching students
- Reviewing balances
- Entering amounts
- Recording payment
- Generating receipt

**Troubleshooting (5 min)**
- Common errors
- What to do if stuck
- When to ask for help

**Practice (5 min)**
- Each person records test payment
- Review their receipt
- Questions and answers

### Quick Reference Card

Print and distribute:

```
┌────────────────────────────────────┐
│  KUSUMIKA MISSION FEES APP         │
│  Quick Reference                   │
├────────────────────────────────────┤
│  1. Open app                       │
│  2. Search student name/roll       │
│  3. Tap student from list          │
│  4. Check balance                  │
│  5. Enter amount in ₹              │
│  6. Tap "Record Payment"           │
│  7. Take screenshot of receipt     │
│  8. Tap "Done"                     │
├────────────────────────────────────┤
│  Problems? Check:                  │
│  □ Excel file loaded?              │
│  □ Spelling correct?               │
│  □ Amount > 0?                     │
│  □ Internet for OneDrive?          │
└────────────────────────────────────┘
```

---

## 🔐 Security Best Practices

### 1. Keystore Management

**CRITICAL:** Keep keystore file safe!

- Store keystore in secure location
- Backup to encrypted storage
- Never share keystore password
- Document keystore location and passwords securely

**Keystore Backup:**
```bash
# Copy keystore to safe location
cp kusumika-release-key.jks ~/backups/kusumika-keystore-2026.jks

# Backup to encrypted USB drive
# Backup to password manager
```

### 2. App Updates

To update app later:
- MUST use same keystore to sign
- Without keystore, users must uninstall and reinstall
- User data will be lost on reinstall

### 3. Excel File Security

- Excel file contains sensitive student data
- Keep file access restricted
- Regular backups to secure location
- OneDrive provides automatic backup

---

## 📊 Monitoring & Maintenance

### Daily Tasks

- [ ] Backup Excel file at end of day
- [ ] Check file synced to OneDrive
- [ ] Verify no errors reported by users

### Weekly Tasks

- [ ] Review payment records for accuracy
- [ ] Check app performance
- [ ] Update documentation if needed

### Monthly Tasks

- [ ] Full Excel file backup
- [ ] Review total collections
- [ ] Plan app improvements

---

## 🐛 Common Issues & Solutions

### Issue 1: File Won't Load

**Symptoms:** Error when selecting Excel file

**Causes:**
- Wrong file format
- Corrupted file
- Missing "Fees Data" sheet

**Solutions:**
1. Verify file is .xlsx
2. Open in Excel, verify "Fees Data" sheet exists
3. Re-save file in Excel
4. Try again

### Issue 2: Student Not Found

**Symptoms:** Search returns empty

**Causes:**
- Spelling error
- Student not in Excel
- Minimum 2 characters required

**Solutions:**
1. Check spelling
2. Try roll number instead
3. Verify student exists in Excel
4. Type at least 2 characters

### Issue 3: Payment Not Recording

**Symptoms:** Error: "All payment columns filled"

**Causes:**
- Student has 14 payments already
- No empty columns

**Solutions:**
1. Check Excel manually
2. Add more payment columns if needed
3. Archive old payments

### Issue 4: Screenshot Not Working

**Symptoms:** Screenshot not saved

**Causes:**
- Storage permission denied
- Storage full

**Solutions:**
1. Check app permissions
2. Free up storage space
3. Try again

---

## 🔄 Update Procedure

### When to Update

- Bug fixes
- New features
- Excel structure changes
- Performance improvements

### Update Steps

1. **Build New APK** (with version bump)
2. **Test Thoroughly** on test device
3. **Backup Current App** settings
4. **Distribute New APK**
5. **Install Over Existing**
   - Users tap new APK
   - App updates in place
   - Data preserved

### Version Numbering

```
Version 1.0 → Initial release
Version 1.1 → Bug fixes
Version 1.2 → Minor features
Version 2.0 → Major changes
```

---

## 📋 Deployment Checklist

### Pre-Installation
- [ ] APK built and signed
- [ ] Tested on test device
- [ ] Excel file prepared
- [ ] OneDrive configured
- [ ] Training materials ready
- [ ] Quick reference cards printed

### Installation Day
- [ ] Devices identified
- [ ] APK transferred to devices
- [ ] Apps installed
- [ ] Permissions granted
- [ ] Excel files loaded
- [ ] Test payments recorded
- [ ] Receipts verified

### Post-Installation
- [ ] Staff trained
- [ ] Documentation distributed
- [ ] Support contact provided
- [ ] Backup schedule established
- [ ] First week check-in scheduled

---

## 📞 Support Plan

### Level 1: User Self-Service
- Quick reference card
- README guide
- Troubleshooting section

### Level 2: On-Site Support
- Designated tech-savvy staff member
- Basic troubleshooting
- Restart/reload procedures

### Level 3: Developer Support
- Complex issues
- App bugs
- Excel structure changes
- Feature requests

---

## 🎉 Go-Live Plan

### Timeline

**Week -2: Preparation**
- Build and test APK
- Prepare Excel file
- Setup OneDrive

**Week -1: Training**
- Install on test device
- Train key staff
- Practice sessions

**Week 1: Pilot**
- Deploy to 1-2 devices
- Record real payments
- Monitor closely
- Collect feedback

**Week 2: Full Deployment**
- Deploy to all devices
- Full staff training
- Parallel run with old system

**Week 3: Stabilization**
- Monitor daily
- Fix issues quickly
- Optimize workflows

**Week 4+: Production**
- Normal operations
- Weekly check-ins
- Continuous improvement

---

## ✅ Success Criteria

App deployment is successful when:

- [ ] All devices have app installed
- [ ] All staff can record payment
- [ ] Receipts generate correctly
- [ ] Excel file updates properly
- [ ] No data loss
- [ ] Users satisfied
- [ ] Performance acceptable
- [ ] Backups working

---

**Deployment Lead:** ___________________  
**Date:** ___________________  
**Sign-off:** ___________________  
