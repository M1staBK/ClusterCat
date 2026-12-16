#!/data/data/com.termux/files/usr/bin/bash
set -e
git rm -f --ignore-unmatch apply_room.sh apply_rooms.sh apply_fix3.sh >/dev/null 2>&1 || true
rm -f apply_room.sh apply_rooms.sh
git add -A
git commit -m "Fix build: Color cannot be vararg in ArtCore gradient helpers" || true
echo "DONE. Next: git pull --rebase origin main  then  git push origin main"
