# SofraPlan

Türkiye market endeksi, hane kişi sayısı, haftalık `₺` bütçe sınırı, günlük kalori/protein hedefleri, alerjen filtreleri ve evdeki mutfak ekipmanlarına göre **7 günlük yemek planı** ile haftayla canlı senkronize çalışan **kategorilere ayrılmış alışveriş listesi** üreten aydınlık temalı (**Light-Only**) Android Jetpack Compose uygulaması (`com.sofraplan.app`).

---

## Ekran Görüntüleri

![SofraPlan uygulama ekranları genel görünümü](docs/screenshots/sofraplan_ui_overview_guncel.png)

Yeni uygulama akışı bu kolajda özetlenir.

---

## Uygulama Akışı

### 1. Oturum Açma (`AuthScreen`)
- **E-posta ve şifre** ile yerel kayıt/giriş (DataStore üzerinde tuzlu SHA-256 parola özeti).
- Kurulum olmadan hızlıca denemek için **Misafir Olarak Devam Et** seçeneği.

### 2. 10 Adımlı Akıllı Kurulum (`OnboardingWizardScreen`, `CuisineSwipeScreen`, `AiPreparingScreen`)
1. **Market Seçimi:** Resmî Türkiye market logoları ile market seçimi; seçilen marketin fiyat çarpanına (`0.84` – `1.24`) göre tüm haftalık ve günlük tahmini maliyet hesaplanır.
2. **Kimler Yiyecek:** Kişi sayısı ve aile/çocuk dostu baharat dengesi belirlenir; tariflerdeki gramaj ve kaşık ölçüleri hane sayısına göre ölçeklenir.
3. **Haftalık Bütçe:** `₺` bazlı özel kaydırıcı (`EditorialSlider`) ve hazır bütçe adımları.
4. **Öğün Seçimi:** Ara öğün karmaşası olmadan **Kahvaltı, Öğle Yemeği ve Akşam Yemeği** arasından seçim, tek dokunuşla **Sadece Öğle + Akşam** hızlı seçimi ve her öğün için **Sıcak / Soğuk / Karışık** tercihi (`AnimatedSegmentedBar`).
5. **Kalori ve Protein Hedefleri:** Günlük kalori hedefi, minimum protein alt limiti (`AnimatedArcRing`) ve **1 gün içindeki her öğüne düşen hedef kalori/protein dağılımı**.
6. **Beslenme Modeli ve Karbonhidrat Bazları:** Dengeli, Yüksek Protein, Akdeniz, Vejetaryen, Vegan, Pesketaryen, Düşük Karbonhidrat seçenekleri ile ana öğün karbonhidrat tercihleri (`Pirinç & Pilav`, `Makarna & Erişte`, `Patates`, `Ekmek & Lavaş`, `Bulgur & Kinoa`, `Sebze / Hafif`).
7. **Çıkarılanlar ve Alerjenler:** Domuz Eti, Kırmızı Et, Kümes Hayvanları, Deniz Ürünleri, Glütensiz, Süt Ürünsüz, Yumurtasız, Şeker İlavesiz filtre kartları, malzeme görselli alerjen seçici ve arama/özel ekleme alanı.
8. **Nasıl Bir Hafta İstersin? (`CuisineSwipeScreen`):** 10 mutfak konsepti için arkasında ilgili mutfağa ait gerçek yemek fotoğrafı galerisi dönen kart destesi üzerinde sağa (*İsterim*), sola (*İstemem*) veya yukarı (*Az Severim*) kaydırma, **Geri Al** (`Undo`) ve haftalık dağılım barlı interaktif **Damak Zevki Özetin** ekranı (**Tekrar Kaydır** desteğiyle).
9. **Mutfak Ekipmanları:** Gerçek ürün/stüdyo görselleriyle sunulan ekipman seçimi (`Ocak`, `Fırın`, `Izgara / Döküm`, `Rondo / Blender`, `Mikrodalga`, `Airfryer`, `Tost Makinesi`, `Düdüklü Tencere`). Yalnızca mevcut ekipmanla hazırlanabilen tarifler seçilir.
10. **Hafta Hazırlığı (`AiPreparingScreen`):** Kısıtlamalar animasyonlu kontrol onaylarıyla (`AnimatedStrokeCheck`) doğrulanır ve tamamen yerel planlama motoru (`MealPlannerEngine`) üzerinden önceki haftalardan farklı tariflerle 7 günlük menü oluşturulur (*SofraPlan Haftanı Hazırlıyor*).

