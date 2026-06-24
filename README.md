# CarBata - Fleet & Rental Management App

CarBata is a premium Android application built with modern Android development standards, including Jetpack Compose for the UI, Room Database for local data caching, Dagger Hilt for Dependency Injection, and Kotlin Coroutines/Flow for reactive data management.

---

## 📱 How to Open and Run the App on a USB-Connected Mobile Device

Follow this step-by-step guide to run and debug the app directly on your physical Android phone using a USB cable.

### 1. Enable Developer Options & USB Debugging on Your Mobile
Before connecting your phone to your PC, you need to enable developer permissions on Android:
1. Open the **Settings** app on your phone.
2. Scroll down and tap **About Phone** (or **About Device**).
3. Locate the **Build Number** (sometimes found under "Version info" or "Software info").
4. Tap **Build Number** seven (7) times rapidly. You will see a toast notification saying *"You are now a developer!"*.
5. Go back to the main Settings menu.
6. Open **System** (or **Additional Settings** / **System Settings**) and select **Developer Options**.
7. Scroll down to the **Debugging** section and enable **USB Debugging**.

---

### 2. Connect Your Mobile to Your PC
1. Plug your mobile device into your computer using a compatible USB data cable.
2. Once connected, swipe down on your phone's notification panel. Find the USB notification and make sure it is set to **File Transfer / Transfer files (MTP)** or **MIDI** mode (avoid "Charge only" mode as it sometimes restricts ADB access).
3. A popup prompt will appear on your phone screen: **"Allow USB debugging?"**.
4. Check the box **"Always allow from this computer"** and tap **Allow**.

---

### 3. Verify Connection in the Terminal
To verify that your computer recognizes your mobile device:
1. Open a terminal or Command Prompt window.
2. Run the following command:
   ```cmd
   adb devices
   ```
   *(Note: If `adb` is not globally recognized, run it using the absolute path to your SDK: `C:\Users\hp202\AppData\Local\Android\Sdk\platform-tools\adb.exe devices`)*
3. Your device should be listed under **List of devices attached** with the status `device` (e.g. `GQRSFA6P89FIKBYX device`).

---

### 4. Run the App

#### Method A: Using Android Studio (Recommended & Easiest)
1. Launch **Android Studio** and open the `Car_Bata_Software` project.
2. Wait for the Gradle sync to complete successfully.
3. Look at the toolbar at the top of Android Studio. In the device selection dropdown (next to the green run button), select your physical mobile device.
4. Click the green **Run** button (the green Play icon `▶`) or press **`Shift + F10`**.
5. Android Studio will build the APK, install it on your device, and automatically launch the app.

#### Method B: Using the Terminal / Gradle Wrapper
If you prefer using the command line without opening Android Studio:
1. Open a terminal in the project's root folder (`Car_Bata_Software`).
2. Build and install the debug app on your connected device using the Gradle wrapper:
   ```powershell
   ./gradlew installDebug
   ```
3. Once the build outputs **BUILD SUCCESSFUL**, you can locate the **CarBata** icon on your mobile device's app drawer and open it!
