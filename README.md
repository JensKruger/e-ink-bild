# E-Ink-Bild

Ein Java-Server zeichnet ein Bild, ein XIAO ePaper EE04 mit 7,5"-Display (800x480, schwarz/weiß) holt es ab und zeigt es an.

| Server | Zweck | Abfrage |
|---|---|---|
| `192.168.178.24` | Debugbetrieb am PC, Display am Strom | alle 10 s |
| `192.168.178.43` | Docker, Display mit Akku an der Wand | zur vollen Stunde, dazwischen Deep Sleep |

Der Client fragt in jedem Zyklus zuerst .24, dann .43, jeweils höchstens einmal. Wer zuletzt geantwortet hat, bestimmt das Intervall. Nach einem Neustart sucht er alle 10 s, bis ein Server antwortet. Antwortet zwei Zyklen lang niemand, zeigt er eine Debugseite. Sie wird pro Ausfall nur einmal gezeichnet.

An der Wand wacht er 30 s nach jeder vollen Stunde auf, damit die erste Wetterspalte immer die aktuelle Stunde ist. Nach einem ersten Fehlversuch versucht er es schon nach 5 min noch einmal. Seine Uhr stellt er bei jeder Antwort nach der Uhrzeit des Servers (`Date`-Header).

## Server

`EinkApplication` in der IDE starten (Java 25), dann:

- <http://localhost:9001>: Vorschau im Browser, lädt das Bild alle 10 s neu (im Netz auch über `192.168.178.24:9001` und `192.168.178.43:9001`)
- <http://localhost:9001/image.bin>: Daten für das Display (48.000 Bytes, 1 Bit pro Pixel, MSB links, 1 = schwarz)

Das Bild setzt `ImageRenderer` zusammen:

- **Wetter:** von [Open-Meteo](https://open-meteo.com/) (Daten unter CC BY 4.0, privat ohne API-Key), alle 15 Minuten neu. Der Ort steht in `application.properties`. Schlägt ein Abruf fehl, zeigt das Bild statt des Wetters `Fehler beim Abruf der Wetterdaten`, und der Server versucht es jede Minute neu.
- **Tropfen und Flocken:** 1 bis 4 je Stunde, bei Regen ab 0,1 / 0,5 / 2,5 / 5 mm, bei Schnee ab 0,1 / 0,5 / 1 / 2 mm (als Wasser gemessen, 1 mm sind grob 1 cm Neuschnee). Festgelegt in `WeatherIcons`. In der Vorschau der nächsten Tage sind es immer 2.
- **Ereignisse:** fest in `HardcodedEventProvider`, alle vier Wochen wiederkehrend. Eine andere Quelle muss nur `EventProvider` umsetzen.

Die Tests legen Beispielbilder für verschiedene Wetterlagen in `target/samples` ab. Die Schrift IBM Plex Sans liegt samt Lizenz (OFL 1.1) in `src/main/resources/fonts`.

Damit das Display den PC erreicht, muss Port 9001 in der Windows-Firewall offen sein.

## Docker

Bauen und starten am PC, im Ordner `docker`:

```powershell
docker compose up -d --build
```

Für .43 das Image als Datei bauen, ebenfalls im Ordner `docker`:

```powershell
.\build.ps1 -Save
```

`docker/e-ink-bild.tar` und `docker/docker-compose.yml` auf .43 kopieren und dort ausführen:

```sh
docker load -i e-ink-bild.tar
docker compose up -d
```

## Demomodus

Zwei Spring-Profile zeigen feste Beispieldaten. Das Datum im Bild ist ebenfalls fest, und es wird kein echtes Wetter abgerufen.

| Profil | Bild |
|---|---|
| `demo` | ein wilder Apriltag mit allen Arten von Wettersymbolen und Beispielereignissen |
| `demo-api-fehler` | dieselben Ereignisse, aber die Wetter-API ist nicht erreichbar |

Eingeschaltet werden sie über die Umgebungsvariable `SPRING_PROFILES_ACTIVE`:

- **IDE:** in der Startkonfiguration setzen
- **Docker:** in `docker-compose.yml` die passende Zeile einkommentieren und `docker compose up -d` ausführen. Zum Ausschalten wieder auskommentieren und den Befehl erneut ausführen.

## Client flashen

1. `arduino/eink_client/secrets.example.h` nach `secrets.h` kopieren und WLAN-Daten eintragen.
2. `arduino/eink_client/eink_client.ino` in der Arduino IDE öffnen. Benötigt werden die Bibliothek `Seeed_GFX2` 1.0.0 und der ESP32-Core 3.3.11. Mit Core 4.0.0 lässt sich die Bibliothek nicht kompilieren.
3. Board `XIAO_ESP32S3_PLUS` wählen und hochladen.

Im Deep Sleep ist der USB-Port nicht sichtbar. Dann BOOT gedrückt halten, kurz RESET drücken und hochladen.

Adressen, Port, Intervalle und Timeouts stehen in `config.h`.
