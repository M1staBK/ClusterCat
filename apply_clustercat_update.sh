#!/data/data/com.termux/files/usr/bin/bash
set -euo pipefail
cd "$(dirname "$0")"
if [ ! -d .git ]; then
  echo "ERROR: Run this script from the root of your ClusterCat Git repository."
  exit 1
fi

git add -A
if git diff --cached --quiet; then
  echo "No staged changes to commit."
else
  git commit -m "Add animated cats, carry box and room theme packs"
fi
git push origin main
echo "Pushed to origin/main. Check the GitHub Actions build before installing the APK."
