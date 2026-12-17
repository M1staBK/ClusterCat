#!/data/data/com.termux/files/usr/bin/bash
set -e
rm -f apply_painted.sh apply_rooms2.sh apply_rooms.sh apply_room.sh apply_fix3.sh
git add -A
git commit -m "Cleaned painted rooms (no smears), wall/floor variants, torn wall only in the attic, cat flap is The Void" || true
echo "DONE. Next: git pull --rebase origin main  then  git push origin main"
