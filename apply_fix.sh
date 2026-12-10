#!/data/data/com.termux/files/usr/bin/bash
set -euo pipefail

ROOT="$(cd "$(dirname "$0")" && pwd)"
cd "$ROOT"

if [ ! -d ".git" ]; then
  echo "ERROR: Run this from the ClusterCat repository root (the folder containing .git)."
  exit 1
fi

mkdir -p .github/workflows
cp ".github/workflows/main.yml" ".github/workflows/main.yml.new"
mv ".github/workflows/main.yml.new" ".github/workflows/main.yml"

# The existing Deno workflow is what currently fails: it lints a Node.js test
# file as Deno code. This Android project should use the Android CI workflow.
if [ -f ".github/workflows/deno.yml" ]; then
  rm ".github/workflows/deno.yml"
  echo "Removed obsolete Deno workflow."
fi

echo
echo "Android workflow installed."
echo "Next run:"
echo "  git status"
echo "  git add .github/workflows/main.yml .github/workflows/deno.yml"
echo '  git commit -m "ci: add Android debug APK build workflow"'
echo "  git push origin main"
