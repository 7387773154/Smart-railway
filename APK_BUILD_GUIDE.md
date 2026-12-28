# Smart Railway — Android APK Build Guide (आसान गाइड)

यह प्रोजेक्ट पूरी तरह **Android APK / AAB** बनाने के लिए तैयार है। सभी मौजूदा फीचर्स सुरक्षित हैं:
- Express Orange & White थीम (Light / Dark / System mode)
- हिंदी, मराठी और अंग्रेज़ी भाषा सपोर्ट
- ट्रेन खोज (नंबर, नाम, From–To स्टेशन, प्रमुख जंक्शन चिप्स, Departure/Fastest/Shortest Sorting, Saved फ़िल्टर)
- पूरी ट्रेन समय-सारणी, शेयर, स्टेशन प्रस्थान बोर्ड, Coach & Berth Layout Guide और **Berth Number Finder**
- PNR स्थिति चेकर (10-अंक सत्यापन, लोकल हिस्ट्री, कॉपी, आधिकारिक IndianRail लिंक, डेमो फ़ॉर्मेट चेतावनी)
- Live Train Status (आधिकारिक NTES लिंक + स्थिर संदर्भ स्टॉप्स)
- Tatkal Booking Assistant (लाइव IST काउंटडाउन, Opening Date Calculator, लोकल रिमाइंडर अलर्ट, तैयारी सूची)
- Travel Rules & Code Guide (Refunds, Quotas, PNR Codes) और आधिकारिक हेल्पलाइन (`139`, `182`)

---

## 1. पहले प्रोजेक्ट Export / Download करें
- **GitHub Export:** नीचे चैट में दिए **GitHub** बटन से प्रोजेक्ट को सीधे अपने GitHub रिपॉजिटरी में भेजें।
- **ZIP Download:** AI Studio के Settings / Export मेनू से पूरा प्रोजेक्ट **ZIP** में डाउनलोड करें।
- **AI Studio से APK/AAB:** Settings मेनू में **Generate APK / AAB** विकल्प भी उपलब्ध है (जहाँ समर्थित हो)।

---

## 2. प्रोजेक्ट की ज़रूरी जानकारी
| Setting | Value |
|---|---|
| App Name | `Smart Railway` |
| Application ID | `com.aistudio.smartrailway.rxmvtq` |
| Min Android Version | API 24 (Android 7.0+) |
| Target / Compile SDK | API 37 |
| Java Compatibility | Java 11 |
| Main Branch Entry | `app/src/main/java/com/example/MainActivity.kt` |

---

## 3. Android Studio से Debug APK बनाएं (सबसे आसान तरीका)
1. ZIP को अपने कंप्यूटर पर Extract करें।
2. **Android Studio** खोलें → **Open** → निकाले गए `Smart Railway` फ़ोल्डर को चुनें।
3. Gradle Sync पूरा होने दें (इंटरनेट कनेक्ट रखें)।
4. ऊपर मेनू में जाएं: **Build → Build Bundle(s) / APK(s) → Build APK(s)**।
5. Build पूरा होने पर **locate** पर क्लिक करें। आपका APK यहाँ मिलेगा:
   ```
   app/build/outputs/apk/debug/app-debug.apk
   ```

---

## 4. Command Line (Terminal) से APK बनाएं
प्रोजेक्ट रूट फ़ोल्डर में यह कमांड चलाएं:

### Debug APK (टेस्टिंग के लिए)
```bash
./gradlew :app:assembleDebug
```
आउटपुट: `app/build/outputs/apk/debug/app-debug.apk`

### Release APK / Play Store AAB (Customer को देने के लिए)
Release build साइन करने के लिए अपना Upload Keystore (`.jks`) सुरक्षित रखें और Environment Variables सेट करें (कोड में कभी पासवर्ड हार्डकोड न करें):
```bash
export KEYSTORE_PATH="/path/to/my-upload-key.jks"
export STORE_PASSWORD="YOUR_STORE_PASSWORD"
export KEY_PASSWORD="YOUR_KEY_PASSWORD"

./gradlew :app:assembleRelease   # Signed Release APK
./gradlew :app:bundleRelease     # Signed Play Store AAB
```
आउटपुट:
- APK: `app/build/outputs/apk/release/app-release.apk`
- AAB: `app/build/outputs/bundle/release/app-release.aab`

---

## 5. मोबाइल पर APK Install करने के आसान स्टेप्स
1. `app-debug.apk` या `app-release.apk` को WhatsApp / Drive / USB से अपने Android फ़ोन में कॉपी करें।
2. फ़ोन के **File Manager** से APK फ़ाइल पर टैप करें।
3. यदि पूछा जाए तो **Install unknown apps** की अनुमति दें।
4. **Install** दबाएं और होम स्क्रीन से **Smart Railway** खोलें।
5. Android 13+ पर Tatkal रिमाइंडर अलर्ट पाने के लिए ऐप खुलने पर Notification अनुमति दें।

---

## 6. वैकल्पिक: अधिकृत Live Railway API जोड़ना
डिफ़ॉल्ट रूप से ऐप कोई नकली लाइव डेटा, नकली PNR या नकली सीट उपलब्धता नहीं दिखाता।
यदि आपके पास अधिकृत Railway API key है, तो AI Studio के **Secrets panel** या प्रोजेक्ट की `.env` फ़ाइल में सेट करें:
```properties
RAILWAY_API_KEY=your_authorized_api_key
RAILWAY_API_BASE_URL=https://your-authorized-api-endpoint/
```
(फ़ाइल में कभी IRCTC पासवर्ड, OTP या बैंक/UPI जानकारी न जोड़ें।)

---

## 7. सुरक्षा और नीति गारंटी
- IRCTC पासवर्ड, OTP या पेमेंट विवरण कभी एकत्र या सेव नहीं किए जाते।
- टिकट बुकिंग हमेशा यूज़र द्वारा मैन्युअल रूप से आधिकारिक `irctc.co.in` पर होती है।
- कोई CAPTCHA बायपास या ऑटोमेटेड बुकिंग नहीं।
- कोई ब्रॉड स्टोरेज या कॉल परमिशन नहीं (`139`/`182` के लिए केवल सुरक्षित `ACTION_DIAL` डायलर शॉर्टकट)।
