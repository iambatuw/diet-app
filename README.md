# SofraPlan

Türkiye market endeksi, hane kişi sayısı, haftalık `₺` bütçe sınırı, günlük kalori/protein hedefleri, alerjen filtreleri ve evdeki mutfak ekipmanlarına göre 7 günlük yemek planı ile kategorilere ayrılmış alışveriş listesi üreten aydınlık temalı (**Light-Only**) Android Jetpack Compose uygulaması (`com.sofraplan.app`).

---

## Uygulama Akışı

### 1. Oturum Açma (`AuthScreen`)
- **E-posta ve şifre** ile yerel kayıt/giriş (DataStore üzerinde tuzlu SHA-256 parola özeti).
- Kurulum olmadan denemek için **Misafir Olarak Devam Et** seçeneği.

### 2. 10 Adımlı Kurulum Sihirbazı (`OnboardingWizardScreen`, `CuisineSwipeScreen`, `AiPreparingScreen`)
1. **Market Seçimi:** Seçilen marketin fiyat çarpanına (`0.84` – `1.24`) göre haftalık tahmini maliyet hesaplanır.
2. **Kimler Yiyecek:** Kişi sayısı ve aile/çocuk dostu baharat dengesi belirlenir; tariflerdeki gramaj ve kaşık ölçüleri hane sayısına göre ölçeklenir.
3. **Haftalık Bütçe:** `₺` bazlı özel kaydırıcı (`EditorialSlider`) ve hazır bütçe adımları.
4. **Öğün Seçimi:** Kahvaltı, Sabah Ara Öğünü, Öğle Yemeği, İkindi Ara Öğünü ve Akşam Yemeği slotları ile her biri için **Sıcak / Soğuk / Karışık** tercihi.
5. **Kalori ve Protein Hedefleri:** Günlük kalori hedefi, minimum protein alt limiti ve **1 gün içindeki her öğüne düşen hedef kalori/protein dağılımı** tablosu.
6. **Beslenme Modeli ve Karbonhidrat Bazları:** Dengeli, Yüksek Protein, Akdeniz, Vejetaryen, Vegan, Pesketaryen, Düşük Karbonhidrat seçenekleri ile ana öğün karbonhidrat tercihleri (`Pirinç & Pilav`, `Makarna & Erişte`, `Patates`, `Ekmek & Lavaş`, `Bulgur & Kinoa`, `Sebze / Hafif`).
7. **Çıkarılanlar ve Alerjenler:** Domuz Eti, Kırmızı Et, Kümes Hayvanları, Deniz Ürünleri, Glütensiz, Süt Ürünsüz, Yumurtasız, Şeker İlavesiz filtreleri; yaygın alerjenler ve özel malzeme ekleme alanı.
8. **Nasıl Bir Hafta İstersin? (`CuisineSwipeScreen`):** 10 mutfak konsepti için kart destesi üzerinde sağa (*İstiyorum*), sola (*İstemiyorum*) veya yukarı (*Az Seviyorum*) kaydırma, **Geri Al** (`Undo`), özet ekranı ve **Tekrar Kaydır**.
9. **Mutfak Ekipmanları:** Özel vektörel çizimli ekipman seçimi (`Ocak`, `Fırın`, `Izgara / Döküm`, `Rondo / Blender`, `Mikrodalga`, `Airfryer`, `Tost Makinesi`, `Düdüklü Tencere`). Yalnızca mevcut ekipmanla hazırlanabilen tarifler listelenir.
10. **Hafta Üretimi (`AiPreparingScreen`):** Kısıtlamalar doğrulanarak yerel planlama motoru (`MealPlannerEngine`) üzerinden önceki haftalardan farklı tariflerle 7 günlük menü oluşturulur. Ayarlardan isteğe bağlı Gemini API anahtarı girildiğinde `GeminiPlannerClient` çevrimiçi öneri sunar; ağ veya anahtar hatasında yerel motora sorunsuz devreder.

