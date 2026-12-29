#pragma once

#include <Arduino.h>

// Reihenfolge = Prioritaet. Pro Zyklus bekommt jeder Server hoechstens einen Versuch.
struct ServerConfig {
    const char* host;
    uint32_t intervalSeconds;  // Pause, solange dieser Server zuletzt geantwortet hat
    bool deepSleep;            // Schlafen und zum naechsten Vielfachen des Intervalls aufwachen, z. B. zur vollen Stunde
};

constexpr ServerConfig SERVERS[] = {
    {"192.168.178.24", 10, false},      // Debugbetrieb am Strom
    {"192.168.178.43", 60 * 60, true},  // Akkubetrieb an der Wand, immer zur vollen Stunde
};
constexpr int SERVER_COUNT = sizeof(SERVERS) / sizeof(SERVERS[0]);

constexpr uint16_t SERVER_PORT = 9001;
constexpr char IMAGE_PATH[] = "/image.bin";

// Gilt nach einem Neustart, bis der erste Server antwortet.
constexpr ServerConfig SEARCHING = {nullptr, 10, false};

constexpr uint8_t FAILED_CYCLES_UNTIL_DEBUG_PAGE = 2;

// Beide gelten nur fuer Server mit Deep Sleep.
constexpr uint32_t WAKE_DELAY_SECONDS = 30;  // Etwas nach der vollen Stunde, weil die Uhr im Schlaf ungenau geht
constexpr uint32_t RETRY_SECONDS = 5 * 60;   // Pause nach dem ersten Fehlversuch

constexpr uint32_t WIFI_TIMEOUT_MS = 15000;
constexpr int32_t CONNECT_TIMEOUT_MS = 2000;
constexpr uint16_t READ_TIMEOUT_MS = 5000;

constexpr char TIMEZONE[] = "CET-1CEST,M3.5.0,M10.5.0/3";