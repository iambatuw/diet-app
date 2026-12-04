# SofraPlan Denetim Takip Raporu

Tarih: 2026-12-04
Önceki rapor: `audit-001-2026-12-04.md`

## Uygulanan düzeltmeler

İlk rapordaki 1 ve 2 numaralı planlama bulguları düzeltildi. Alternatif tarif ve plan üretimi artık diyet, alerjen ve hariç tutulan içerik kısıtlarını düşüren son çare tariflere başvurmuyor. Ekipman uyumsuzluğunda bu kısıtlar korunuyor; hiçbir güvenli tarif yoksa uyumsuz tarif seçmek yerine ilgili öğün atlanıyor. Takas fonksiyonu artık gün, öğün, tarif kimliği, slot ve gönderilen kullanıcı tercihleriyle uyumluluğu doğruluyor. Geçersiz takaslar planı veya takas sayacını değiştirmiyor.

3 numaralı API anahtarı bulgusu düzeltildi. Gemini anahtarı artık normal Preferences DataStore JSON'unda tutulmuyor; Android Keystore tarafından korunan AES/GCM anahtarıyla şifrelenmiş ayrı bir Preferences girdisinde saklanıyor. Eski düz metin alanı yeni kayıtlarda boş tutuluyor. İstek URL'si artık anahtar içermiyor; anahtar `x-goog-api-key` başlığıyla gönderiliyor.

4 numaralı parola bulgusu düzeltildi. Yeni kayıtlar PBKDF2-HMAC-SHA256 ile 120.000 iterasyon ve 256 bit çıktı kullanıyor. Eski salted SHA-256 kayıtları başarılı girişte otomatik olarak PBKDF2 formatına yükseltiliyor.

5 numaralı erişilebilirlik bulgusu düzeltildi. Gemini API anahtarı alanına kalıcı görünür `Gemini API anahtarı` etiketi eklendi.

6 numaralı Gradle bulgusu için deneme yapıldı. `android.overridePathCheck=true` kaldırıldığında AGP, projenin `Masaüstü` içeren ASCII dışı Windows yolunda başlamıyor. Bu nedenle ayar geri kondu ve zorunlu ortam istisnası olarak bırakıldı. Bu maddenin gerçek çözümü projeyi ASCII-only bir klasöre taşımaktır.

## Doğrulama

`testDebugUnitTest assembleDebug --no-daemon` başarıyla tamamlandı. Mevcut testlerle birlikte yeni vegan alternatif aday testi ve geçersiz takas regresyon testi de geçti.

`assembleRelease --no-daemon` başarıyla tamamlandı. R8 küçültme, release kaynak işleme ve release lint aşamaları geçti.

Derleme sırasında değişen ve kod değişikliğiyle ilgisi olmayan ekipman görselleri geri alındı. Çalışma ağacında yalnızca uygulanan Kotlin/test dosyaları ve denetim raporları bırakıldı.

## Kalan not

Manuel cihaz tıklama turu bu oturumda yapılmadı. Kod ve derleme doğrulaması tamamlandı; gerçek cihazda API anahtarı kaydetme, çıkış/giriş, alternatif tarif ve yeni hafta akışlarının kısa bir smoke test'i ayrıca önerilir.
