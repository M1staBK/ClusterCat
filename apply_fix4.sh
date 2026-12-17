#!/data/data/com.termux/files/usr/bin/bash
set -e
for f in apply_fix.sh apply_update.sh apply_clean.sh apply_painted.sh apply_ink.sh apply_rooms.sh apply_squarebeds.sh apply_timers.sh apply_eggs.sh apply_beds.sh apply_audio.sh apply_teacup.sh; do rm -f "$f"; done
D=app/src/main/res/drawable-nodpi
rm -f $D/room_peach.jpg $D/room_cafe.jpg $D/room_spring.jpg $D/room_autumn.jpg
git add -A
git commit -m "Fix long-press detection build error, plus teacup bodies, volume sliders and bed updates

Co-Authored-By: Claude Sonnet 5.5 <noreply@anthropic.com>
Claude-Session: https://claude.ai/code/session_0183CHtcQVwsvvh4gLR5NiDx" || echo "nothing new to commit"
echo "DONE. Next: git pull --rebase origin main then git push origin main"
