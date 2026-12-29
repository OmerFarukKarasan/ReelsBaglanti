# Bir video ilanında bütçe ve teklif neden ayrı tutulur?

Bir kafe, çekirdekten fincana uzanan 30 saniyelik bir video için 4.500 TL ayırıyor. Üretici ise sabah ışığında tek plan çekim yapmayı ve 4.200 TL almayı öneriyor. Uygulama bu fiyatı doğrudan ilandaki bütçenin üzerine yazarsa ilk bütçeyi kaybederiz. ReelsBağlantı bu iki tutarı ayrı kayıtlarda tutuyor.

## İki tablo nasıl bağlanıyor?

Kotlin ile geliştirilen Android prototipinde jobs tablosu ilanı, bids tablosu teklifi saklıyor. bids.job alanı, jobs.id değerine bağlanıyor. Aynı alan teklif tablosunun birincil anahtarı olduğu için her ilana en fazla bir teklif kaydedilebiliyor. Bu tercih, ilk sürümde karar sürecini tek bir öneriyle sınırlandırıyor.

## Aynı teklife iki farklı karar verilirse

Marka kabul veya ret kararı verdiğinde Compose ekranı işlem düğmelerini kaldırıyor. SQLite tarafında da şu sorgu yalnızca bekleyen teklifleri güncelliyor.

```sql
UPDATE bids SET status=? WHERE job=? AND status='Bekliyor'
```

İlk karar verildikten sonra aynı sorgu tekrar çalıştırılırsa satır artık koşulu sağlamıyor. Bellekte yapılan testte önce ret, ardından kabul işlemi denendi. Durum Reddedildi olarak kaldı.

## Telefonda ne görüldü?

Android API 37 emülatöründe kafenin 4.200 TL tutarındaki teklifi kabul edildi. Uygulama durdurulup açıldığında karar Tekliflerim ekranında görünüyordu. İlk bütçe de 4.500 TL olarak kaldı.

İki rol şu anda aynı cihazdaki kayıtlara erişiyor. Gerçek bir pazaryeri için ilan sahipliğini sunucuda doğrulamak ve aynı ilana farklı üreticilerin başvurmasını sağlamak gerekir.

Teknik kaynaklar: [Compose durumu](https://developer.android.com/develop/ui/compose/state) ve [SQLite yabancı anahtarları](https://www.sqlite.org/foreignkeys.html).

Uygulama kodu, testler ve bu metin OpenAI Codex desteğiyle hazırlandı.
