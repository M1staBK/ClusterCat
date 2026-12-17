#!/data/data/com.termux/files/usr/bin/bash
set -e
git add -A
git commit -m "New ocean and attic art, swimming fish, painted beds, loading screen, hatch fix, clean floors" || echo "nothing new to commit"
echo "DONE. Next: git pull --rebase origin main then git push origin main"
