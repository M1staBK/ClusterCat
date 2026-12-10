#!/usr/bin/env bash
# Run from the root of your ClusterCat repo (the folder that has .git and app/)
set -u

if [ ! -d .git ] || [ ! -d app ]; then
  echo "Run this from the ClusterCat repo root (needs .git and app/)."
  exit 1
fi

PATTERN='firebase|google[-._]services|googleServices|play[-._]services[-._]auth|playServicesAuth'

echo "== 1. Removing Firebase lines from Gradle files =="
find . -type f \( -name '*.gradle' -o -name '*.gradle.kts' -o -name 'libs.versions.toml' \) \
  -not -path './.git/*' -not -path '*/build/*' | while read -r f; do
  if grep -qiE "$PATTERN" "$f"; then
    echo "edited: $f"
    sed -i -E "/$PATTERN/Id" "$f"
  fi
done

echo
echo "== 2. Deleting google-services.json =="
find . -name 'google-services.json' -not -path './.git/*' -print -delete

echo
echo "== 3. Remaining references in code (these still need to be rewritten) =="
grep -rniE "firebase|GoogleSignIn|default_web_client_id|com\.google\.android\.gms\.auth" \
  --include=*.kt --include=*.java --include=*.xml . \
  --exclude-dir=.git --exclude-dir=build || echo "none found"

echo
echo "== Done. Review with: git diff --stat =="
echo "Do NOT commit yet if step 3 listed any files."
