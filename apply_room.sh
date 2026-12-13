#!/data/data/com.termux/files/usr/bin/bash
# Run from the root of your ClusterCat repo (after unzipping this package over it).
set -e
cd "$(dirname "$0")"
rm -f app/src/main/java/com/example/game/RoomCatalog.kt \
      app/src/main/java/com/example/ui/components/RoomArt.kt \
      app/src/main/java/com/example/ui/screens/RoomEditor.kt \
      app/src/main/java/com/example/ui/components/ExtraPartDrawers.kt
git add -A
git commit -m "Painted room, side-view cats, 4 level-unlocked beds, cat carrier, room variants, new music" || true
git pull --rebase origin main || true
git push origin main
echo "Pushed. Watch the Actions tab for the build."
