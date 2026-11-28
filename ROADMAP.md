# Cloud Storage Simulator — Yol Haritası

**Bugün:** 28 Kasım 2026 (Cumartesi)
**Son teslim:** 10 Aralık 2026 (Perşembe) — **12 gün kaldı.** Geç teslim kabul edilmiyor.
**Seçilen proje:** Seçenek 5 — Cloud Storage Simulator

---

## 0. Hemen yapılacaklar (bugün)

- [ ] **Proje seçim son tarihi 12 Kasım 2026'ydı ve geçti.** Grup temsilcisinin seçimi (Cloud Storage) hocaya bildirilmiş mi kontrol et. Bildirilmediyse hemen yaz ve durumu sor.
- [ ] Grup içi rol dağılımını yap (aşağıdaki öneri).
- [ ] Ortak bir GitHub repo aç (erişilebilir olmalı) veya ZIP planla.
- [ ] Programlama dilini seç. CLI yeterli, GUI zorunlu değil.
- [ ] Her üye kodun her parçasını açıklayabilmeli. Ortak bir kod okuma oturumu yap.

**Öneri rol dağılımı:**
- **Üye A:** Çekirdek model (Composite: File / Folder), CLI
- **Üye B:** Visitor'lar (boyut hesaplama, arama, ağaç yazdırma), dışa aktarma
- **Üye C:** Proxy (erişim kontrolü + lazy loading), Iterator, birim testleri

---

## 1. Kapsam ve tasarım (29 Kasım – 1 Aralık)

- [ ] **Benzersiz bir özellik seç.** Aynı seçeneği başka gruplar da seçebilir, bu yüzden projenin ayırt edici bir özelliği olmalı. Öneri: kullanıcı bazlı paylaşım izinleri + kota (quota).
- [ ] Kullanım senaryolarını yaz: upload, mkdir, ls/tree, size, share, download (lazy load), search.
- [ ] Desenleri seç. Önerilen dört desen yeterli:
  - **Composite:** Dosya ve klasör hiyerarşisi
  - **Visitor:** SizeVisitor, SearchVisitor, PrintVisitor
  - **Proxy:** AccessControlProxy (izin kontrolü) ve LazyFileProxy (içeriği ilk erişimde yükleme)
  - **Iterator:** Hiyerarşi üzerinde DFS / BFS gezinme
- [ ] Sınıf diyagramı taslağını çiz.
- [ ] Her desen için "neden bu, alternatifi ne" notlarını şimdiden tut. Dokümantasyonda isteniyor.

---

## 2. Çekirdek geliştirme (2 – 5 Aralık)

- [ ] Composite hiyerarşisi ve boyut hesabı çalışır halde olsun
- [ ] Visitor'lar
- [ ] Proxy: erişim kontrolü ve lazy loading
- [ ] Iterator
- [ ] CLI komutları
- [ ] Git commit'leri kişi bazlı ve düzenli olsun (kimin neyi yaptığı görünsün)

**Feature freeze: 6 Aralık.** Bu tarihten sonra yeni özellik eklenmez.

---

## 3. Entegrasyon, test, README (6 – 7 Aralık)

- [ ] Parçaları birleştir, uçtan uca bir demo senaryosu yaz (video için de kullanılacak)
- [ ] Birim testleri (bonus puan). En azından Composite ve izin kontrolü için
- [ ] README: kurulum, build, çalıştırma, örnek komutlar
- [ ] Kod temizliği: isimlendirme, gereksiz kod, yorumlar

---

## 4. Dokümantasyon (7 – 8 Aralık)

Gereken içerik:

- [ ] Genel bakış ve projenin amacı
- [ ] Her desen için: problem, neden seçildi, değerlendirilen alternatifler, maliyeti (ek sınıf, dolaylılık, karmaşıklık)
- [ ] **Pattern mapping tablosu:** desen | çözdüğü problem | roller (Component, Leaf, Composite, Visitor, Element, Proxy, RealSubject, Iterator vb.) | bu rolleri oynayan sınıflar
- [ ] **UML:**
  - 1 adet sınıf diyagramı
  - Her desen için 1 adet sıra (sequence) diyagramı → 4 desen için 4 adet
  - Toplam 5 diyagram
- [ ] **AI araçları beyanı:** hangi araç, hangi amaçla kullanıldı (ör. diyagram taslağı, README dili, hata ayıklama)

---

## 5. Video (8 – 9 Aralık)

- [ ] Maksimum 10 dakika, İngilizce, YouTube'da **unlisted**
- [ ] **Tüm üyeler konuşmalı**, her biri kendi parçasını anlatmalı
- [ ] Önerilen akış (yaklaşık süreler):
  - Problem: ~1 dk
  - Tasarım ve desenler (neden seçildi): ~3 dk
  - Canlı demo: ~3 dk
  - Her üyenin kendi parçası: ~2 dk (kişi başı)
  - Kapanış: ~0.5 dk
- [ ] En az bir prova yap, süreyi ölç. 10 dakikayı geçme.

---

## 6. Teslim (9 Aralık, en geç 10 Aralık)

- [ ] Kaynak kod: GitHub linki (erişilebilir) veya ZIP
- [ ] Dokümantasyon: genel bakış, desen açıklamaları, mapping tablosu, UML diyagramları
- [ ] YouTube linki (unlisted)
- [ ] **Hepsini 9 Aralık'ta hazır et.** 10 Aralık son gün; yükleme sorunu çıkabilir.

---

## Değerlendirme ağırlıkları

| Kriter | Ağırlık |
|---|---|
| Design pattern entegrasyonu | %30 |
| Fonksiyonel gereksinimler | %20 |
| Sunum ve demo | %20 |
| Dokümantasyon (UML dahil) | %15 |
| Kod kalitesi | %15 |
| Bonus: anlamlı birim testleri | ek puan |

En çok puan desen entegrasyonunda. Desenler gerçekten bir sorunu çözmeli, zorla eklenmemeli.

---

## Riskler

- **Süre dar:** 12 gün. Tasarım ilk iki günde kilitlenmezse kayma olur.
- **Proje seçim tarihi geçmiş:** Hocanın durumu nasıl gördüğü belirsiz. Bugün netleştir.
- **Benzer projeler:** Aynı seçeneği seçen gruplar olabilir. Ayırt edici özellik şart.
- **Herkes her şeyi açıklayabilmeli:** Video ve dokümantasyonda tek bir kişi tüm kodu bilmemeli, herkes kendi parçasını bilmeli.
- **Akademik dürüstlük:** Kopya ve intihal diskalifiye sebebi.
