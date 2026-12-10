#!/bin/bash
# Installs the UYAP Doküman / Şablon Editörü on Arch Linux ARM running on an Android phone (proot, Wayland),
# with a launcher that fits it to the phone's screen and turns finger drags into scrolling.
#
# The editor itself is not in this repository: uyap-editor-update downloads the newest version from the
# Ministry of Justice's site, and later updates it in place (the launcher checks once a day).
# Running this again updates this repository's files (launcher, touch helper) the same way.
#
#   sudo ./install.sh            (no sudo needed when you're root, as in proot)
#   UYAP_URL=<zip> ./install.sh  another version of the editor's Linux zip
set -euo pipefail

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

mkdir -p "$jars/touch"
echo "==> Building the touch helper"
install -m644 "$here/files/UyapTouch.java" "$jars/touch/"
"$JDK/bin/javac" -d "$jars/touch" "$jars/touch/UyapTouch.java"

echo "==> Launcher and menu entries"
install -Dm755 "$here/files/uyap-editor" /usr/local/bin/uyap-editor
install -Dm755 "$here/files/uyap-editor-update" /usr/local/bin/uyap-editor-update
for f in uyap-dokuman uyap-sablon uyap-dokuman-kompakt; do
  install -Dm644 "$here/files/$f.desktop" "/usr/share/applications/$f.desktop"
done
echo "==> The editor itself, newest version from uyap.gov.tr"
/usr/local/bin/uyap-editor-update --force || exit 1

command -v update-desktop-database >/dev/null && update-desktop-database -q /usr/share/applications || true
command -v gtk-update-icon-cache >/dev/null && gtk-update-icon-cache -q /usr/share/icons/hicolor || true

echo
echo "Done ($(cat "$jars/VERSION")). Open \"UYAP Doküman Editörü\" from the app list, or run: uyap-editor [dokuman|sablon] [file.udf]"
