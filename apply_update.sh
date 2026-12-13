#!/bin/bash
# Removes files from the old version that no longer exist (copying a zip over a repo never deletes anything).
rm -f app/src/main/java/com/example/ui/components/CatPartDrawers.kt
rm -f clustercat-firebase-removal.zip
echo "old files removed"
