# UYAP Editör, Android telefonda

[English below](#english)

UYAP Doküman ve Şablon Editörü'nü bir Android telefonda, telefonun içinde çalışan Arch Linux ARM'da
(proot, Wayland) çalıştırır. **Mobil imza ile imzalama çalışıyor.**

<img src="docs/screenshot.png" width="270" alt="Telefonda UYAP Doküman Editörü">

Editör masaüstü için yazılmış bir Java programı; telefonda kendi başına açılmaz, açılsa da ekrana
sığmaz ve parmakla kaydırılamaz. Bu depo şunları ekler:

- **Başlatıcı (`uyap-editor`)**: Editör için bir Xwayland açar, kapanınca onu da kapatır.
- **Ekrana sığdırma**: Editör penceresi her zaman ekranı doldurur; büyük diyaloglar küçültülüp ekrana
  geri getirilir. Telefon yan çevrilince editör de genişler.
- **Parmakla kaydırma (`UyapTouch`)**: Sayfanın, listelerin ve diyalogların üzerinde parmağı sürüklemek
  kaydırır, hızlı bir fiske biraz daha kaydırır. Dokunmak tıklamadır (çift dokunma da çalışır).
  Metin seçmek için parmağı yarım saniye kıpırdatmadan tutup sonra sürükleyin.
- **Sürüm ve dosya adı**: Pencerenin başlık çubuğu olmadığı için açık dosyanın adı ve editörün sürümü
  menü çubuğunun sağında gösterilir (ör. `isimsiz.UDF · v5.4.20`); uzun adlar ortadan kısaltılır, imzalı belgelerin önünde ✓ olur.
- **Kompakt mod**: Uygulama listesindeki "UYAP Doküman Editörü (kompakt)" editörü yarı boyutta açar;
  böylece şeridin tamamı ve sayfanın tüm genişliği sığar.

Editörün kendisi bu depoda **yoktur**: kurulum betiği onun en yeni sürümünü Adalet Bakanlığı'nın
sitesinden (uyap.gov.tr), yayınlandığı haliyle indirir.

## Kurulum

Telefonun Linux'unda (root olarak):

```sh
git clone https://github.com/Jeboaa/uyap-editor-android
cd uyap-editor-android
./install.sh
```

Sonra uygulama listesinden **UYAP Doküman Editörü**'nü açın ya da `uyap-editor` yazın.

- Java 11 (`jdk11-openjdk`) kurulur; eski bir `jre11-openjdk` varsa pacman onu değiştirmek için onay
  isteyebilir.
- Editörün başka bir sürümü için: `UYAP_URL=<zip adresi> ./install.sh`
- Kaldırmak için: `./uninstall.sh`

## Güncelleme

Kaldırıp yeniden kurmak gerekmez:

- **Editörün yeni sürümü** (UYAP yayınladığında): Editör her kapandığında, günde en fazla bir kez,
  uyap.gov.tr'de yeni sürüm olup olmadığına bakılır. Varsa indirilir, yalnızca editörün dosyaları
  değiştirilir ve telefona "UYAP Editör güncellendi" bildirimi gelir. Elle: `uyap-editor-update`
  (`--check` yalnızca bakar).
- **Bu deponun yenilikleri** (başlatıcı, parmakla kaydırma): `git pull && ./install.sh`

## İmza

- **Mobil imza**: çalışıyor.
- **USB e-imza (token)**: çalışmaz. proot içindeki Linux USB cihazlarına ulaşamaz ve akıllı kart
  sürücülerinin ARM sürümü yoktur.

## Kullanım

```sh
uyap-editor                     # yeni doküman
uyap-editor sablon              # şablon editörü
uyap-editor dosya.udf           # bir dosyayı aç
UYAP_COMPACT=1 uyap-editor      # yarı boyut, şeridin tamamı sığar
UYAP_SCALE=2 uyap-editor        # iki kat büyük
```

Belgeler `~/.uki` içinde açılır. Uzun bir telefon görüşmesi sırasında Android arka plandaki Linux'u
kapatabilir: önemli işlerde sık sık **Ctrl+S** ile kaydedin.

## Test edildiği yer

[Omalauncher](https://github.com/SimonSchubert/omalauncher) içindeki Arch Linux ARM, Samsung Galaxy
telefon, UYAP Editör 5.4.19 ve 5.4.20. Wayland ve Xwayland olan başka proot ortamlarında (Termux + proot-distro
Arch) da çalışması beklenir; Java 11 ve Xwayland olan başka dağıtımlarda `install.sh`'deki paket
adlarını değiştirmek gerekir.

## Lisans

Bu depodaki betikler ve `UyapTouch.java` MIT lisanslıdır. UYAP Editör, Adalet Bakanlığı'na aittir ve
kendi koşullarıyla dağıtılır; bu depo onu içermez.

---

## English

Runs the UYAP Document and Template Editor (Turkey's court system document editor) on an Android phone,
in the Arch Linux ARM that runs inside it (proot, Wayland). **Signing with mobile signature (mobil imza)
works.**

The editor is a desktop Java (Swing) program: on a phone it doesn't start on its own, and when it does
it doesn't fit the screen and can't be scrolled with a finger. This repository adds:

- **A launcher (`uyap-editor`)** that starts a rootful Xwayland for the editor and closes it afterwards.
- **Fitting to the screen**: the editor window always fills the screen; oversized dialogs are shrunk and
  moved back on screen. Turning the phone sideways widens the editor.
- **Finger scrolling (`UyapTouch`)**: an event queue in front of the editor turns a finger drag over the
  page, lists and dialogs into scrolling, with momentum after a flick. A tap is a click (double taps
  work); to select text, hold still for half a second, then drag.
- **Version and file name**: there's no title bar, so the open file and the editor's version are shown at
  the right end of the menu bar (e.g. `isimsiz.UDF · v5.4.20`); long names are shortened in the middle, and signed documents get a ✓.
- **Compact mode**: "UYAP Doküman Editörü (kompakt)" opens the editor at half size, on an X screen at the
  phone's full pixels, so the whole ribbon and page width fit.

The editor itself is **not** in this repository: `install.sh` downloads it from the Ministry of Justice's
site (the newest version on uyap.gov.tr), as they publish it.

### Install

As root in the phone's Linux:

```sh
git clone https://github.com/Jeboaa/uyap-editor-android
cd uyap-editor-android
./install.sh
```

Then open **UYAP Doküman Editörü** from the app list, or run `uyap-editor`. `./uninstall.sh` removes it.

### Updating

No uninstall needed. Each time the editor closes (at most once a day) the launcher checks uyap.gov.tr for
a newer version; if there is one it's downloaded, only the editor's own files are swapped, and a phone
notification says so. By hand: `uyap-editor-update` (`--check` only looks). For this repository's own
changes: `git pull && ./install.sh`.

### Signing

- Mobile signature (mobil imza): works.
- USB e-signature tokens: don't. Linux under proot can't reach USB devices, and the smart-card drivers
  have no ARM build.

### License

The scripts and `UyapTouch.java` are MIT licensed. The UYAP Editor belongs to the Turkish Ministry of
Justice and is distributed under its own terms; this repository doesn't contain it.
