Elections Mod 0.7.5 — split source archive instructions

The complete source tree is divided into seven ZIP parts. Each part contains no more than 100 files and preserves the original project folder structure.

1. Download every part: 01 through 07.
2. Extract all seven ZIP files into the same empty destination folder.
3. When Windows asks to merge directories, choose Yes/Keep existing. Files are partitioned between parts; they are not overlapping multi-volume fragments.
4. Open the extracted project folder (the one containing build.gradle and gradlew) in your IDE, or upload its contents to the root of the GitHub repository.
5. Run GitHub Actions -> Build mod.

The full archive is elections_mod-0.7.5-source-full.zip. This split set has the same file contents as the full archive.

Validation note: Java 17 data-package compile and standalone data/scheduling smoke checks passed. The full ForgeGradle/JUnit build could not be executed in the preparation environment because services.gradle.org could not be resolved. No JAR is included.
