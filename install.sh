#!/bin/bash
# Installs the UYAP Doküman / Şablon Editörü on Arch Linux ARM running on an Android phone (proot, Wayland),
# with a launcher that fits it to the phone's screen and turns finger drags into scrolling.
#
# The editor itself is not in this repository: it's downloaded from the Ministry of Justice's site each
# time, as they publish it.
#
#   sudo ./install.sh            (no sudo needed when you're root, as in proot)
#   UYAP_URL=<zip> ./install.sh  another version of the editor's Linux zip
set -euo pipefail

URL=${UYAP_URL:-https://rayp.adalet.gov.tr/resimler/2/dosya/uyapeditor_5.4.19_amd64.zip}
SHA256=e58d667a7f0e3ba9448afb16de23220b23caf3debf4b5faeab1429d481acd572   # of the 5.4.19 zip
here=$(cd "$(dirname "$0")" && pwd)
jars=/usr/share/java/uyap-editor

[ "$(id -u)" = 0 ] || { echo "Run as root (sudo ./install.sh)." >&2; exit 1; }
command -v pacman >/dev/null || { echo "This script is for Arch Linux (pacman); see README for others." >&2; exit 1; }

echo "==> Packages: Java 11, Xwayland, xdotool, fonts"
# jdk11 (not only the jre) for javac, which builds the touch helper; it replaces jre11 if that's installed
pacman -S --needed --noconfirm jdk11-openjdk xorg-xwayland xdotool xorg-xdpyinfo ttf-dejavu fontconfig \
  libarchive shared-mime-info curl || {
  echo "If pacman reports a conflict with jre11-openjdk, run: pacman -S jdk11-openjdk (answer y), then this again." >&2
  exit 1
}
JDK=$(ls -d /usr/lib/jvm/java-11-* | head -1)

work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT

echo "==> Downloading the editor: $URL"
curl -fL --retry 3 --progress-bar -o "$work/uyap.zip" "$URL"
if [ -z "${UYAP_URL:-}" ]; then
  echo "$SHA256  $work/uyap.zip" | sha256sum -c --quiet - || { echo "Checksum mismatch: the download changed." >&2; exit 1; }
fi

echo "==> Unpacking"
mkdir -p "$work/zip" "$work/deb" "$work/root"
bsdtar -xf "$work/uyap.zip" -C "$work/zip"
deb=$(ls "$work"/zip/uyapeditor_*.deb | head -1)
[ -f "$deb" ] || { echo "No uyapeditor_*.deb in the zip." >&2; exit 1; }
bsdtar -xf "$deb" -C "$work/deb"
bsdtar -xf "$work"/deb/data.tar.* -C "$work/root"
src="$work/root/usr/share"

echo "==> Installing into $jars"
mkdir -p "$jars/touch"
install -m644 "$src"/UYAPEditor/*.jar "$jars/"
for d in "$src"/icons/hicolor/*/apps; do
  size=$(basename "$(dirname "$d")")
  for f in "$d"/*.png; do install -Dm644 "$f" "/usr/share/icons/hicolor/$size/apps/uyap-editor.png"; done
done
install -Dm644 "$src/mime/packages/udf.xml" /usr/share/mime/packages/uyap-udf.xml

echo "==> Building the touch helper"
install -m644 "$here/files/UyapTouch.java" "$jars/touch/"
"$JDK/bin/javac" -d "$jars/touch" "$jars/touch/UyapTouch.java"

echo "==> Launcher and menu entries"
install -Dm755 "$here/files/uyap-editor" /usr/local/bin/uyap-editor
for f in uyap-dokuman uyap-sablon uyap-dokuman-kompakt; do
  install -Dm644 "$here/files/$f.desktop" "/usr/share/applications/$f.desktop"
done
update-mime-database /usr/share/mime >/dev/null 2>&1 || true
command -v update-desktop-database >/dev/null && update-desktop-database -q /usr/share/applications || true
command -v gtk-update-icon-cache >/dev/null && gtk-update-icon-cache -q /usr/share/icons/hicolor || true

echo
echo "Done. Open \"UYAP Doküman Editörü\" from the app list, or run: uyap-editor [dokuman|sablon] [file.udf]"