### 3. Ana Ekranlar
- **Haftalık Plan (`WeeklyPlanScreen`):** Seçilen marketin logosunu içeren üst başlık, 7 günlük tarih şeridi, animasyonlu halka göstergelerle (`AnimatedArcRing`) günün kalori/protein/tutar özeti, **tüm 47 tarif için doğru gerçek yemek görselli öğün kartları**, **Tarifi Gör** ve **günde 1 defa yemek değiştirme** (*Alternatif Seç* alt sayfasında da tüm alternatif yemekler gerçek görselleriyle listelenir).
- **Tarif Detayı (`RecipeDetailScreen`):** Tam genişlik yemek görseli, besin değeri şeridi, kişi sayısına göre ölçeklenmiş **malzeme görselli** işaretlenebilir hazırlık listesi (`2 yemek kaşığı salça`, `tuz`, `toz kırmızı biber` vb. mutfak ölçüleri) ve ekipman/süre özetli, dokunulabilir 4–5 adımlı **Adım Adım Yapılışı** kılavuzu ve şef servis notu.
- **Alışveriş Listesi (`ShoppingListScreen`):** 7 günlük menüdeki tüm tariflerle canlı senkronize çalışan akıllı sepet (*günlük yemek değiştirildiğinde liste anında yeniden hesaplanır ve alt menü rozeti canlı güncellenir*). Seçili markete göre ürün **birim fiyatları** (`~₺/kg`, `~₺/L`, `~₺/adet`), ürün ve toplam sepet bazında **en ucuz market kıyaslaması** ve **"Evde Var"** butonuyla evdeki malzemeleri listeden/bütçe toplamından düşme desteği sunar.
- **Profil ve Ayarlar (`ProfileSettingsScreen`):** Aktif market, bütçe (`₺` elle yazma dahil) ve seçili öğün özeti, gelecek hafta menüsü oluşturma ve kurulum tercihlerini yeniden düzenleme.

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

## Tasarım, Hareket ve Sessiz Güç Yönetimi

Görsel yönelim (**Güneşli Mutfak Defteri**) ve hareket kuralları [DESIGN.md](DESIGN.md) ile [PRODUCT.md](PRODUCT.md) içinde tanımlıdır:

- **Aydınlık Tema & Kontrast:** Sıcak fildişi zemin (`#FFFBF5`), saf beyaz yüzey (`#FFFFFF`), mandalina turuncusu vurgu (`#F26419`) ve WCAG AA (`>= 4.5:1`) uyumlu mürekkep tonları (`#1C1917`, `#4F4944`, `#6B635C`).
- **Uygulama Genelinde Gömülü Tipografi:** `app/src/main/res/font/` altına gömülü tam Türkçe (`ğüşıöçĞÜŞİÖÇ`) ve `₺` destekli **Bricolage Grotesque** (ekran ve kart başlıkları), **Onest** (gövde metinleri ve etiketler) ve **IBM Plex Mono** (`tnum` sayısal veriler) tüm Material 3 tipografi yuvalarına açıkça bağlanmıştır.
- **Erişilebilirlik:** Minimum `48dp` dokunma hedefleri, `BackHandler` ile sistem geri hareketi desteği ve `font_scale = 1.3` altında kırpılmasız düzen.
- **Arka Planda Sessiz Pil Dostu Hareket (`BatteryAwareMotion.kt`):** Kullanıcı arayüzüne gereksiz teknik ayar yükü getirmeden sistem `PowerManager.isPowerSaveMode`, düşük pil seviyesi, `ANIMATOR_DURATION_SCALE` ve Compose `Lifecycle.State.STARTED` durumunu arka planda sessizce dinleyerek kare hızını ve sonsuz döngüleri otomatik uyarlar.

---

## Teknik Yığın ve Proje Yapısı

