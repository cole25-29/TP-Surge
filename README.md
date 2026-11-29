# TP Surge — GitHub browser build

This project can be compiled by GitHub Actions. No Java, Gradle, IDE, or command-line tools need to be installed on your computer.

## One-time setup

1. Create a GitHub repository in your browser.
2. Create a release in that repository with the tag **dmz-dependency**.
3. Upload your DragonMineZ 2.2.1 file, named exactly **dragonminez-2.2.1.jar**, as the release asset and publish the release. This is needed because the dependency JAR is about 78 MB, above GitHub's 25 MB browser upload limit for ordinary repository files.
4. Extract this project ZIP, open the extracted folder, and upload its contents (including the `.github` folder) to the repository's `main` branch. Do not upload the large DragonMineZ JAR into the repository itself.

## Build and download

1. Open the repository's **Actions** tab.
2. Select **Build TP Surge**.
3. Select **Run workflow** if it has not started automatically.
4. Wait for the run to finish successfully.
5. Open the completed run and download the **TP-Surge-build** artifact. It is a ZIP containing the compiled mod JAR.

## Important testing note

A successful compile only confirms that the source builds. It does not prove every DragonMineZ event hook behaves correctly in-game. Test in a backup world/server first. The source currently remains an unverified compatibility build.
