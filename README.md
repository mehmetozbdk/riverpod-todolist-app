# Yapılacaklar widget'ı

Claude'a, internete ya da bir hesaba bağlı değildir. Liste yalnızca telefonda durur.

## APK yapmak
- **Android Studio:** klasörü aç, eşitlemenin bitmesini bekle, telefonu USB ile bağla ve Run'a bas.
- **Komut satırı** (Android SDK kurulu olmalı): `./gradlew assembleDebug`. Çıktı: `app/build/outputs/apk/debug/app-debug.apk`
- **GitHub:** projeyi bir depoya yükle. `.github/workflows/apk.yml` derler, APK'yı Actions sayfasından indir.

## Kullanım
- Widget'ta **+**: iş ekler.
- Kutucuk: işi listeden siler. Uygulamadaki **Geri al** son silineni geri getirir.
