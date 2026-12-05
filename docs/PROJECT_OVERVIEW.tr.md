# Cloud Storage Simulator: Proje Özeti

CSE351 Design Patterns dersi dönem projesi için Java ile yazılmış küçük bir bulut depolama simülatörü. Terminalde çalışır ve her şeyi bellekte tutar.

Amaç gerçek bir bulut depolama sistemi yapmak değil. Amaç, böyle bir sistemde tasarım desenlerinin gerçek problemleri nasıl çözdüğünü göstermek.

Tam tasarım için (arayüzler, kararlar ve ayrıntılı iş planı) bkz. [tasarım dokümanı](superpowers/specs/2026-11-29-cloud-storage-simulator-design.md).

İngilizce sürüm: [PROJECT_OVERVIEW.md](PROJECT_OVERVIEW.md)

## Ne yapar

Şunları yapabilirsiniz:

- klasör ve dosya oluşturmak (dosyanın sadece simüle edilmiş boyutu var, gerçek içerik yok)
- tüm klasör ağacını görmek
- herhangi bir klasörün toplam boyutunu almak (alt klasörler dahil)
- dosya ve klasörleri isme göre aramak
- bir dosyayı kilitlemek (açılamaz hale gelir) ve sonra kilidini açmak
- bir dosyayı açmak. İçeriği sadece ilk açılışta yüklenir
- bir dosyayı ya da bir klasörü silmek
- toplam depolama sınırı (kota) koymak. Sınırı aşan bir dosya eklemesi reddedilir

Hiçbir şey diske kaydedilmez. Program kapandığında her şey gider.

## Komutlar

| Komut | Ne yapar |
|---|---|
| `mkdir <yol>` | Klasör oluşturur |
| `add <yol> <boyut>` | Bayt cinsinden boyutu olan bir dosya ekler |
| `tree` | Tüm hiyerarşiyi yazdırır |
| `size <yol>` | Bir klasörün toplam boyutunu yazdırır |
| `find <ad>` | Adında metin geçen dosya ve klasörleri listeler |
| `walk <dfs\|bfs>` | Tüm yolları derinlik öncelikli ya da genişlik öncelikli sırayla listeler |
| `open <dosya>` | Dosya içeriğini gösterir (ilk seferde yükler) |
| `lock <dosya>` / `unlock <dosya>` | Dosyanın açılmasını engeller ya da izin verir |
| `rm <yol>` | Bir dosyayı ya da klasörü ve içindekileri siler |
| `quota <bayt>` | Depolama sınırını ayarlar |
| `exit` | Çıkar |

## Bir oturum nasıl görünür

Videoda da bu sırayla göstereceğiz.

1. Boş kök klasör `/` ile başla.
2. `/projects` ve `/projects/thesis` klasörlerini oluştur.
3. `report.pdf` (2048 bayt) ve birkaç dosya daha ekle.
4. Ağacı yazdır.
5. `/projects` klasörünün boyutuna bak.
6. `.pdf` ara.
7. `report.pdf` dosyasını kilitle ve açmayı dene. Reddedilir.
8. Kilidini aç ve aç. İçerik şimdi yüklenir. Tekrar açınca bir şey yüklenmez.
9. Eski bir dosyayı sil ve klasör boyutunun düştüğünü kontrol et.
10. Çık.

## Kod nasıl düzenlenmiş

| Paket | İçeriği | Sorumlu |
|---|---|---|
| `model` | Klasör ve dosyalar, tek bir ağaç oluşturur | Emir |
| `service` | Ana giriş noktası olan `CloudStorage`. Kota ve kullanılan alanı yönetir | Emir |
| `cli` | Terminalden komutları okur ve doğru parçayı çağırır | Burçin |
| `visitor` | Boyut, arama ve ağaç yazdırma. Ağaç sınıflarının dışında tutulur | Burçin |
| `proxy` | Dosya içeriği, lazy loading ve kilitleme | Elif |
| `iterator` | Ağacı derinlik öncelikli ya da genişlik öncelikli dolaşmak | Elif |

## Kim ne yapıyor

**Emir**
- Klasör ve dosya modeli
- `CloudStorage`: oluşturma, ekleme, silme ve kota
- Tasarım dokümanında Composite bölümü ve diyagramı
- Sınıf diyagramı ve desen eşleştirme tablosu
- `README.md` ve tüm demonun çalıştığının son kontrolü

**Burçin**
- Komut satırı arayüzü
- Visitor'lar: boyut, arama ve ağaç yazdırma
- Tasarım dokümanında Visitor bölümü ve diyagramı
- Visitor'lar için testler

**Elif**
- Dosya içeriği, lazy loading ve kilitleme
- Ağaç iterator'ı
- Tasarım dokümanında Proxy ve Iterator bölümleri ve diyagramları
- Proxy ve iterator için testler

Gerektiğinde herkes kendi paketi dışındaki dosyalarda da değişiklik yapabilir. Yeter ki diğerlerine önceden haber versin, kimse değişiklikle şaşırmasın.

## Kullanılan tasarım desenleri

| Desen | Nerede kullanılıyor | Neden |
|---|---|---|
| Composite | `model` | Klasörler ve dosyalar aynı şekilde ele alınır |
| Visitor | `visitor` | Boyut, arama ve yazdırma, ağaç sınıflarına dokunmadan eklenir |
| Proxy | `proxy` | İçerik sadece gerektiğinde yüklenir, kilitli dosyalar okunmadan önce kontrol edilir |
| Iterator | `iterator` | Ağaç, iç yapısını açmadan iki farklı sırayla dolaşılabilir |

## Başlarken

1. Repoyu klonla.
2. Emir önce iskeleti push eder: Maven kurulumu, paket klasörleri ve ortak arayüzler. Kodlamaya başlamadan önce bunu bekle.
3. Kendi paketinde çalış. Başlamadan önce ve push etmeden önce pull yap.

## Video ve son teslim

- Video: en fazla 10 dakika, İngilizce, YouTube'a unlisted olarak yüklenecek. Herkes kendi kısmını anlatır.
- Son teslim (kod, tasarım dokümanı ve video linki): **10 Aralık 2026**
