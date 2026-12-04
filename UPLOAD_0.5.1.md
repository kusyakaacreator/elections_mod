# Uploading source update 0.5.1 to GitHub

The three ZIP files are split by project folder. Extract all three archives into the **same project directory**, allowing folders to merge and files to be placed at their original paths:

- Part 1: Gradle wrapper/configuration, GitHub Actions workflow and project documentation.
- Part 2: `src/main/java` and `src/test/java`.
- Part 3: `src/main/resources` (language files, flags, portraits and mod metadata).

Then open the merged project directory and upload the **contents** to the root of the existing GitHub repository. Keep paths such as `.github/workflows/...`, `src/main/java/...` and `src/main/resources/...`. Do not upload the ZIP files themselves, and do not place the `src` folder inside another nested `src` folder.

After committing, open **Actions → latest workflow run → Build mod**. If the run fails, copy the first compiler error and its file/line number.
