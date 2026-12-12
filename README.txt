ClusterCat - update notes

WHAT CHANGED
- Removed the Charms and Badges tabs/buttons from the home screen and Grimoire.
- Eggs are laid automatically (about every 12s while a slot is free) but NEVER open
  by themselves. A ready egg wobbles and waits until you tap it.
- 12 genre sets x 6 cats = 72 cats. Every cat has its own matching hat/outfit/tail/fur,
  so sets always match. Complete a set for Yarn.
- New drawing system (fur patterns, outfits, hats, tails), better eggs.
- Lobby room: new room scene + "Room" button to buy/change walls, floors, windows,
  posters, corner furniture and rugs (paid with Whiskers).
- Catnip Bills are now Yarn (new yarn icon).
- Old saves keep Whiskers/Yarn/streak; cats start fresh (new species system).

TERMUX
  unzip ClusterCat-update.zip   (into your repo folder, overwrite files)
  git add -A && git commit -m "Cat sets, room customization, auto-laid eggs" && git push origin main
