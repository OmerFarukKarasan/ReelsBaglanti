# ReelsBağlantı
Kotlin, Jetpack Compose ve SQLite ile tek cihazda kısa video ilanı ve teklif yönetimi. Mobil Programlama.

## Kurulum
Android Studio ile bu klasörü açın. Android SDK 37 ve Studio ile gelen JDK 21 kullanın. İlk eşitlemede internet gerekir. API 24 veya daha yeni bir Android cihaz seçip Run düğmesine basın. macOS veya Linux terminalinde alternatif komut: `./gradlew assembleDebug`. Windows üzerinde `gradlew.bat assembleDebug`. APK, app/build/outputs/apk/debug altında oluşur. Hazır APK bir debug derlemesidir. Uygulama kimliği com.example.reelsbaglanti.demo olarak ayrılmıştır.

## Deneme
1. İlk açılışta üç kurgusal ilan var. Marka ekranından bir ilan ekleyin. Boş alan veya sıfır bütçe varken düğme pasif kalır.
2. Üretici ekranında ilanı marka adına göre arayın. Teklif tutarı ve çekim fikri girin. Gönderdikten sonra aynı ilanda ikinci form görünmez.
3. Geri dönün, Marka ve Gelen teklifler seçeneklerini açın. İlanı seçip kabul veya ret kararı verin.
4. Uygulamayı yeniden açın. Üretici > Tekliflerim altında karar görünür.
5. Yalnızca deneme ilanını silmek için Marka ekranındaki ayrıntıda İlanı sil seçeneğini kullanın. Bağlı teklif de silinir.

## Kod ve kapsam
app/src/main/java/com/example/reelsbaglanti/MainActivity.kt ekran durumunu ve formları, Store.kt veritabanını yönetir. Tutarlar 1–9.999.999 TL arası tam sayıdır. Sorgular yerel küçük veri kümesi için eşzamanlıdır. Bir ilanda yalnız bir teklif bulunabilir. Roller aynı kullanıcı tarafından değiştirilebilir. Yetkilendirme, uzak sunucu, ödeme ve video yükleme yoktur. Gerçek müşteri verisi kullanmayın.

Kod ve belgeler OpenAI Codex desteğiyle hazırlandı. Ekran kayıtları Android emülatöründeki kurgu örneklerdir.

## Proje belgeleri

[İlan ve teklif tasarımı üzerine blog yazısı](Blog.md) · [Emülatör kaydı](Demo.mp4)

Veritabanı kontrolleri için proje kökünde `python3 check_db.py` çalıştırın. Test, ayrı bir bellek veritabanı kullanır.

## Testler

`./gradlew testDebugUnitTest` Türkçe harfleri, arama ile teklif filtresinin birlikte çalışmasını ve boş aramada sıralamayı kontrol eder. `python3 check_db.py` geçici bir SQLite veritabanında teklif kısıtlarını, karar değişikliğini ve bağlı kaydın silinmesini sınar.