### 3. Ana Ekranlar
- **Haftalık Plan (`WeeklyPlanScreen`):** Gerçek tarih şeridi, seçili günün toplam kalori/protein/maliyet özeti, öğün kartları (süre, kcal, protein, sıcak/soğuk etiketi), **Tarifi Gör** ve **günde 1 defa yemek değiştirme** (`ModalBottomSheet` ile filtrelenmiş alternatifler).
- **Tarif Detayı (`RecipeDetailScreen`):** Besin değeri şeridi, kişi sayısına göre ölçeklenmiş malzeme listesi (`1/2 yemek kaşığı salça`, `tuz`, `toz biber` vb. net mutfak ölçüleri) ve adım adım yapılış.
- **Alışveriş Listesi (`ShoppingListScreen`):** *Süt Ürünleri*, *Ekmek & Unlu Mamuller*, *Tatlılar & Atıştırmalıklar*, *Sebze & Meyve*, *Et, Tavuk & Protein*, *Bakliyat, Makarna & Pirinç* ve *Baharat, Salça & Yağlar* reyonlarına göre gruplanmış, daraltılabilir, evde bulunabilen ürünleri gizleyebilen animasyonlu kontrol listesi.
- **Profil ve Pil Optimizasyonu (`ProfileSettingsScreen`):** Tercih özeti, yeni hafta üretimi, isteğe bağlı Gemini API anahtarı ve sistem güç tasarrufu algılayıcısı.

---

## Desteklenen Marketler

| Market | Fiyat Çarpanı | Not |
| :--- | :---: | :--- |
| **BİM** | `0.84` | Ekonomik temel gıda ve aktüel odaklı sepet |
| **A101** | `0.86` | Günlük bakliyat ve süt ürünleri sepeti |
| **ŞOK** | `0.87` | Mahalle erişimi ve taze sebze dengesi |
| **Tarım Kredi** | `0.90` | Kooperatif üretimi bakliyat, peynir ve salça |
| **File Market** | `0.96` | Glütensiz ve yüksek proteinli özel markalar |
| **Migros** | `1.00` | Dengeli standart referans endeksi |
| **CarrefourSA** | `1.04` | Kasap, balık ve dünya mutfağı sosları |
| **Macrocenter** | `1.24` | Gurme, organik ve Asya/Latin özel malzemeleri |

---

## Tasarım ve Pil Optimizasyonu İlkeleri

Görsel yönelim (**Güneşli Mutfak Defteri**) ve hareket kuralları [DESIGN.md](DESIGN.md) ile [PRODUCT.md](PRODUCT.md) içinde tanımlıdır:

- **Aydınlık Tema & Kontrast:** Sıcak fildişi zemin (`#FFFBF5`), saf beyaz yüzey (`#FFFFFF`), mandalina turuncusu vurgu (`#F26419`) ve WCAG AA (`>= 4.5:1`) uyumlu mürekkep tonları (`#1C1917`, `#4F4944`, `#6B635C`).
- **Özel Tipografi:** `app/src/main/res/font/` altına gömülü tam Türkçe (`ğüşıöçĞÜŞİÖÇ`) ve `₺` destekli **Bricolage Grotesque** (başlık), **Onest** (gövde) ve **IBM Plex Mono** (`tnum` sayısal veriler).
- **Erişilebilirlik:** Minimum `48dp` dokunma hedefleri, `BackHandler` ile sistem geri hareketi desteği ve `font_scale = 1.3` altında kırpılmasız düzen.
- **Pil Dostu Hareket (`BatteryAwareMotion.kt`):** `PowerManager.isPowerSaveMode`, düşük pil seviyesi, sistem `ANIMATOR_DURATION_SCALE` ve kullanıcının *Pil Dostu Animasyon Modu* tercihi dinlenir; `InfiniteTransition` döngüleri `Lifecycle.State.STARTED` dışına çıkıldığında durdurulur.

---

## Teknik Yığın ve Proje Yapısı

- **SDK / Dil:** Android `minSdk 26`, `compileSdk 36`, `targetSdk 36`, Kotlin `2.2.10`, Java 17 hedefi
- **Arayüz & Mimari:** Jetpack Compose (`BOM 2025.08.00`), Material 3, Navigation Compose `2.9.3`, Lifecycle `2.9.2`
- **Veri & Kalıcılık:** Preferences DataStore `1.1.7`, Kotlinx Serialization JSON `1.9.0`
- **Derleme:** Gradle `9.3.1`, Android Gradle Plugin `9.1.0`

