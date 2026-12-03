<!-- impeccable:product-schema 1 -->
# PRODUCT.md — SofraPlan

## Platform
android

## Product Identity
- **App Name:** SofraPlan (`com.sofraplan.app`)
- **Language:** Turkish (`tr-TR`)
- **Stack:** Kotlin, Jetpack Compose, Material 3, Android DataStore, Kotlinx Serialization (`minSdk 26`, `targetSdk 36`)
- **Core Purpose:** Türkiye market fiyatlandırması, hane kişi sayısı, haftalık bütçe, günlük kalori/protein alt limiti, beslenme tercihleri, alerjen filtreleri, mutfak ekipmanları ve sağa/sola kaydırmalı damak zevki profiline göre her hafta farklı, pratik ve bütçe dostu haftalık yemek planı + kategorili alışveriş listesi üreten akıllı mutfak planlayıcısı.

## Target Users & Context
- Haftalık yemek maliyetini (`₺`), günlük protein alt limitini ve hazırlama süresini tek planda yönetmek isteyen bireyler ve aileler.
- Evdeki mevcut mutfak ekipmanına (ocak, fırın, ızgara/tava, rondo/blender, mikrodalga, airfryer, tost makinesi, düdüklü tencere) uygun gerçekçi tarifler bekleyen kullanıcılar.
- Market reyonlarında hızlıca işaretleyebileceği kategorili alışveriş listesi arayan Türkiye market alışverişçileri (Migros, BİM, A101, Şok, CarrefourSA, File Market, Macrocenter, Tarım Kredi).

## Core User Flows
1. **Kimlik Doğrulama (`AuthScreen`):** E-posta + şifre ile kayıt ve giriş (salted SHA-256 + DataStore) veya tek dokunuşla "Misafir Olarak Devam Et".
2. **10 Adımlı Kurulum Sihirbazı (`OnboardingWizardScreen`, `CuisineSwipeScreen`, `AiPreparingScreen`):**
   - Market seçimi, kişi sayısı & çocuk dostu seçenek, haftalık `₺` bütçe kaydırıcısı (`EditorialSlider`).
   - Öğün slotları (Kahvaltı, Sabah Ara, Öğle, İkindi Ara, Akşam) ve her biri için Sıcak / Soğuk / Karışık tercihi.
   - Günlük kalori hedefi ve minimum g protein alt limiti + **1 gün için öğün başına hedef kalori/protein dağılımı**.
   - Beslenme modeli + öğle/akşam karbonhidrat tabanları, hariç tutulan içerikler ve özel alerjen ekleme.
   - Sağa/Sola/Yukarı kaydırmalı mutfak konsepti destesi (Geri Al / Özet / Tekrar Kaydır).
   - Özel vektörel çizimli mutfak ekipmanı seçimi.
   - Pil dostu animasyonlu yapay zeka hazırlık aşaması ve 7 günlük özgün hafta üretimi.
3. **Ana Ekranlar (`WeeklyPlanScreen`, `RecipeDetailScreen`, `ShoppingListScreen`, `ProfileSettingsScreen`):**
   - Gerçek tarihli 7 günlük plan, günlük özet bandı (`EditorialRuledBand`), **günde 1 defa yemek değiştirme hakkı**.
   - Kişi sayısına göre ölçeklenen malzeme ve yapılış adımları ekranı (`RecipeDetailScreen`).
   - Animasyonlu, daraltılabilir, evde bulunabilen malzemeleri filtreleyen kategorili alışveriş listesi (`ShoppingListScreen`).
   - Pil optimizasyonu (`BatteryAwareMotionConfig`), tercih düzenleme, yeni hafta oluşturma ve isteğe bağlı Gemini API anahtarı (`ProfileSettingsScreen`).

## Technical & Accessibility Constraints
- 48x48dp minimum dokunma hedefi, `sp` biriminde ölçeklenen tipografi ve `font_scale = 1.3` kırpılmasız düzen uyumu.
- Sistem Geri tuşu (`BackHandler`) her alt akışta bir önceki ekrana veya ana sekmeye doğru döner.
- Güç tasarrufu (`isPowerSaveMode`), düşük pil, `ANIMATOR_DURATION_SCALE` ve yaşam döngüsü (`Lifecycle.State.STARTED`) değişimlerinde sonsuz animasyonlar durur.
