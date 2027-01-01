#!/usr/bin/env bash
# Assina o APK com a chave fixa do Qualifica, para um APK novo atualizar o instalado sem desinstalar.
# Usado pelo build.yml. A chave vem dos segredos do repositorio em CHAVE_B64 (arquivo PKCS12 em base64) e CHAVE_SENHA.
# Sem a chave fixa o script FALHA: APK com chave temporaria e nome oficial
# enganaria quem baixa, porque nao atualiza o app instalado.
set -euo pipefail
erro() { echo "::error::$1"; exit 1; }

[ $# -eq 1 ] || erro "Uso: assinar-apk.sh <arquivo.apk>"
APK=$1
[ -f "$APK" ] || erro "APK nao encontrado: $APK"
[ -n "${ANDROID_HOME:-}" ] || erro "ANDROID_HOME nao definido"
RAIZ=$(cd "$(dirname "$0")/.." && pwd)
# Prefere o build-tools 36.0.0, o mesmo do compileSdk/targetSdk 36;
# sem ele, usa o mais novo instalado.
if [ -x "$ANDROID_HOME/build-tools/36.0.0/apksigner" ]; then
  FERRAMENTAS="$ANDROID_HOME/build-tools/36.0.0"
else
  FERRAMENTAS=$(ls -d "$ANDROID_HOME"/build-tools/*/ 2>/dev/null | sort -V | tail -1 || true)
  [ -n "$FERRAMENTAS" ] || erro "Nenhum build-tools instalado em $ANDROID_HOME/build-tools"
  FERRAMENTAS=${FERRAMENTAS%/}
fi
TMP=$(mktemp -d)
trap 'rm -rf "$TMP"' EXIT

if [ -n "${CHAVE_B64:-}" ] && [ -n "${CHAVE_SENHA:-}" ]; then
  printf %s "$CHAVE_B64" | tr -d '[:space:]' | base64 -d > "$TMP/chave.p12" || erro "ANDROID_KEYSTORE_BASE64 nao e um base64 valido: copie o valor inteiro de novo"
elif [ -n "${CHAVE_B64:-}${CHAVE_SENHA:-}" ]; then
  erro "So um dos segredos esta cadastrado: precisa de ANDROID_KEYSTORE_BASE64 e ANDROID_KEYSTORE_PASSWORD"
else
  erro "Segredos da chave fixa nao cadastrados (ANDROID_KEYSTORE_BASE64 e ANDROID_KEYSTORE_PASSWORD): sem eles nao sai APK oficial"
fi

"$FERRAMENTAS/apksigner" sign --ks "$TMP/chave.p12" --ks-key-alias qualifica --ks-pass env:CHAVE_SENHA --key-pass env:CHAVE_SENHA "$APK" \
  || erro "Nao foi possivel assinar: confira os dois segredos"
"$FERRAMENTAS/apksigner" verify --print-certs "$APK" > "$TMP/certificado.txt"
DIGITAL=$(grep -m1 "certificate SHA-256 digest" "$TMP/certificado.txt" | awk '{print $NF}')
echo "Chave fixa, certificado SHA-256: $DIGITAL"
ESPERADA=$(tr -d ':[:space:]' < "$RAIZ/android/assinatura.sha256" | tr 'A-F' 'a-f')
[ "$DIGITAL" = "$ESPERADA" ] || erro "A chave dos segredos nao e a do Qualifica (android/assinatura.sha256)"
# Mantido vazio para compatibilidade com quem lia a saida antiga.
echo "sufixo=" >> "${GITHUB_OUTPUT:-/dev/null}"