- **SDK / Dil:** Android `minSdk 26`, `compileSdk 36`, `targetSdk 36`, Kotlin `2.2.10`, Java 17 hedefi
- **Arayüz & Mimari:** Jetpack Compose (`BOM 2025.08.00`), Material 3, Navigation Compose `2.9.3`, Lifecycle `2.9.2`
- **Görsel Varlıklar:** `app/src/main/res/drawable-nodpi/` altında **108 adet optimize WebP varlık** (`1.40 MB` toplam boyut: 8 resmî market logosu, 8 stüdyo ekipman görseli, 47 yemek fotoğrafı ve 45 malzeme görseli)
- **Veri & Kalıcılık:** Preferences DataStore `1.1.7`, Kotlinx Serialization JSON `1.9.0`
- **Derleme:** Gradle `9.3.1`, Android Gradle Plugin `9.1.0`

```text
androidapp/
├── app/src/
│   ├── main/
│   │   ├── java/com/sofraplan/app/
│   │   │   ├── data/
│   │   │   │   ├── catalog/      # RecipeCatalog ve ExtraRecipes (47 detaylı tarif kataloğu)
│   │   │   │   ├── model/        # Pazar, öğün, ekipman, tarif ve tercih modelleri
│   │   │   │   ├── planner/      # MealPlannerEngine ve ShoppingListAggregator
│   │   │   │   └── store/        # AuthAndPreferencesStore (DataStore + tuzlu SHA-256)
│   │   │   ├── ui/
│   │   │   │   ├── components/   # SofraComponents ve VisualAssets (market, ekipman, yemek, malzeme)
│   │   │   │   ├── motion/       # SofraAnimations ve sessiz BatteryAwareMotionConfig
│   │   │   │   ├── screens/      # Auth, Onboarding, CuisineSwipe, AiPreparing, Plan, Detail, Shopping, Profile
│   │   │   │   └── theme/        # SofraTheme, renk paleti, paketli font aileleri
│   │   │   └── MainActivity.kt
│   │   └── res/
│   │       ├── drawable/         # Özel başlatıcı ikonu
│   │       ├── drawable-nodpi/   # 108 WebP varlık (market_*.webp, eq_*.webp, dish_*.webp, ing_*.webp)
│   │       └── font/             # Bricolage Grotesque, Onest, IBM Plex Mono TTF dosyaları
│   └── test/java/com/sofraplan/app/
│       └── MealPlannerEngineTest.kt
├── docs/screenshots/             # Güncel uygulama ekran görüntüleri
├── DESIGN.md
├── PRODUCT.md
└── .impeccable/design.json
```

---

## Kurulum, Derleme ve Test

### Gereksinimler
- Android Studio JBR (veya JDK 17+)
- Android SDK Platform 36 ve Build-Tools 36.0.0

### Derleme ve Birim Testler

```powershell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon
```

> **Windows Notu:** Proje yolunda Türkçe veya ASCII dışı karakter (ör. `Masaüstü`) bulunduğunda Gradle/AGP uyumluluğu için `gradle.properties` içinde `android.overridePathCheck=true` etkindir ve `app/build.gradle.kts` içindeki test görevleri sınıf yollarını otomatik olarak Windows 8.3 kısa yoluna eşler.

Birim test sınıfı ([MealPlannerEngineTest.kt](app/src/test/java/com/sofraplan/app/MealPlannerEngineTest.kt)) aşağıdaki **18** senaryoyu doğrular:
- Seçili öğünlere göre günlük kalori ve minimum protein dağılımı (2 ve 3 ana öğün desteği)
- Varsayılan ana öğün listesi (Kahvaltı, Öğle, Akşam) ve eski 5 öğün kayıtlarının normalizasyonu
- Vegan, vejetaryen, şeker ilavesiz, çocuk dostu ve alerjen/özel yasaklı içerik kurallarının sıkı uygulanması
- Mutfak ekipmanı kısıtlamaları (ör. Airfryer kapalıyken veya sıfır ekipmanda kesin filtreleme)
- Kullanıcıya özel `plannerSeed` ile farklı hafta başlangıcı ve tekrar etmeden tam yöre tarif rotasyonu
- Günde en fazla 1 yemek değiştirme sınırı ve diyet kısıtlarının korunması
- Seçili market birim fiyatları, tüm marketlerde en ucuz sepet karşılaştırması ve evde olan malzemelerin (`homeInventoryKeys`) listeden/sepet toplamından düşülmesi

### Emülatöre Yükleme

```powershell
adb install -r app\build\outputs\apk\debug\app-debug.apk
adb shell am start -n com.sofraplan.app/.MainActivity
```
