#!/data/data/com.termux/files/usr/bin/bash
set -e
rm -f apply_room.sh apply_rooms.sh apply_fix3.sh apply_rooms2.sh.bak
git add -A
git commit -m "Hand-drawn ink rooms with clutter, carrier storage, rarity part circles, egg tap fix, rush confirm" || true
echo "DONE. Next: git pull --rebase origin main  then  git push origin main"
