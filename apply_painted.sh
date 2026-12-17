#!/data/data/com.termux/files/usr/bin/bash
set -e
rm -f apply_rooms2.sh apply_rooms.sh apply_room.sh apply_fix3.sh
git add -A
git commit -m "Back to the painted rooms (keeps the new cats, eggs, storage and hatch screen)" || true
echo "DONE. Next: git pull --rebase origin main  then  git push origin main"
