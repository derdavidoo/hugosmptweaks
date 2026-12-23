# HugoSMP Tweaks

HugoSMP Tweaks für Fabric und Minecraft Java 26.4.1 zeigt Teleportanfragen an, blendet Spieler am Spawn aus und ermöglicht schnelle Einkäufe über ein konfigurierbares Shop-Rad.

## Installation

Installiere Fabric Loader 0.20.1, [Fabric API 0.170.0 für 26.4.1](https://modrinth.com/mod/fabric-api/version/ePTbzLyF) und [YACL 3.9.12 für Fabric 26.4](https://modrinth.com/mod/yacl/version/f3Fh91cl). Ersetze die bisherige Hauptmod in `mods` durch `tweaks/build/libs/hugosmp-tweaks-0.2.jar`.

## Stückpreise

Bei Stapeln zeigt der Tooltip unter dem Gesamtpreis oder Warenwert den Betrag pro Item. In Mod Menu lassen sich beide Anzeigen und ihre Geldfarben einstellen.

## Shop-Rad

1. Öffne **Mod Menu → HugoSMP Tweaks → Einstellungen → Shop-Rad**. Das Rad startet leer. Die acht Plätze sind von oben im Uhrzeigersinn nummeriert.
2. Wähle je Platz einen Artikel und eine Menge von 1 bis 1000. Du kannst denselben Artikel mehrfach mit verschiedenen Mengen eintragen. Mit **Leer** entfernst du einen Eintrag. Speichere deine Änderungen.
3. Halte im Spiel **R** gedrückt. Ziehe die Maus auf einen belegten Abschnitt. **Beim Loslassen über dem markierten Artikel startet der Kauf ohne weitere Rückfrage.** Abbrechen kannst du mit **Esc** oder durch Loslassen in der Mitte, auf einem leeren Platz oder außerhalb des Rads. Die Taste ist unter **Steuerung → Tastenbelegung → HugoSMP Tweaks** änderbar.

Das Rad enthält die 27 protokollierten Artikel aus Nether, Ausrüstung und Essen. Der Star-Shop bleibt außen vor. Das Rad sendet `/shop` auf dem aktuell verbundenen Server. Es gibt noch keine Adressprüfung.

Die Mod prüft die Menüstruktur, die Item-IDs und die Shop-Markierung. Sie liest den aktuellen Stückpreis aus der Kategorie. Der Kauf erfolgt zum aktuellen Serverpreis, ohne konfiguriertes Preislimit. Die Mod prüft vor dem Kauf, ob der Gesamtpreis dazu passt. Für die Mengenauswahl verwendet sie die Tasten für ±1, ±10 und das Setzen auf eine volle Stackgröße. Beim Wechsel wartet sie auf das neue Menü und liest die gewählte Menge am Kaufbutton ab. Die berechnete Menge muss ins Inventar passen.

Während des automatischen Kaufs bleiben die Shopfenster verborgen. Die Mod sperrt die Bewegungstasten einschließlich Springen, Sprinten und Schleichen und verhindert das Umsehen mit der Maus. Sobald der Kauf abgeschlossen ist, abbricht oder die Wartezeit abläuft, kannst du dich wieder bewegen und umsehen. Ein bereits gesendeter Kauf lässt sich nicht rückgängig machen.

Jeder Kauf wird nur einmal ausgelöst. Die Mod schließt das Fenster erst, wenn die Gesamtzahl des gewählten Artikels im Spielerinventar um die bestellte Menge gestiegen ist. Bei fehlender Bestätigung wird der Kauf nicht wiederholt. Prüfe in diesem Fall dein Inventar vor einem weiteren Versuch.

## Spieler am Spawn ausblenden und stummschalten

Öffne **Mod Menu → HugoSMP Tweaks → Einstellungen → Spawn**. Beide Schalter sind unabhängig voneinander und standardmäßig aktiviert. Minecraft-Spielgeräusche bleiben unverändert.

- **Spieler am Spawn ausblenden** blendet das Spielermodell inklusive Ausrüstung, Namensschild und Schatten aus.
- **Proximity-Voicechat stummschalten** setzt optional [Simple Voice Chat](https://modrinth.com/mod/simple-voice-chat/version/yAnufIxa) voraus. Stimmen geladener Spieler im Bereich werden lokal stummgeschaltet. Gruppenchat, Mikrofon und persönliche Lautstärkewerte bleiben unverändert. Die Liste stummgeschalteter Sprecher wird pro Client-Tick aktualisiert.

Unter **Ausnahmen für Anzeige und Voicechat** kannst du mit **+** je einen Profilnamen oder eine UUID mit Bindestrichen hinzufügen. Speichere die Änderungen. Groß- und Kleinschreibung sind egal. Lass Rang und Clan weg und behalte einen führenden Punkt beim Profilnamen bei. Eine UUID bleibt auch nach einer Namensänderung gültig.

In der Oberwelt zählt ausschließlich die Position des anderen Spielers. Innerhalb von X −96 bis 104 und Z −146 bis 54 einschließlich Rand greifen die aktivierten Filter auf allen Höhen, auch wenn du selbst außerhalb stehst. Die Serveradresse wird noch nicht geprüft. Der Filter gilt daher auf allen Servern.

Die Mod überspringt die Darstellung anderer Spieler einschließlich Namensschild, Ausrüstung und Schatten. Sie verändert weder Kollisionen noch die Tablist. Das eigene Modell bleibt sichtbar. Für die Lobby-NPCs aus dem Log reicht eines der folgenden Merkmale, um die Entity sichtbar zu lassen.

- Scoreboard-Team `npc`
- Formatierungscodes im Rohprofilnamen oder fehlender Profilname
- UUID endet auf `-0000-000000000000`

Die Prüfung läuft lokal ohne externe Profilsuche. Neue NPC-Formate können eine Anpassung erfordern.

## TPA und TPAHere

Beide Anfragetypen erscheinen oben rechts als Minecraft-Toast. Bei **TPA** (mintgrün) kommt der andere Spieler zu dir. Bei **TPAHere** (orange) teleportierst du dich zu ihm. Nach dem Einschieben hast du zehn Sekunden Zeit, die Anfrage mit **H** anzunehmen. Die Taste lässt sich unter **Steuerung → Tastenbelegung → HugoSMP Tweaks** ändern. Über das optionale Mod Menu erreichst du den YACL-Schalter für das Feature.

Eine neue Anfrage ersetzt die vorherige. Die Taste gilt nur für den aktuellen Toast im Spiel bei eingeblendetem HUD und geschlossenen Menüs. Die Mod schließt ihn auch bei einer passenden manuellen Antwort oder beim Trennen der Verbindung.

### Erkennung

Der Parser wertet eingehende Fabric-Spielnachrichten (`GAME`) außerhalb der Actionbar aus. Die erste Zeile muss mit `[HugoSMP] ` beginnen und den Absendernamen als eigenständigen Namen enthalten. Der Parser folgt den vererbten Klickaktionen der sichtbaren Textteile. Es müssen genau zwei unterschiedliche Aktionen vom Typ `run_command` vorhanden sein.

- `/tpaccept <Spieler> <Typ>`
- `/tpdeny <Spieler> <Typ>`

Der Typ muss in beiden Befehlen übereinstimmen und entweder `tpa` oder `tpahere` sein.

Beide Befehle müssen denselben Namen verwenden (1 bis 16 Zeichen aus A–Z, a–z, 0–9 und Unterstrich). Die Reihenfolge der Schaltflächen, Übersetzungen, Hover-Texte und Farben sind egal. Die Mod baut den Annahmebefehl selbst auf und sendet ihn erst nach Tastendruck. Die Erkennung verwendet das Nachrichtenformat ohne Prüfung der Serveradresse.

## Bauen

Mit JDK 25 und `.\gradlew.bat :tweaks:build` entsteht die Mod unter `tweaks/build/libs/`.
