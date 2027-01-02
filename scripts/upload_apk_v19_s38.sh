#!/bin/bash
# upload_apk_v19_s38.sh — sube la APK v1.9_s38 (zip) a qu.ax y verifica byte-a-bit.
set -eu
KIT=/home/z/my-project/download/GAME-001_ShellB4
STAMP=$(date +%Y%m%d_%H%M%S)
cd /tmp && rm -f apk_v19_zip.zip && zip -q -j apk_v19_zip.zip "$KIT/GAME001_ShellB4_v1.9_s38.apk" "$KIT/INSTRUCCIONES.md" 2>/dev/null || zip -q -j apk_v19_zip.zip "$KIT/GAME001_ShellB4_v1.9_s38.apk"
SHA_LOCAL=$(sha256sum /tmp/apk_v19_zip.zip | cut -d' ' -f1)
echo "SHA-256 zip local : $SHA_LOCAL"
RESP=$(curl -sS -m 560 -A "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36" -e "https://qu.ax/" -F "files[]=@/tmp/apk_v19_zip.zip" https://qu.ax/upload.php)
echo "$RESP" > /home/z/my-project/scripts/logs/quax_apk_v19_upload.json
URL=$(echo "$RESP" | python3 -c 'import json,sys; print(json.load(sys.stdin)["files"][0]["url"])')
ID=$(echo "$URL" | sed 's|https://qu.ax/||')
echo "ID: $ID URL: $URL"
curl -sS -m 560 -L -A "Mozilla/5.0" -e "https://qu.ax/$ID" "https://qu.ax/x/$ID.zip" -o /tmp/apk_v19_descarga.zip
SHA_REM=$(sha256sum /tmp/apk_v19_descarga.zip | cut -d' ' -f1)
echo "SHA-256 zip remoto: $SHA_REM"
cmp -s /tmp/apk_v19_zip.zip /tmp/apk_v19_descarga.zip && echo "VERIFICACION : byte-a-bit IDENTICO" || { echo "VERIFICACION : DIFIERE"; exit 1; }
echo "EXPIRES: $(echo "$RESP" | python3 -c 'import json,sys; print(json.load(sys.stdin)["files"][0]["expires"])') (epoch)"