```text
androidapp/
├── app/src/
│   ├── main/
│   │   ├── java/com/sofraplan/app/
│   │   │   ├── data/
│   │   │   │   ├── catalog/      # RecipeCatalog ve ExtraRecipes tarif kataloğu
│   │   │   │   ├── model/        # Pazar, öğün, ekipman, tarif ve tercih modelleri
│   │   │   │   ├── planner/      # MealPlannerEngine, ShoppingListAggregator, GeminiPlannerClient
│   │   │   │   └── store/        # AuthAndPreferencesStore (DataStore + tuzlu SHA-256)
│   │   │   ├── ui/
│   │   │   │   ├── components/   # SofraComponents ve vektörel VisualAssets bileşenleri
│   │   │   │   ├── motion/       # BatteryAwareMotionConfig
│   │   │   │   ├── screens/      # Auth, Onboarding, CuisineSwipe, AiPreparing, Plan, Detail, Shopping, Profile
│   │   │   │   └── theme/        # SofraTheme, renk paleti, paketli font aileleri
│   │   │   └── MainActivity.kt
│   │   └── res/
│   │       ├── drawable/         # Özel başlatıcı ikonu
│   │       └── font/             # Bricolage Grotesque, Onest, IBM Plex Mono TTF dosyaları
│   └── test/java/com/sofraplan/app/
│       └── MealPlannerEngineTest.kt
├── scripts/
│   ├── harden_apk.ps1            # BLA Counter-REA APK sertleştirme ve imzalama hattı
│   └── repack_unsigned_apk.py    # Metadata olmadan klasik ZIP yeniden paketleyici
├── DESIGN.md
├── PRODUCT.md
└── .impeccable/design.json
```

---

## Kurulum, Derleme ve Test

### Gereksinimler
- Android Studio JBR (veya JDK 17+)
- Android SDK Platform 36 ve Build-Tools 36.0.0
- BLA sertleştirme betiği için Node.js (`npx`) ve Python 3

### Derleme ve Birim Testler

```powershell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon
```

> **Windows Notu:** Proje yolunda Türkçe veya ASCII dışı karakter (ör. `Masaüstü`) bulunduğunda Gradle/AGP uyumluluğu için `gradle.properties` içinde `android.overridePathCheck=true` etkindir ve `app/build.gradle.kts` içindeki test görevleri sınıf yollarını otomatik olarak Windows 8.3 kısa yoluna eşler.

Birim test sınıfı ([MealPlannerEngineTest.kt](app/src/test/java/com/sofraplan/app/MealPlannerEngineTest.kt)) aşağıdaki davranışları kapsar:
- Seçili öğünlere göre günlük kalori ve minimum protein dağılımı
- Vegan diyeti ve alerjen/hariç tutma kurallarının sıkı uygulanması
- Günde en fazla 1 yemek değiştirme sınırı
- Ardışık haftalarda önceki menü geçmişine göre tarif rotasyonu
- Alışveriş listesinde kişi sayısına göre miktar/maliyet ölçekleme ve kategorileme

### Emülatöre Yükleme

```powershell
adb install -r app\build\outputs\apk\debug\app-debug.apk
adb shell am start -n com.sofraplan.app/.MainActivity
```

---

## BLA (`qybaihe/bla`) Counter-REA APK Sertleştirme

AGP tarafından üretilen imzalı APK dosyaları Zipflinger metadata alanları ve APK v2/v3 imza blokları taşıdığı için doğrudan yeniden yazılmaz. Reponun kökündeki [scripts/harden_apk.ps1](scripts/harden_apk.ps1) betiği şu sırayla güvenli bir sertleştirme uygular:

1. [scripts/repack_unsigned_apk.py](scripts/repack_unsigned_apk.py) ile `META-INF/` çıkarılır ve girdiler `resources.arsc` için `STORED` sıkıştırması korunarak metadata içermeyen temiz imzasız APK hâline getirilir.
2. `npx -y bla-agents@latest defend <unsigned.apk> --intensity bankrupt` ile DEX/APK katmanlarına Counter-REA koruması uygulanır.
3. `zipalign -P 16` ve `apksigner` (v2/v3) ile imzalanarak `app\build\outputs\apk\debug\app-debug-hardened.apk` oluşturulur.

```powershell
.\gradlew.bat assembleDebug --no-daemon
.\scripts\harden_apk.ps1
adb install -r app\build\outputs\apk\debug\app-debug-hardened.apk
```
