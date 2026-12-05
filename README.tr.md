<div align="center">

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/assets/logo-dark.png">
  <source media="(prefers-color-scheme: light)" srcset="docs/assets/logo.png">
  <img src="docs/assets/logo.png" alt="OneGlassBoard logosu" width="92"/>
</picture>

# OneGlassBoard

**Samsung One UI Yerel Buzlu Cam (`SemBlurInfo`) + GboardSamsung Morphe Yama Seti.**

*[vortexnode/GboardSamsung](https://github.com/vortexnode/GboardSamsung) ([jasonwu1994/Gboard-patches](https://github.com/jasonwu1994/Gboard-patches) tabanlı) projesinin rootsuz Morphe yama fork'u — Samsung One UI cihazlarda `View.semSetBlurInfo` ile gerçek zamanlı canlı klavye arka plan bulanıklığını açarken; Keys Cafe tarzı görsel efektler ve özel sesler, Samsung seviyesi hareketler, gerçek AMOLED siyah tema, tek blok pano, Metin Kısayolları ve özenle seçilmiş 42 yamayı bir araya getirir.*

[English](README.md) · [Türkçe](README.tr.md) · [Русский (upstream)](README.ru.md)

[![Morphe'a Ekle](https://img.shields.io/badge/Morphe'a%20Ekle-Tek%20Dokunu%C5%9F-1a73e8?style=for-the-badge&logo=android&logoColor=white)](https://morphe.software/add-source?github=EnesCevikdogan/OneGlassBoard)

[![Son Sürüm](https://img.shields.io/github/v/release/EnesCevikdogan/OneGlassBoard?style=flat-square&label=s%C3%BCr%C3%BCm&color=00ACC1)](https://github.com/EnesCevikdogan/OneGlassBoard/releases/latest)
[![İndirmeler](https://img.shields.io/github/downloads/EnesCevikdogan/OneGlassBoard/total?style=flat-square&label=indirme&color=brightgreen)](https://github.com/EnesCevikdogan/OneGlassBoard/releases)
[![CI](https://img.shields.io/github/actions/workflows/ci.yml/badge.svg)](https://github.com/EnesCevikdogan/OneGlassBoard/actions/workflows/ci.yml)
![Yamalar](https://img.shields.io/badge/yama-42-blue?style=flat-square)
![Hedef Gboard](https://img.shields.io/badge/Gboard-18.5.4%20APKM-informational?style=flat-square)
[![Lisans: GPL-3.0](https://img.shields.io/badge/lisans-GPL--3.0-green?style=flat-square)](LICENSE)

<br/>

[🧊 OneGlassBoard Samsung Bulanıklık](#-oneglassboarda-özel) · [✨ GboardSamsung Özellikleri](#-gboardsamsungdan-gelen-özellikler) · [📸 Önizleme](#-önizleme) · [⚖️ Karşılaştırma](#%EF%B8%8F-oneglassboard-ve-stok-gboard-karşılaştırması) · [⚡ Hızlı Kurulum](#-hızlı-kurulum-morphe-manager) · [🧩 Yama Kataloğu](#-aktif-yama-kataloğu-42-yama)

</div>

---

## 🧊 OneGlassBoard'a Özel

Standart Android 12+ pencereler arası bulanıklık API'si (`WindowManager.isCrossWindowBlurEnabled`), Samsung One UI cihazlarda (Android 15/16, One UI 7 / 8 / 8.5 / 9) `false` döndürdüğü için upstream Frosted Glass yaması Galaxy cihazlarda canlı bulanıklık üretemez. **OneGlassBoard**, bunu root veya Shizuku gerektirmeden yerel olarak çözer:

<table>
  <tr>
    <td valign="top" width="50%">
      <h4>🧊 Rootsuz Samsung <code>View.semSetBlurInfo</code> Motoru <code>YENİ</code></h4>
      <code>android.view.SemBlurInfo$Builder</code> (<code>BLUR_MODE_WINDOW</code>) ve <code>View.semSetBlurInfo</code> üzerinde tek seferlik önbellekli reflection, <code>HiddenApiBypass</code> ve Android 15/16+ <code>hidden_</code> metot öneki desteği kullanır — root yok, Shizuku yok, desteklemeyen cihazlarda sıfır çökme.
    </td>
    <td valign="top" width="50%">
      <h4>🔀 3 Katmanlı Öncelik Hattı ve Güvenlik Korumaları <code>YENİ</code></h4>
      Katı öncelik sırası izler: <b>1. Android Cross-Window</b> → <b>2. Samsung SemBlurInfo</b> → <b>3. Güvenli Fallback</b>. Klavye gizlendiğinde, yarıçap <code>0</code> olduğunda, Pil Tasarrufu açıldığında veya <code>accessibility_reduce_transparency</code> etkinleştirildiğinde native bulanıklığı (<code>semSetBlurInfo(null)</code>) otomatik temizler.
    </td>
  </tr>
  <tr>
    <td valign="top" width="50%">
      <h4>📐 Yuvarlak Panel Senkronu ve Temiz Z-Order <code>YENİ</code></h4>
      4 köşe yarıçapını (tek köşe fallback'i ile) doğrudan <b>Yuvarlak Klavye Paneli</b> ile senkronize eder, Frosted Glass saydamlık kontrolünü korur, <b>Keys Cafe Efektleri</b> ile <b>2D İmleç Perdesi</b>'nin altında kalır ve Frosted Glass açıkken <b>AMOLED Siyah Tema</b> ile çakışmaz.
    </td>
    <td valign="top" width="50%">
      <h4>🩺 Canlı Bulanıklık Motoru Teşhisi ve Logcat <code>YENİ</code></h4>
      Destekleyen Samsung cihazlarda Frosted Glass ayar kilidini açar, 20 dilli ayarlar arayüzünde aktif motoru (<code>Samsung SemBlurInfo</code> / <code>Android Cross-Window</code> / <code>Unsupported</code>) gösterir ve probe/uygulama detaylarını <code>adb logcat -s GboardSamsungBlur</code> altında loglar.
    </td>
  </tr>
</table>

---

## ✨ GboardSamsung'dan Gelen Özellikler

[vortexnode/GboardSamsung](https://github.com/vortexnode/GboardSamsung) ve [jasonwu1994/Gboard-patches](https://github.com/jasonwu1994/Gboard-patches) üzerine inşa edilen **OneGlassBoard**, One UI ve modern Android için geliştirilen **16 özel yükseltmenin** tamamını içerir:

<table>
  <tr>
    <td valign="top" width="50%">
      <h4>✨ Keys Cafe Tarzı Tuş Basma Görsel Efektleri</h4>
      2 katmanlı görsel efekt motoru: tuş ızgarasının ve öneri şeridinin altında çizilen <b>8 klavye alt katman efekti</b> + keskin harflerin arkasında <b>6 tuş rengi efekti</b>, bağımsız 4 renkli paletler, görsel HSV renk seçici ve canlı animasyonlu stüdyo önizlemeleri.
    </td>
    <td valign="top" width="50%">
      <h4>🔊 Özel Tuş Basma Sesleri ve Yedekleme</h4>
      Samsung Keys Cafe'den esinlenen <code>.zip</code> ses paketi içe aktarma (ayrı tuş, silme ve fonksiyon sesleri), özel ses seviyesi kaydırıcısı, stok Gboard tuş sesini otomatik susturma ve tam Yedekleme &amp; Geri Yükleme desteği.
    </td>
  </tr>
  <tr>
    <td valign="top" width="50%">
      <h4>🎞️ 6 Öneri Şeridi Animasyon Stili</h4>
      <b>Akıcı öneri animasyonları</b> içinde canlı görsel stüdyo önizlemesiyle seçilebilen <b>6 Keys Cafe tarzı animasyon</b> (Yumuşak dalga, Zıplama, Küçülerek çıkma, Büyüyerek çıkma, Sallanma, Kayarak dalga).
    </td>
    <td valign="top" width="50%">
      <h4>🎯 Samsung Tarzı 2D İmleç Kontrol Perdesi</h4>
      Boşluk tuşu hareketine yerleşik: minimalist One UI simgesi ve aktif klavye düzeni dilini otomatik eşleştiren <b>«İmleç kontrolü»</b> etiketiyle (20 dil) klavyeyi karartır.
    </td>
  </tr>
  <tr>
    <td valign="top" width="50%">
      <h4>⚡ Büyük/Küçük Harf Duyarlı Metin Kısayolları</h4>
      Üst çubukta tıklanabilir öneri hapı, isteğe bağlı Boşluk ile otomatik genişletme ve tek dokunuşla Silme (Backspace) geri alma, araç çubuğu kısayolu ve tam yedekleme.
    </td>
    <td valign="top" width="50%">
      <h4>💬 WhatsApp Enter Tuşu</h4>
      Arama veya diğer mesajlaşma uygulamalarını etkilemeden WhatsApp sohbetlerinde Gönder düğmesi yerine yeni satır <b>Enter</b> tuşunu gösterir.
    </td>
  </tr>
  <tr>
    <td valign="top" width="50%">
      <h4>🌍 20 Dünya Dili Desteği</h4>
      Yama ayarları, Türkçe dahil <b>20 yaygın dünya dilinde</b> cihaz dilinize otomatik uyum sağlar; tek dil yükleyen hafif katalog ve manuel dil seçici içerir.
    </td>
    <td valign="top" width="50%">
      <h4>⌫ Samsung Tarzı Pano Geri Silme (Backspace)</h4>
      Pano panelinin sağ alt köşesinde basılı tutunca tekrarlayan, açık/koyu temaya uyumlu yüzen Backspace düğmesi.
    </td>
  </tr>
  <tr>
    <td valign="top" width="50%">
      <h4>🖤 AMOLED Siyah Tema</h4>
      Karanlık Modda alt navigasyon çubuğuna kadar uzanan saf <code>#000000</code> arka plan, kömür grisi (<code>#141414</code>) tuşlar ve korunan <b>Material You</b> aksiyon tuşu vurguları. Frosted Glass kapalıyken otomatik devreye girer.
    </td>
    <td valign="top" width="50%">
      <h4>🔇 Rambler Mikrofon Bip Sesini Kapatma</h4>
      Sistem ses seviyesinden bağımsız olarak <b>Rambler</b> sesli yazma başlangıç/bitiş bip sesini tamamen susturur.
    </td>
  </tr>
  <tr>
    <td valign="top" width="50%">
      <h4>🗑️ Sabitlenmemiş Panoyu Tek Dokunuşla Temizle</h4>
      Pano başlığındaki yerel çöp kutusu simgesiyle tüm <b>sabitlenmemiş</b> öğeleri tek dokunuşla silerken sabitlenen öğeleri korur.
    </td>
    <td valign="top" width="50%">
      <h4>🚫 Enter'a Uzun Basınca Tek Elle Modu Engelle</h4>
      Normal Enter işlevini ve araç çubuğundaki Tek Elle düğmesini bozmadan Enter'a uzun basınca yanlışlıkla tek elle moda geçilmesini önler.
    </td>
  </tr>
  <tr>
    <td valign="top" width="50%">
      <h4>⌨️ Samsung Boşluk Tuşu Hareketleri ve 2D İmleç</h4>
      <b>3 farklı dil değiştirme modu</b> (Samsung One UI sabit döngü <code>1→2→3→4</code>, Gboard MRU veya 5 sn geri dönüşlü Serbest yön), uzun basarak hibrit <b>2D imleç kontrolü</b> ve isteğe bağlı <code>&lt; Dil &gt;</code> okları.
    </td>
    <td valign="top" width="50%">
      <h4>⚪ Araç Çubuğu Yuvarlak Çipleri</h4>
      Google'ın orijinal simgelerini koruyarak 3–8 üst araç çubuğu simgesinin arkasına Material You veya standart temaya uyumlu yuvarlak arka plan ekler (<code>⊞</code> düğmesi için bağımsız anahtar dahil).
    </td>
  </tr>
  <tr>
    <td valign="top" width="50%">
      <h4>📋 Samsung Pano (Tek Blok Modu)</h4>
      Kopyalanan metni Samsung Klavye gibi tek bir temiz blok halinde kaydeder — Gboard'un tek bir metni URL, telefon, tarih ve adres kartlarına bölmesini engeller.
    </td>
    <td valign="top" width="50%">
      <h4>🔵 Yeni Ayarlar Göstergesi ve Yenilikler Penceresi</h4>
      Okunmamış yeni bir seçenek varken üst düzey <b>Yamalar</b> satırında turkuaz nokta (<code>•</code>) gösterir ve canlı önizlemeli <b>Yenilikler</b> penceresi sunar.
    </td>
  </tr>
</table>

---

## 📸 Önizleme

### ✨ Keys Cafe Tarzı Görsel Efektler, Özel Sesler ve Öneri Stüdyosu

<p align="center">
  <img src="docs/assets/preview-key-effects-en.gif" alt="Keys Cafe tarzı Tuş Basma Görsel Efektleri" width="380"/>
</p>

<table>
  <tr>
    <td align="center" valign="top" width="25%">
      <img src="docs/assets/preview-key-effects-studio-keyboard.jpg" alt="Efekt Stüdyosu — Klavye" width="210"/><br/>
      <sub><b>Efekt Stüdyosu · Klavye</b> — 8 canlı alt katman efekti + bağımsız palet</sub>
    </td>
    <td align="center" valign="top" width="25%">
      <img src="docs/assets/preview-key-effects-studio-keycolor.jpg" alt="Efekt Stüdyosu — Tuş Rengi" width="210"/><br/>
      <sub><b>Efekt Stüdyosu · Tuş Rengi</b> — harflerin arkasında 6 tuş efekti + kendi paleti</sub>
    </td>
    <td align="center" valign="top" width="25%">
      <img src="docs/assets/preview-custom-sounds.jpg" alt="Özel Tuş Sesleri" width="210"/><br/>
      <sub><b>Özel Tuş Sesleri</b> — .zip paket içe aktarma, ses düzeyi &amp; otomatik susturma</sub>
    </td>
    <td align="center" valign="top" width="25%">
      <img src="docs/assets/preview-smooth-suggestions-studio.jpg" alt="Öneri Animasyonları Stüdyosu" width="210"/><br/>
      <sub><b>Öneri Animasyonları</b> — canlı önizlemeli 6 Keys Cafe tarzı animasyon</sub>
    </td>
  </tr>
</table>

### ⚡ Metin Kısayolları, Pano Backspace ve Tam Yedekleme (Açık / Koyu)

<table>
  <tr>
    <td align="center" valign="top" width="50%">
      <img src="docs/assets/preview-text-shortcuts-dark.jpg" alt="Metin Kısayolları Koyu" width="205"/>
      <img src="docs/assets/preview-text-shortcuts-light.jpg" alt="Metin Kısayolları Açık" width="205"/><br/>
      <sub><b>Metin Kısayolları</b> — Samsung tarzı kısayol listesi (Koyu &amp; Açık)</sub>
    </td>
    <td align="center" valign="top" width="50%">
      <img src="docs/assets/preview-text-shortcuts-add-dark.jpg" alt="Metin Kısayolu Ekle Koyu" width="205"/>
      <img src="docs/assets/preview-text-shortcuts-add-light.jpg" alt="Metin Kısayolu Ekle Açık" width="205"/><br/>
      <sub><b>Kısayol Ekle</b> — anlık kısayol ekleme penceresi (Koyu &amp; Açık)</sub>
    </td>
  </tr>
  <tr>
    <td align="center" valign="top" width="50%">
      <img src="docs/assets/preview-clipboard-backspace-dark.jpg" alt="Pano Backspace Koyu" width="205"/>
      <img src="docs/assets/preview-clipboard-backspace-light.jpg" alt="Pano Backspace Açık" width="205"/><br/>
      <sub><b>Pano Backspace</b> — basılı tutunca tekrarlayan yüzen silme düğmesi</sub>
    </td>
    <td align="center" valign="top" width="50%">
      <img src="docs/assets/preview-backup-result-dark.jpg" alt="Tam Yedekleme Koyu" width="205"/>
      <img src="docs/assets/preview-backup-result-light.jpg" alt="Tam Yedekleme Açık" width="205"/><br/>
      <sub><b>Tam Yedekleme &amp; Geri Yükleme</b> — yama ayarları, ses paketleri, kısayollar, sözlük &amp; sabitli pano</sub>
    </td>
  </tr>
</table>

### 🖤 AMOLED Siyah, Pano Temizleme ve Uyarlanabilir Araç Çubuğu Çipleri

<table>
  <tr>
    <td align="center" valign="top" width="50%">
      <img src="docs/assets/preview-amoled-black.jpg" alt="AMOLED Siyah Tema" width="420"/><br/>
      <sub><b>AMOLED Siyah Tema</b> — alt navigasyon çubuğuna uzanan saf <code>#000000</code> + kömür tuşlar &amp; Material You vurguları</sub>
    </td>
    <td align="center" valign="top" width="50%">
      <img src="docs/assets/preview-clipboard-clear-all.jpg" alt="Panoyu Tek Dokunuşla Temizle" width="420"/><br/>
      <sub><b>Sabitlenmemiş Panoyu Temizle</b> — sabitli öğeleri koruyarak tüm sabitlenmemiş öğeleri tek dokunuşla siler</sub>
    </td>
  </tr>
  <tr>
    <td align="center" valign="top" width="50%">
      <img src="docs/assets/preview-material-you-dark.jpg" alt="Material You Koyu" width="420"/><br/>
      <sub><b>Material You Koyu</b> — dinamik araç çubuğu çipleri + sabit ⊞ ve mikrofon</sub>
    </td>
    <td align="center" valign="top" width="50%">
      <img src="docs/assets/preview-material-you-light.jpg" alt="Material You Açık" width="420"/><br/>
      <sub><b>Material You Açık</b> — dinamik pastel çipler + beyaz ⊞ ve mikrofon</sub>
    </td>
  </tr>
</table>

### 📋 Samsung Pano ve Stok Gboard Karşılaştırması

<table>
  <tr>
    <td align="center" valign="top" width="50%">
      <img src="docs/assets/preview-clipboard-samsung.jpg" alt="Samsung Pano" width="420"/><br/>
      <sub><b>Samsung Pano</b> — kopyalanan metni tek bir temiz blok olarak saklar</sub>
    </td>
    <td align="center" valign="top" width="50%">
      <img src="docs/assets/preview-clipboard-google.jpg" alt="Stok Gboard Pano" width="420"/><br/>
      <sub><b>Stok Gboard</b> — tek bir kopyayı 4 ayrı karta böler (tam metin, tarih, sayı, konum)</sub>
    </td>
  </tr>
</table>

---

## ⚖️ OneGlassBoard ve Stok Gboard Karşılaştırması

| Özellik | **OneGlassBoard** | Stok Gboard |
| :--- | :---: | :---: |
| **Yerel Samsung One UI Buzlu Cam (`View.semSetBlurInfo`, Rootsuz)** | ✅ | ❌ |
| **Keys Cafe Tarzı Görsel Efektler (8 Alt Katman + 6 Tuş Rengi + HSV Seçici)** | ✅ | ❌ |
| **Özel Tuş Basma Sesleri (.zip Paketler, Ses Düzeyi, Otomatik Susturma, Yedek)** | ✅ | ❌ |
| **Canlı Görsel Stüdyolu 6 Öneri Şeridi Animasyonu** | ✅ | ❌ |
| **Samsung Boşluk Tuşu Kaydırma (3 Mod) + 2D İmleç + İmleç Perdesi** | ✅ | ❌ |
| **Büyük/Küçük Harf Duyarlı Metin Kısayolları** | ✅ | ❌ |
| **WhatsApp Enter Tuşu (Gönder yerine Yeni Satır)** | ✅ | ❌ |
| **AMOLED Saf `#000000` Tema (Navigasyon Çubuğu ve Material You Vurguları Dahil)** | ✅ | ❌ |
| **Samsung Pano (Tek Blok + Sabitlenmemişleri Temizle + Yüzen Backspace)** | ✅ | ❌ |
| **Rambler Mikrofon Bip Sesini Kapatma** | ✅ | ❌ |
| **Enter'a Uzun Basınca Tek Elle Modunu Engelleme** | ✅ | ❌ |
| **Uyarlanabilir Araç Çubuğu Yuvarlak Çipleri + `⊞` Dairesi** | ✅ | ❌ |
| **20 Dünya Dili (Türkçe Dahil) + Canlı Yenilikler Penceresi** | ✅ | ❌ |
| **Play Store Güncellemelerini Engelleme ve APKM Öncelikli Seçim** | ✅ | ❌ |
| **Seçilmiş Güçlü Upstream Özellikleri (YZ, Hesap Makinesi, Özel Temalar vb.)** | ✅ *(33 yama)* | ❌ |

---

## ⚡ Hızlı Kurulum (Morphe Manager)

1. **[Tek dokunuşla OneGlassBoard'u Morphe'a eklemek için buraya dokunun](https://morphe.software/add-source?github=EnesCevikdogan/OneGlassBoard)** — veya [Morphe Manager](https://github.com/MorpheApp/morphe-manager) → **Sources (Kaynaklar)** → **Add source** bölümüne şu adresi yapıştırın:
   ```text
   https://github.com/EnesCevikdogan/OneGlassBoard
   ```
2. Önerilen stok **Gboard `18.5.4` APKM Paketini** (`arm64-v8a`) seçin (Gelişmiş Sesle Yazma / `libdictation_jni.so` için APKM önerilir; tekil `.apk` de çalışır).
3. İstediğiniz yamaları seçin (stok Gboard'un yanına kurmak için **Package Rename** yamasını açık bırakın) ve **Patch**'e dokunun.
4. Yamalanan APK'yı kurun ve Android **Ayarlar → Sistem → Klavye** altından **OneGlassBoard**'u etkinleştirin.
5. Klavye ayarlarından **Yamalar → Klavye düzeni → Buzlu Cam** ekranını açıp aktif motorun **`Samsung SemBlurInfo`** olduğunu doğrulayın.
6. İsteğe bağlı olarak ADB üzerinden canlı Samsung bulanıklık teşhis loglarını izleyin:
   ```bash
   adb logcat -s GboardSamsungBlur
   ```

> [!TIP]
> **Yeni sürüme güncellerken:** Eski uygulamayı kaldırmak yerine yeni yamalanan APK'yı **doğrudan üzerine güncelleme olarak** kurun — sözlüğünüz, ses paketleriniz, metin kısayollarınız ve tüm tercihleriniz korunur.

> [!NOTE]
> **Uyumluluk:** **Gboard `18.5.4` APKM (`arm64-v8a`)** sürümünü hedefler. **Root veya Shizuku gerektirmez.** Samsung One UI 7 / 8 / 8.5 / 9 (Android 15/16+) cihazlarda `View.semSetBlurInfo` ile canlı bulanıklık sunar; diğer Android 12+ cihazlarda standart Cross-Window veya güvenli fallback yolunu kullanır.

---

## 🧩 Aktif Yama Kataloğu (42 Yama)

**9 Samsung/Keys Cafe özel yaması** + **33 geliştirilmiş upstream yama**. Detaylar için kategorileri açın:

<details>
<summary><b>✨ Samsung One UI ve Keys Cafe Deneyimi (9 özel yama)</b></summary>

- **Tuş Basma Görsel Efektleri** — Keys Cafe esinli 8 klavye alt katman efekti + 6 tuş rengi efekti, bağımsız paletler, HSV renk seçici ve canlı stüdyo önizlemesi.
- **Özel Tuş Basma Sesleri** — `.zip` ses paketi içe aktarma, ses düzeyi kaydırıcısı, stok tuş sesini susturma ve tam Yedekleme/Geri Yükleme desteği.
- **Akıcı Öneri Animasyonları** — Canlı önizleme stüdyolu 6 seçilebilir Keys Cafe tarzı öneri şeridi animasyonu.
- **Samsung Boşluk Tuşu Hareketleri** — 3 dil değiştirme modu, uzun basma ile **2D imleç kontrolü**, **Samsung tarzı «İmleç kontrolü» perdesi** (20 dil) ve isteğe bağlı `< Dil >` okları.
- **Metin Kısayolları** — Büyük/küçük harf duyarlı Samsung tarzı metin kısayolları, üst çubuk hapı ve Boşluk ile otomatik genişletme.
- **WhatsApp Enter Tuşu** — WhatsApp sohbetlerinde Gönder yerine yeni satır Enter tuşu.
- **Araç Çubuğu Yuvarlak Çipleri** — 3–8 üst araç çubuğu simgesi için uyarlanabilir dairesel arka plan + `⊞` düğmesi için ayrı anahtar.
- **Özel Uygulama Simgesi** — One UI simge sınırlarına uyumlu Açık/Koyu uyarlanabilir uygulama simgesi.
- **Play Store Güncellemelerini Engelle** — İsteğe bağlı (`varsayılan: kapalı`) maksimum `versionCode` (`2147483647`) yaması.

</details>

<details>
<summary><b>🎨 Temalar, Görünüm ve Düzen (12 yama)</b></summary>

- **Erişim Noktaları menü stili** — Yeni ve eski erişim noktaları menü stilleri arasında geçiş.
- **Emoji boyutunu değiştir** — Klavyedeki emoji boyutunu özelleştirme.
- **Özel Tema** — Özel ZIP temalarını ve Rboard deposundaki temaları içe aktarma.
- **Emoji, çıkartma ve GIF sekme sırası** — Alt sekmeleri sürükle-bırak ile yeniden sıralama.
- **Bölünmüş klavyeyi etkinleştir** — Bölünmüş klavye düzenini açma.
- **Buzlu Cam (Frosted Glass)** — **Rootsuz yerel Samsung One UI `View.semSetBlurInfo` adaptörü**, Android Cross-Window öncelik hattı, özel tema saydamlığı, kesintisiz navigasyon çubuğu, Yuvarlak Klavye Paneli köşe senkronu, Pil Tasarrufu / Saydamlık Azaltma korumaları, aktif motor teşhisi ve **AMOLED Siyah Tema** (`#000000` arka plan + `#141414` tuşlar).
- **Tuş Şekli Seçimi** — Tema detaylarında tuş şekli seçeneklerini açma.
- **Tuş Basma Titreşim Yoğunluğu Kontrolü** — Süre yerine titreşim yoğunluğu kontrolü.
- **Yuvarlak Klavye Paneli** — Klavye paneli üst ve alt köşe yarıçaplarını ayrı ayrı ayarlama.
- **Ayarlar Ana Sayfası Geçersiz Kılma** — Yeni ve eski Gboard ayar sayfaları arasında geçiş.
- **Üst Araç Çubuğu Öğe Sayısı** — Üst araç çubuğu simge sayısını ayarlama (3–8).
- **Klavyeyi Kapatmak İçin Aşağı Kaydır** — Öneri veya araç çubuğundan aşağı kaydırarak klavyeyi kapatma.

</details>

<details>
<summary><b>⌨️ Yazma, Düzenleme ve Klavye Araçları (9 yama)</b></summary>

- **Pano Özel Karakter Limiti** — Pano öğesi başına maksimum karakter sınırı.
- **Pano Geliştirmeleri** — **Samsung Pano** (tek blok modu), **Sabitlenmemişleri temizle düğmesi**, **yüzen Samsung Backspace**, uzatılmış saklama süresi, öğe limiti, önizleme satırları ve zaman damgaları.
- **Proaktif Önerileri Kapat** — Proaktif önerilerde kapatma düğmesi.
- **Özel Semboller** — Virgüle uzun basınca açılan özel semboller sekmesi.
- **Yüzen Web Araması** — Doğrudan Gboard içinden yüzen web sayfası açma.
- **Uzun Basma Düzenleme Kısayolları** — Tümünü Seç, Geri Al, Kopyala, Kes, Yapıştır, Yinele + **Enter uzun basma tek elle modunu kapatma**.
- **Hızlı Ekle (Quick Insert)** — Hızlı Ekle paneli ve araç çubuğu düğmesi.
- **Basit Hesap Makinesi** — Yazılan matematik ifadelerini öneri şeridinde anında hesaplama.
- **Araç Çubuğu Düzenleme Düğmeleri** — Araç çubuğu menüsüne Tümünü Seç, Kopyala, Kes ve Yapıştır ekleme.

</details>

<details>
<summary><b>🎙️ Dil, Yapay Zeka, Öneriler ve Ses (7 yama)</b></summary>

- **Yapay Zeka Yazma Araçları** — Tüm dillerde YZ yazma araçlarını etkinleştirme.
- **Gelişmiş Sesle Yazma** — Otomatik noktalama + **Rambler mikrofon bip sesini kapatma**.
- **Sözlükler ve Tahminler** — Kaynak sürümlerini (Pixel Delight dahil) seçme ve yüklü modelleri inceleme.
- **Satır İçi Otomatik Doldurma Önerileri** — Satır içi otomatik doldurma desteği.
- **Dil Bilgisi Denetleyicisi** — Metin düzeltme → Dil bilgisi denetimi.
- **Satır İçi Öneriler (Smart Compose)** — Akıllı Yazma önerileri.
- **Bluetooth Mikrofon Kullan** — Sesle yazma → Bluetooth mikrofon seçeneği.

</details>

<details>
<summary><b>🛡️ Paketleme, Güvenlik ve Araçlar (5 yama)</b></summary>

- **Gboard İmza Kontrolü Atlama** — Gboard imza beyaz liste kontrollerini atlama.
- **Yedekleme ve Geri Yükleme** — Yama ayarları, içe aktarılan ses paketleri, Metin Kısayolları, kişisel sözlük, sabitli pano ve stok Gboard ayarlarını 13 modüllü JSON olarak dışa/içe aktarma.
- **Geliştirici Seçenekleri** — Yerelleştirilmiş Geliştirici Seçenekleri ve Flag Düzenleyici.
- **Gizli Mod Anahtarı** — Pano gizlilik kontrolleriyle araç çubuğu Gizli Mod düğmesi.
- **Paket Yeniden Adlandırma** — Özel Android paket adı ve uygulama adı (varsayılan uygulama adı: `OneGlassBoard`, varsayılan paket adı: `gboardsamsung.com.google.android.inputmethod.latin`).

</details>

---

## 🛠️ Derleme ve Doğrulama

Yerel derleme için `~/.gradle/gradle.properties` dosyasında `read:packages` yetkili GitHub Packages kimlik bilgileriniz (`gpr.user` ve `gpr.key`) tanımlı olmalıdır:

```bash
./gradlew :extensions:extension:testDebugUnitTest :patches:test :patches:buildAndroid generatePatchesList
```

Üretilen Morphe yama paketi `patches/build/libs/patches-<versiyon>.mpp` yolunda oluşturulur.

---

## 📜 Köken ve Lisans

- **Orijinal upstream:** Jason Wu (`jasonwu1994`) tarafından geliştirilen [jasonwu1994/Gboard-patches](https://github.com/jasonwu1994/Gboard-patches) tabanlıdır.
- **GboardSamsung downstream:** [vortexnode](https://github.com/vortexnode) tarafından geliştirilen [vortexnode/GboardSamsung](https://github.com/vortexnode/GboardSamsung).
- **OneGlassBoard fork:** [EnesCevikdogan](https://github.com/EnesCevikdogan) tarafından geliştirilen [EnesCevikdogan/OneGlassBoard](https://github.com/EnesCevikdogan/OneGlassBoard).
- **Lisans:** [GNU General Public License v3.0](LICENSE) (ayrıca bkz. [NOTICE](NOTICE)).
