#!/data/data/com.termux/files/usr/bin/bash
set -e
rm -f app/src/main/java/com/example/game/RoomCatalog.kt \
      app/src/main/java/com/example/ui/components/RoomArt.kt \
      app/src/main/java/com/example/ui/screens/RoomEditor.kt \
      app/src/main/res/drawable-nodpi/room_*.jpg
git add -A
git commit -m "Procedural rooms, decor slots with bonuses, rarer eggs, new cats and songs, fullscreen" || true
echo "DONE. Next: git pull --rebase origin main  then  git push origin main"
