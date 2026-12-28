# E-Ink-Bild

Ein Java-Server zeichnet ein Bild, ein XIAO ePaper EE04 mit 7,5"-Display (800x480, schwarz/weiß) holt es ab und zeigt es an.

| Server | Zweck | Abfrage |
|---|---|---|
| `192.168.178.24` | Debugbetrieb am PC, Display am Strom | alle 10 s |
| `192.168.178.43` | Docker, Display mit Akku an der Wand | alle 30 min, dazwischen Deep Sleep |

Der Client fragt in jedem Zyklus zuerst .24, dann .43, jeweils höchstens einmal. Antwortet zwei Zyklen lang niemand, zeigt er eine Debugseite.

## Server

`EinkApplication` in der IDE starten (Java 25), dann:

- <http://localhost:9001>: Vorschau im Browser, lädt das Bild alle 10 s neu (im Netz auch über `192.168.178.24:9001` und `192.168.178.43:9001`)
- <http://localhost:9001/image.bin>: Daten für das Display (48.000 Bytes, 1 Bit pro Pixel, MSB links, 1 = schwarz)

Der Bildinhalt entsteht in `ImageRenderer`. Damit das Display den PC erreicht, muss Port 9001 in der Windows-Firewall offen sein.

## Docker

Bauen und starten am PC, im Ordner `docker`:

```powershell
docker compose up -d --build
```

Für .43 das Image als Datei bauen:

```powershell
.\docker\build.ps1 -Save
```

`docker/e-ink-bild.tar` und `docker/docker-compose.yml` auf .43 kopieren und dort ausführen:

```sh
docker load -i e-ink-bild.tar
docker compose up -d
```

## Client flashen

1. `arduino/eink_client/secrets.example.h` nach `secrets.h` kopieren und WLAN-Daten eintragen.
2. `arduino/eink_client/eink_client.ino` in der Arduino IDE öffnen. Benötigt werden die Bibliothek `Seeed_GFX2` 1.0.0 und der ESP32-Core 3.3.11. Mit Core 4.0.0 lässt sich die Bibliothek nicht kompilieren.
3. Board `XIAO_ESP32S3_PLUS` wählen und hochladen.

Im Deep Sleep ist der USB-Port nicht sichtbar. Dann BOOT gedrückt halten, kurz RESET drücken und hochladen.

Adressen, Port, Intervalle und Timeouts stehen in `config.h`.
