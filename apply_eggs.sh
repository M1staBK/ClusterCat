#!/data/data/com.termux/files/usr/bin/bash
set -e
for f in apply_fix.sh apply_update.sh apply_clean.sh apply_painted.sh apply_ink.sh apply_rooms.sh apply_squarebeds.sh apply_timers.sh; do rm -f "$f"; done
D=app/src/main/res/drawable-nodpi
rm -f $D/room_peach.jpg $D/room_cafe.jpg $D/room_spring.jpg $D/room_autumn.jpg
git add -A
git commit -m "Cats lay eggs by sleeping in beds, hatch at their bed, short timers, no cat shadows, new rooms/beds/flap

Co-Authored-By: Claude Sonnet 5.5 <noreply@anthropic.com>
Claude-Session: https://claude.ai/code/session_0183CHtcQVwsvvh4gLR5NiDx"
echo "DONE. Next: git pull --rebase origin main then git push origin main"
