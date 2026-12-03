# SofraPlan — Haftalık Mutfak ve Bütçe Planlayıcısı

SofraPlan, Türkiye market fiyatlandırması, hane kişi sayısı, haftalık `₺` bütçe hedefi, günlük kalori/protein alt limiti, beslenme modeli, alerjen filtreleri, mutfak ekipmanları ve sağa/sola kaydırmalı damak zevki destesine göre haftalık menü ve kategorili alışveriş listesi üreten aydınlık temalı (**Light-Only**) bir Jetpack Compose Android uygulamasıdır.

## Tasarım Sistemi
- Yönelim, renk jetonları, tipografi (`Bricolage Grotesque`, `Onest`, `IBM Plex Mono`) ve pil optimizasyonlu hareket kuralları [DESIGN.md](DESIGN.md) ile [PRODUCT.md](PRODUCT.md) dosyalarında belgelenmiştir.

## Derleme ve Test

```powershell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon
```

## BLA (`qybaihe/bla`) Counter-REA APK Sertleştirme

```powershell
.\scripts\harden_apk.ps1
```

Bu betik imzasız APK yapısını metadata olmadan yeniden paketler, `npx bla-agents@latest defend --intensity bankrupt` ile DEX/APK katmanlarını sertleştirir ve `zipalign -P 16` + `apksigner` ile yeniden imzalar.
