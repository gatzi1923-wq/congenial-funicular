# NutriLearn (Android)

**NutriLearn** is a modern Android macro- and micronutrient tracker built in **Kotlin**, **Jetpack Compose**, and **Material 3** with MVVM + Clean Architecture.

## Features
- **Today Dashboard:** Horizontal calendar strip, custom Compose `Canvas` Calorie ring, Protein/Carbs/Fats progress bars, and categorized breakdown of all **24 micronutrients** (13 Vitamins, 5 Minerals & Electrolytes, 6 Trace Elements) with Low / Optimal / High status indicators. Tapping any micronutrient opens its Learning Hub deep-dive.
- **Multi-Modal Food Logging (`Log Food`):**
  1. **Local Database (48 Whole Foods & Staples)** + **Smart Portion & Custom Mix/Dilution Calculator** (e.g., 1000 ml drink at 60% yogurt + 40% water + optional added salt sodium calculation) + **Create Custom Food**.
  2. **OpenFoodFacts Barcode Scanner:** Full-screen CameraX + Google ML Kit scanner (EAN-13, EAN-8, UPC-A, UPC-E) with flashlight toggle, haptic feedback, Room offline cache (`ScannedProductEntity`), and one-tap *Create Custom Food with this Barcode* fallback.
  3. **AI Meal Vision:** CameraX capture or Android Photo Picker with local `<= 1024px` JPEG compression, powered by the Gemini Interactions API (`gemini-4-hydrogen`) with strict JSON Schema output, interactive gram review sliders, Coil meal thumbnails, and an instant **Demo Mode** fallback when no API key is configured.
- **Built-in Learning Hub (`Learn`):** Science-backed encyclopedia for all 24 micronutrients—what each does, why it matters, absorption enhancers/inhibitors, dynamically ranked top local food sources with one-tap logging, and interactive mastery checks persisted in Room.
- **Profile & Onboarding (`Profile`):** Mifflin-St Jeor calorie/macro + sex-aware RDA target calculator, manual target overrides, Material You Dynamic Color & Light/Dark/System theme controls.

---

## How to Build & Install on Your Android Phone

### Option A: Cloud Build via GitHub Actions (No Android Studio Needed!)
1. Push the contents of `NutriLearn/` to a GitHub repository.
2. *(Optional)* To enable live Gemini 4 Hydrogen Vision instead of Demo Mode, add a repository secret named `GEMINI_API_KEY` under **Settings → Secrets and variables → Actions**.
3. Open the **Actions** tab → run **Build NutriLearn Android APK**.
4. Download the **`NutriLearn-debug-apk`** artifact (`app-debug.apk`) directly on your Android phone and install it (allow *Install unknown apps* when prompted).

### Option B: Build & Install via Android Studio on Your Laptop
1. Open the `NutriLearn/` folder in **Android Studio Ladybug (2024.2+)** or newer.
2. *(Optional)* Copy `local.properties.example` entries into `local.properties` and set `GEMINI_API_KEY=your_key_here`.
3. Enable **USB Debugging** on your Android phone, connect via USB, and press **Run ▶** (or run **Build → Build Bundle(s) / APK(s) → Build APK(s)**).
