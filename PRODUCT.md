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
   - Resmî market logolu market seçimi, kişi sayısı & çocuk dostu seçenek, haftalık `₺` bütçe kaydırıcısı (`EditorialSlider`).
   - Öğün slotları (Kahvaltı, Öğle Yemeği, Akşam Yemeği; tek dokunuşla sadece Öğle + Akşam seçimi) ve Sıcak / Soğuk / Karışık tercihi.
   - Günlük kalori hedefi ve minimum g protein alt limiti + **1 gün için öğün başına hedef kalori/protein dağılımı**.
   - Beslenme modeli + öğle/akşam karbonhidrat tabanları, ikonlu hariç tutulan içerik kartları ve malzeme görselli/aramalı alerjen seçici.
   - Gerçek yemek görselli mutfak konsepti kaydırma destesi (Geri Al / Özet / Tekrar Kaydır ve oran çubuğu).
   - Gerçek stüdyo görselli mutfak ekipmanı seçimi (`Ocak`, `Fırın`, `Izgara`, `Rondo`, `Mikrodalga`, `Airfryer`, `Tost`, `Düdüklü`).
   - Animasyonlu tik işaretli uygulama içi haftalık menü hazırlama ekranı (`AiPreparingScreen`).
3. **Ana Ekranlar (`WeeklyPlanScreen`, `RecipeDetailScreen`, `ShoppingListScreen`, `ProfileSettingsScreen`):**
   - Gerçek tarihli 7 günlük plan, her tarif için özgün yemek fotoğrafı, **günde 1 defa gerçek yemek görselli alternatif seçme hakkı**.
   - Kişi sayısına göre ölçeklenen malzeme görselleri (`IngredientThumbnail`), işaretlenebilir malzemeler ve etkileşimli adım adım pişirme rehberi (`RecipeDetailScreen`).
   - Öğün değişikliklerine göre güncellenen, seçili market birim fiyatları, en ucuz market kıyaslaması ve evde olan malzemeleri listeden düşme destekli alışveriş listesi (`ShoppingListScreen`).
   - Hesap, bütçe yazma, aktif öğün özeti, tercihleri düzenleme ve yeni hafta oluşturma (`ProfileSettingsScreen`).

## Technical & Accessibility Constraints
- 48x48dp minimum dokunma hedefi, `sp` biriminde ölçeklenen tipografi ve `font_scale = 1.3` kırpılmasız düzen uyumu.
- Sistem Geri tuşu (`BackHandler`) her alt akışta bir önceki ekrana veya ana sekmeye doğru döner.
- Güç tasarrufu (`isPowerSaveMode`), düşük pil, `ANIMATOR_DURATION_SCALE` ve yaşam döngüsü (`Lifecycle.State.STARTED`) değişimlerinde sonsuz animasyonlar durur.
