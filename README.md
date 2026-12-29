# Bernd Stream TV 0.1 - Fire OS

Android-Quellprojekt mit M3U-URL-Import, Sendergruppen, Favoriten und einfacher Live-Wiedergabe. **Nicht auf einem Fire TV getestet.** Xtream Codes, EPG, VOD und Aufnahmen sind noch nicht implementiert. Nur Streams nutzen, für die eine Berechtigung vorliegt.

## APK ohne PC über GitHub Actions bauen

1. Auf [github.com](https://github.com) anmelden und ein **privates** Repository `bernd-stream-tv` mit Branch `main` erstellen.
2. Den Inhalt dieses ZIP-Archivs (nicht das ZIP selbst) ins Hauptverzeichnis des Repositorys hochladen. Wichtig: `.github/workflows/build-apk.yml` muss genau an dieser Stelle liegen. Über GitHubs **Add file > Upload files** können die Projektdateien hochgeladen werden. Falls der mobile Browser versteckte Ordner nicht hochlädt, die Workflow-Datei über **Add file > Create new file** mit dem Pfad `.github/workflows/build-apk.yml` anlegen und ihren Inhalt aus dem ZIP übernehmen.
3. Im Repository **Actions > Fire TV APK bauen > Run workflow** auswählen. Beim ersten Upload auf `main` startet der Build möglicherweise bereits automatisch.
4. Nach erfolgreichem Build den Lauf öffnen und unter **Artifacts** die Datei `Bernd-Stream-TV-APK` herunterladen. ZIP entpacken, darin liegt `app-debug.apk`.
5. Die APK auf einen **Fire-OS-basierten** Fire TV Stick übertragen und installieren, etwa per ADB oder kompatiblem Installer. Installation aus unbekannten Quellen gegebenenfalls für den Installer erlauben.

Der Build verwendet GitHub Actions (Ubuntu), Java 17, Gradle 8.9, Android Gradle Plugin 8.6.1 und Android SDK 35. Für den Cloud-Build wird kein Windows-PC benötigt. Die Debug-APK ist automatisch zum Testen signiert, nicht für eine Store-Veröffentlichung gedacht.

**Hinweis:** Fire TV Geräte mit Vega OS können keine Android-APK aus diesem Projekt installieren. Die Wiedergabe nutzt Android VideoView und unterstützt nicht jedes IPTV-Streamformat. Zugangsdaten in M3U-URLs nicht in öffentliche Repositories oder Screenshots kopieren.

## Fehlerbehebung

- **Actions nicht sichtbar:** Prüfen, ob der Workflow unter `.github/workflows/build-apk.yml` liegt und GitHub Actions für das Repository aktiviert sind.
- **Build fehlgeschlagen:** Den roten Build-Schritt öffnen und Fehlermeldung prüfen.
- **APK installiert, Stream läuft nicht:** Streamformat und Erreichbarkeit prüfen. Ein erweiterter Media3-Player ist für eine spätere Version vorgesehen.
