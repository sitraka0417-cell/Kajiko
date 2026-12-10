# Kajy Frais MVola

App Android natif (Java): kajy frais Airtel Money -> MVola.

## Hahazoana ny APK (GitHub Actions)
1. Mamorona repository vaovao ao amin'ny GitHub.
2. Ampidiro ao ny votoatin'ity dossier ity (ao amin'ny racine), anisan'izany `.github/workflows/build.yml`.
3. Sokafy ny tab **Actions** > **Build APK**. Raha tsy mandeha ho azy: **Run workflow**.
4. Rehefa maitso, alaivo ny **KajyFraisMVola-apk** ao amin'ny **Artifacts**.
5. Unzip, dia installena ny `app-debug.apk` (ekeo ny "sources inconnues").

Hanova frais: `app/src/main/java/mg/kajy/fraismvola/Kajy.java` (jereo koa ny texte
momba ny fetra ao amin'ny `res/layout/activity_main.xml`).

Fanamarihana: debug APK ity. Mety hiova ny signature isaky ny build, ka
esory aloha ny version taloha vao mametraka ny vaovao.
