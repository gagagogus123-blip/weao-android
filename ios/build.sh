#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")"

if ! command -v xcodegen >/dev/null 2>&1; then
  echo "xcodegen is required: brew install xcodegen" >&2
  exit 1
fi

xcodegen generate

rm -rf build Payload WEAO-unsigned.ipa
xcodebuild \
  -project WEAO.xcodeproj \
  -scheme WEAO \
  -configuration Release \
  -sdk iphoneos \
  -derivedDataPath build \
  CODE_SIGNING_ALLOWED=NO \
  CODE_SIGNING_REQUIRED=NO \
  CODE_SIGN_IDENTITY="" \
  ONLY_ACTIVE_ARCH=NO \
  build

mkdir -p Payload
cp -R build/Build/Products/Release-iphoneos/WEAO.app Payload/
zip -qry WEAO-unsigned.ipa Payload

echo "Built ios/WEAO-unsigned.ipa"
echo "Sign it with Esign using your certificate."
