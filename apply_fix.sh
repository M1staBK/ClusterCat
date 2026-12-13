#!/data/data/com.termux/files/usr/bin/bash
# Run from the ClusterCat repo root (the folder that contains .git), after unzipping this package into it.
set -e
cd "$(dirname "$0")"
[ -d .git ] || { echo "ERROR: run this inside your ClusterCat repo (folder with .git)"; exit 1; }

# Dead leftover from the old part system (nothing references it any more)
rm -f app/src/main/java/com/example/ui/components/ExtraPartDrawers.kt
rm -f app/src/main/java/com/example/ui/components/CatPartDrawers.kt

git add -A
git commit -m "Fix build: CatEntity has no name (use species name), drop dead drawers, show errors in CI"
git push origin main
echo "Pushed. Watch: https://github.com/M1staBK/ClusterCat/actions"
