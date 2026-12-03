---
theme: light-only
direction: "Güneşli Mutfak Defteri — Warm Daylight Editorial Kitchen"
references:
  - pbakaus/impeccable
  - Nutlope/hallmark
  - miqdadbadjuber/anti-slop
  - oil-oil/oil-ui
colors:
  canvas: "#FFFBF5"
  surface: "#FFFFFF"
  surfaceWell: "#F5EFE6"
  borderSubtle: "#E6DACB"
  ruleStrong: "#2B2520"
  primary: "#F26419"
  primaryPressed: "#B8420A"
  primarySoft: "#FFEFE3"
  sage: "#236E4E"
  sageSoft: "#E8F4EE"
  honey: "#B45309"
  honeySoft: "#FEF3DF"
  danger: "#C82828"
  dangerSoft: "#FDEAEA"
  inkPrimary: "#1C1917"
  inkSecondary: "#4F4944"
  inkMuted: "#6B635C"
typography:
  display: "Bricolage Grotesque"
  body: "Onest"
  mono: "IBM Plex Mono"
rounded:
  large: "24dp"
  card: "18dp"
  control: "12dp-14dp"
  pill: "100dp"
spacing:
  screenHorizontal: "20dp"
  sectionGap: "24dp"
  cardPadding: "16dp"
  minTouchTarget: "48dp"
components:
  - SofraBrandMark
  - EditorialRuledBand
  - EditorialCard
  - EditorialSlider
  - QuietStepHeader
  - SofraPrimaryButton
  - SofraSecondaryButton
  - MetricPill
  - MarketEmblem
  - EquipmentIllustration
  - DishArtwork
  - IngredientThumbnail
  - AnimatedStrokeCheck
  - AnimatedCounterText
  - AnimatedSegmentedBar
  - AnimatedArcRing
---

# DESIGN.md — SofraPlan Görsel ve Hareket Sistemi

## 1. Visual Direction & Persona
SofraPlan, Türkiye mutfak kültürünü basılı mutfak defterlerinin ve market fişlerinin yalın editorial düzeniyle birleştiren aydınlık temalı (**Light-Only**) bir haftalık yemek planlayıcısıdır. Arayüzün birincil karakteri güneşli fildişi kâğıt (`#FFFBF5`), sıcak mandalina turuncusu vurgu (`#F26419`) ve temiz kılcal çizgilerle kurulan net okunabilirliktir.

## 2. Color System & Contrast
Tüm metin ve denetim renkleri açık zeminde WCAG AA (>= 4.5:1) kontrast oranını korur:
- **Yüzeyler:** `canvas` (`#FFFBF5`), `surface` (`#FFFFFF`), `surfaceWell` (`#F5EFE6`).
- **Ayırıcı Çizgiler:** `borderSubtle` (`#E6DACB`, 1dp saç çizgisi), `ruleStrong` (`#2B2520`, 2dp bölüm başlığı çizgisi).
- **Vurgu & Semantik Tonlar:** `primary` (`#F26419`), `primaryPressed` (`#B8420A`), `sage` (`#236E4E` — protein hedefi ve işaretli ürünler), `honey` (`#B45309` — "Az Severim" ve bütçe uyarısı), `danger` (`#C82828` — alerjen ve eleme).
- **Mürekkep Tonları:** `inkPrimary` (`#1C1917`), `inkSecondary` (`#4F4944`), `inkMuted` (`#6B635C`).

## 3. Typography & Tabular Figures
Özel paketlenmiş TrueType font aileleri (`app/src/main/res/font/`) tam Türkçe (`ğüşıöçĞÜŞİÖÇ`) ve `₺` kapsama oranıyla kullanılır:
- **Display (`DisplayFontFamily` — Bricolage Grotesque SemiBold/Bold/ExtraBold):** Ekran başlıkları, hafta numaraları ve marka logosu yazısı.
- **Body (`BodyFontFamily` — Onest Regular/Medium/SemiBold/Bold):** Okuma metinleri, adım açıklamaları ve tarif adımları.
- **Mono Metrics (`MonoFigureFontFamily` — IBM Plex Mono Regular/Medium + `tnum`):** Kalori, protein gramı, `₺` bütçe/tutar, dakika (`dk`) ve tarih/saat sütunları (`monoFigure()`).

## 4. Layout & Anti-Slop Discipline
- **Kart-İçi-Kart Yasak:** Özet blokları ve kategoriler kart içinde kart yerine `EditorialRuledBand`, `HorizontalDivider` (`1dp`/`2dp`) ve `VerticalDivider` ile ayrılır.
- **Orta Nokta & Süsleme Yasak:** Metinlerde `•` birleştiricisi, `AutoAwesome` / parıltı ikonları, mor/mavi gradyanlar ve dekoratif emoji yığını kullanılmaz.
- **Üst Etiket Şişkinliği Yok:** Başlık üstünde anlamsız "eyebrow pill" bulunmaz; marka kimliği geometrik seramik kâse ve yükselen güneş yayı (`SofraBrandMark` + custom launcher icon) ile sağlanır.

## 5. Signature Interactions
- **Damak Zevki Destesi (`CuisineSwipeScreen`):** Sürükleme fiziği, Sola (Hayır) / Yukarı (Az) / Sağa (Evet) damgaları ve Geri Al / Tekrar Kaydır denetimleri.
- **Özel Kaydırıcı (`EditorialSlider`):** Kalın varsayılan Material 3 rayı yerine ince `4dp` ray ve vurgulu halkalı tutamaç.
- **Kategorili Alışveriş Defteri (`ShoppingListScreen`):** Daraltılabilir 2dp çizgili market reyonları ve tek satırlık animasyonlu işaretleme akışı.

## 6. Component Architecture
- `EditorialCard`, `EditorialRuledBand`, `EditorialSlider`, `QuietStepHeader`, `SofraPrimaryButton`, `SofraSecondaryButton`, `MetricPill`, `SofraBrandMark`, `MarketEmblem`, `EquipmentIllustration`, `DishArtwork`.
- Etkileşimli düğme, ikon düğmesi ve bölüm başlıklarında en az `48dp` yükseklik/dokunma hedefi korunur.

## 7. Motion & Background Efficiency
- `BatteryAwareMotionConfig` ve `SofraAnimations.kt` (`AnimatedStrokeCheck`, `AnimatedCounterText`, `AnimatedSegmentedBar`, `AnimatedArcRing`, `staggeredReveal`, `rememberBouncyInteraction`) kullanıcıya teknik pil ayarları veya bildirimleri göstermeden arka planda otomatik güç tasarrufu algılaması uygular.
- Sistem Güç Tasarrufu Modu (`PowerManager.isPowerSaveMode`), düşük pil, `ANIMATOR_DURATION_SCALE` ve yaşam döngüsü (`Lifecycle.State.STARTED`) değişimlerinde sonsuz döngüler otomatik durur.

## 8. Accessibility & Responsive Guarantees
- Material 3 light color scheme ve `LocalSofraPalette` tutarlıdır; hiçbir ekranda sistem koyu mod zorlanmaz veya metin kontrastı `4.5:1` altına düşmez.
- Tüm yatay rozet/buton grupları `FlowRow` ve `weight(1f)` kullanarak `font_scale = 1.3` altında metin kesilmesini önler.
