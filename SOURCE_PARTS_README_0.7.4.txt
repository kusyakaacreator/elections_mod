Elections Mod 0.7.4 — split source archive instructions

The complete source project is also provided as one FULL ZIP.
The split archive set contains the same project files in disjoint groups.

How to restore:
1. Download every part (01, 02, ...).
2. Create one empty project folder.
3. Extract every part into that same folder, allowing folders to merge.
4. Keep the original directory structure; do not extract each part into separate folders.
5. Open the resulting folder as a Gradle project in IntelliJ IDEA or upload it to GitHub.

Each part contains no more than 100 files. No part is independently buildable.

The base-mod source does not include the separate U.S. regional-map add-on changes.
The full ForgeGradle build and JUnit suite remain unverified because services.gradle.org
could not be resolved from the build environment. No JAR is included.
