ClusterCat GitHub Actions fix

WHAT THIS PATCH DOES
- Replaces the empty .github/workflows/main.yml with an Android debug APK build.
- Removes .github/workflows/deno.yml because it currently fails by linting
  firestore.test.js as Deno code, even though it uses Node.js process.env.

IMPORTANT
- This is a workflow-only patch. It does not change your game/app source files.
- The workflow uses Gradle 9.3.1 directly because this repository currently
  has gradle/wrapper/gradle-wrapper.properties but no gradlew script.

TERMUX
1. Unzip this archive into the root of your existing ClusterCat repository.
2. Open Termux in that repository folder.
3. Run:
     bash apply_fix.sh
4. Then run the git commands printed by the script:
     git status
     git add .github/workflows/main.yml .github/workflows/deno.yml
     git commit -m "ci: add Android debug APK build workflow"
     git push origin main

After the push, open the repository's Actions tab. A successful build will
upload an artifact named ClusterCat-debug containing the APK.
