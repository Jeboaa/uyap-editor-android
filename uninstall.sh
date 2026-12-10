#!/bin/bash
# Removes what install.sh put in place. Packages (Java 11, Xwayland…) stay; remove them with pacman if
# nothing else needs them. Documents in ~/.uki stay too.
set -eu
[ "$(id -u)" = 0 ] || { echo "Run as root (sudo ./uninstall.sh)." >&2; exit 1; }
rm -rf /usr/share/java/uyap-editor
rm -f /usr/local/bin/uyap-editor /usr/local/bin/uyap-editor-update
rm -rf /var/cache/uyap-editor
rm -f /usr/share/applications/uyap-dokuman.desktop /usr/share/applications/uyap-sablon.desktop \
  /usr/share/applications/uyap-dokuman-kompakt.desktop
rm -f /usr/share/icons/hicolor/*/apps/uyap-editor.png
rm -f /usr/share/mime/packages/uyap-udf.xml
update-mime-database /usr/share/mime >/dev/null 2>&1 || true
echo "Removed."
