#!/data/data/com.termux/files/usr/bin/bash
set -e
# remove files from older versions that no longer exist
rm -f app/src/main/java/com/example/game/RoomCatalog.kt \
      app/src/main/java/com/example/ui/components/RoomArt.kt \
      app/src/main/java/com/example/ui/screens/RoomEditor.kt \
      app/src/main/java/com/example/ui/components/ExtraPartDrawers.kt \
      app/src/main/res/drawable-nodpi/room_purple.jpg
git add -A
git commit -m "Portrait UI, hybrid cats (head/body/tail), mutations, storage, shop, new rooms and music" || true
echo "DONE. Now run: git pull --rebase origin main"
