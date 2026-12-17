#!/usr/bin/env bash
# Fails if the APK asks for any permission that is not on the allow-list below.
#
# Why: the product promise is that the keyboard cannot reach the internet because
# it declares no network permission (SECURITY.md rules 1 and 6). Android grants
# INTERNET to a sideloaded app without asking the user, so a single added line in
# a manifest (ours or a library's) would break the promise silently. This check
# reads the permissions of the built APK itself, after all manifests are merged.
#
# Adding a permission to ALLOWED is a security decision: it needs a SECURITY.md
# review first, never a quick fix to make the build pass.
#
# Usage: check-apk-permissions.sh path/to/app.apk
set -euo pipefail

apk="${1:?usage: $0 path/to/app.apk}"

ALLOWED=(
  # Added by AndroidX core for runtime-registered receivers. Declared by the app
  # itself with signature protection, so only this app can hold it.
  "com.hushkeyboard.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION"
)

aapt2="${AAPT2:-}"
if [ -z "$aapt2" ]; then
  bt="$(ls -d "${ANDROID_HOME:?ANDROID_HOME is not set}"/build-tools/*/ | sort -V | tail -n 1)"
  aapt2="${bt}aapt2"
fi

dump="$("$aapt2" dump permissions "$apk")"
echo "$dump"

# Lines look like: uses-permission: name='android.permission.INTERNET' [maxSdkVersion='..']
# (also uses-permission-sdk-23:). Keep only the permission name.
requested="$(printf '%s\n' "$dump" | sed -nE "s/^uses-permission(-sdk-23)?: name='([^']+)'.*/\2/p" | sort -u)"

bad=0
while IFS= read -r perm; do
  [ -z "$perm" ] && continue
  ok=0
  for a in "${ALLOWED[@]}"; do
    if [ "$perm" = "$a" ]; then ok=1; break; fi
  done
  if [ "$ok" -eq 0 ]; then
    echo "::error::APK requests a permission that is not on the allow-list: $perm"
    bad=1
  fi
done <<< "$requested"

if [ "$bad" -ne 0 ]; then
  echo "Permission check FAILED. See .github/scripts/check-apk-permissions.sh."
  exit 1
fi
echo "Permission check passed: no permission outside the allow-list."
