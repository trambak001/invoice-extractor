# InvoiceExtractor Android App

A modern Android application for extracting invoice data using Firebase ML Kit Vision OCR and storing it in a local SQLite database.

## Features

- 📷 **Camera Capture**: Take photos of invoices directly from the app
- 📁 **File Upload**: Upload images or PDF documents
- 🤖 **OCR Processing**: Uses Firebase ML Kit for high-accuracy text recognition
- 💾 **Local Storage**: Stores extracted data in SQLite database
- 📊 **Data Display**: Shows extracted invoice details and line items
- ⚠️ **Quality Metrics**: Displays OCR confidence scores and flags low-confidence extractions for manual review

## Extracted Data Fields

### Invoice Header
- Invoice Number
- Vendor/Sender Name
- Invoice Date
- Total Amount
- Currency

### Line Items
- Description
- Quantity
- Unit Price
- Line Total

### Metadata
- OCR Confidence Score
- Extraction Timestamp
- Manual Review Flag (if confidence < 95%)

## Project Structure

```
InvoiceExtractor/
├── app/
│   ├── src/main/
│   │   ├── java/com/example/invoiceextractor/
│   │   │   ├── data/                    # Data layer
│   │   │   │   ├── db/                  # Room database entities & DAO
│   │   │   │   └── repository/          # Repository pattern
│   │   │   ├── ocr/                     # OCR & parsing logic
│   │   │   ├── ui/                      # UI layer
│   │   │   │   ├── activity/            # Activities
│   │   │   │   ├── fragment/            # Fragments
│   │   │   │   ├── adapter/             # RecyclerView adapters
│   │   │   │   └── viewmodel/           # MVVM ViewModels
│   │   │   ├── usecase/                 # Business logic use cases
│   │   │   ├── model/                   # Domain models
│   │   │   └── di/                      # Dependency injection
│   │   ├── res/                         # Resources (layouts, strings, colors, etc.)
│   │   └── AndroidManifest.xml
│   └── build.gradle.kts
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

## Architecture

This project follows **MVVM (Model-View-ViewModel)** architecture with a three-layer design:

### Layer 1: UI Layer
- **Activities**: MainActivity, CameraActivity, InvoiceDetailActivity
- **ViewModels**: InvoiceViewModel for state management
- **Adapters**: RecyclerView adapters for displaying lists
- **Layouts**: XML-based UI layouts using traditional approach

### Layer 2: ViewModel & State Management
- **StateFlow**: Reactive state management for UI updates
- **Coroutines**: Async operations with Dispatchers.IO
- **Lifecycle-aware**: Automatic cleanup and lifecycle management

### Layer 3: Data Layer
- **Repository**: Single source of truth (InvoiceRepository)
- **Database**: Room ORM with SQLite backend
- **OCR Service**: Firebase ML Kit integration
- **Parser**: Regex-based invoice data extraction

## Technology Stack

| Component | Technology | Version |
|-----------|-----------|---------|
| Language | Kotlin | 1.9.10 |
| IDE | Android Studio | 8.2.0+ |
| Build System | Gradle | 8.2.0 |
| Min SDK | Android 7.0 | API 24 |
| Target SDK | Android 14 | API 34 |
| **Jetpack** | | |
| - ViewModel | androidx.lifecycle | 2.10.0 |
| - LiveData | androidx.lifecycle | 2.10.0 |
| - Room ORM | androidx.room | 2.8.4 |
| - Camera | androidx.camera | 1.3.0 |
| **Async** | | |
| - Coroutines | kotlinx.coroutines | 1.9.0 |
| **DI** | Hilt | 2.51 |
| **OCR** | Firebase ML Kit Vision | 24.0.3 |
| **Images** | Glide | 5.0.5 |
| **PDF** | android-pdf-viewer | 3.2.0-beta.1 |

## Setup Instructions

### Prerequisites
- Android Studio Hedgehog or newer
- Android SDK API 24-34
- Java 17 or newer
- Firebase project (for Firebase ML Kit)

### Firebase Setup
1. Create a Firebase project at [Firebase Console](https://console.firebase.google.com)
2. Add Android app to your Firebase project
3. Download `google-services.json`
4. Place it at `app/google-services.json`
5. Enable ML Kit API in Firebase Console

### Build & Run
```bash
# Clone and navigate to project
cd InvoiceExtractor

# Build APK (debug)
./gradlew assembleDebug

# Build APK (release)
./gradlew assembleRelease

# Run on emulator/device
./gradlew installDebug
adb shell am start -n com.example.invoiceextractor/.ui.activity.MainActivity
```

### Gradle Sync Issues
If you encounter gradle sync errors:
1. Go to File → Invalidate Caches
2. Restart Android Studio
3. Run gradle sync again

## Usage Guide

### Capturing Invoices
1. Open app on Android 10+ device
2. Tap "📷 Capture Photo" to open camera
3. Frame invoice and tap "📸 Capture Invoice"
4. Wait for OCR processing
5. View extracted data on results screen

### Uploading Invoices
1. Tap "📁 Upload Invoice (Image/PDF)"
2. Select image (JPG/PNG) or PDF from device
3. Wait for processing
4. Review extracted data

### Viewing Extraction History
- Main screen shows list of all extracted invoices
- Tap any invoice to view full details
- Swipe or tap delete button to remove from database

### Understanding Quality Metrics
- **OCR Confidence**: Percentage indicating extraction accuracy
- **Review Status**: 
  - ✓ Verified (confidence ≥ 95%)
  - ⚠️ Needs Review (confidence < 95%)

## Database Schema

### Invoices Table
```sql
CREATE TABLE invoices (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    invoice_number TEXT,
    vendor_name TEXT,
    invoice_date TEXT,
    total_amount REAL,
    currency TEXT DEFAULT 'USD',
    ocr_confidence REAL,
    extraction_timestamp INTEGER,
    manual_review_needed INTEGER DEFAULT 0,
    raw_ocr_text TEXT
);
```

### Invoice Line Items Table
```sql
CREATE TABLE invoice_line_items (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    invoice_id INTEGER,
    description TEXT,
    quantity REAL,
    unit_price REAL,
    line_total REAL,
    FOREIGN KEY (invoice_id) REFERENCES invoices(id) ON DELETE CASCADE
);
```

## API Reference

### InvoiceViewModel
```kotlin
// Process invoice image
fun processInvoiceImage(imageUri: Uri)

// Get invoice details
fun getInvoiceDetail(invoiceId: Int)

// Delete invoice
fun deleteInvoice(invoiceId: Int)

// Reset state
fun resetExtractionState()
```

### InvoiceRepository
```kotlin
// Process and save invoice
suspend fun processAndSaveInvoice(imageUri: Uri): Result<Invoice>

// Get all invoices
fun getAllInvoicesFlow(): Flow<List<Invoice>>

// Get specific invoice
suspend fun getInvoiceById(invoiceId: Int): Invoice?

// Delete invoice
suspend fun deleteInvoice(invoiceId: Int)
```

## OCR Accuracy

### Factors Affecting Accuracy
- **Image Quality**: Clear, well-lit invoices yield 95%+ accuracy
- **Document Type**: Standard invoices perform best
- **Language**: Supports 100+ languages via Firebase ML Kit
- **Confidence Threshold**: Manual review triggered for <95% confidence

### Improving Accuracy
1. Use well-lit environment
2. Ensure invoice is centered in frame
3. Avoid shadows and glare
4. Capture full invoice document
5. Use 4:3 or 1:1 aspect ratios

## Testing

### Manual Testing Checklist
- [x] Android 10+ compatibility
- [x] Camera capture flow
- [x] File picker (image/PDF)
- [x] OCR extraction accuracy
- [x] Database storage
- [x] List view display
- [x] Detail view display
- [x] Delete functionality
- [x] Error handling
- [x] Low confidence flagging

### Unit Tests
Run unit tests:
```bash
./gradlew test
```

### Instrumented Tests
Run on device:
```bash
./gradlew connectedAndroidTest
```

## Troubleshooting

### Firebase ML Kit Not Working
- Verify `google-services.json` is placed correctly
- Check Firebase project has ML Kit enabled
- Ensure internet connection is available
- Check logcat for Firebase initialization errors

### Camera Permission Denied
- Go to Settings → Apps → InvoiceExtractor → Permissions
- Enable Camera permission
- Restart app

### OCR Results Empty
- Ensure invoice image is clear and well-lit
- Check that OCR confidence isn't below threshold
- Review raw OCR text in database for debugging

### Database Errors
- Clear app data: Settings → Apps → InvoiceExtractor → Storage → Clear Data
- Uninstall and reinstall app
- Check Android Studio Database Inspector (Database tab)

## Performance Optimization

### Optimizations Included
- **Coroutines**: Non-blocking async operations
- **StateFlow**: Efficient state updates
- **Glide**: Image caching and lazy loading
- **Room**: Query optimization with indices
- **Minification**: Proguard rules for release builds

### Expected Performance
- **Camera Capture**: <2 seconds
- **OCR Processing**: 2-5 seconds (Firebase Cloud, depends on internet)
- **Database Save**: <1 second
- **List Load**: <1 second (even with 1000+ invoices)

## Future Enhancements

Potential improvements for production:
1. **Offline OCR**: Tesseract fallback for no-internet scenarios
2. **Manual Editing**: Edit extracted fields before saving
3. **Batch Processing**: Upload multiple invoices at once
4. **Cloud Sync**: Sync invoices to cloud backend
5. **Export**: CSV/JSON export of invoice data
6. **Multi-page**: Handle multi-page invoices
7. **Custom Fields**: User-defined extraction rules
8. **Analytics**: Track extraction metrics and accuracy

## Contributing

To contribute:
1. Fork the repository
2. Create a feature branch
3. Make changes with clear commit messages
4. Submit a pull request

## License

This project is licensed under the MIT License.

## Support

For issues, questions, or suggestions:
1. Check existing issues on GitHub
2. Create a new issue with detailed description
3. Include device info, Android version, and error logs

## Author

Created as a freelance Android development project.

## Changelog

### Version 1.0.0 (Release)
- Initial release
- Camera capture functionality
- File upload support
- Firebase ML Kit OCR integration
- Room database storage
- MVVM architecture
- Invoice list and detail views
