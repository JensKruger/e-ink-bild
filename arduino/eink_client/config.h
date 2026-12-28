#pragma once

#include <Arduino.h>

// Reihenfolge = Prioritaet. Pro Zyklus bekommt jeder Server hoechstens einen Versuch.
struct ServerConfig {
    const char* host;
    uint32_t intervalSeconds;  // Pause, solange dieser Server zuletzt geantwortet hat
    bool deepSleep;            // Pause im Deep Sleep statt wach im WLAN
};

constexpr ServerConfig SERVERS[] = {
    {"192.168.178.24", 10, false},      // Debugbetrieb am Strom
    {"192.168.178.43", 30 * 60, true},  // Akkubetrieb an der Wand
};
constexpr int SERVER_COUNT = sizeof(SERVERS) / sizeof(SERVERS[0]);

constexpr uint16_t SERVER_PORT = 9001;
constexpr char IMAGE_PATH[] = "/image.bin";

// Gilt, solange noch nie ein Server geantwortet hat: erst schnell, nach der Debugseite sparsam.
constexpr ServerConfig NEVER_CONNECTED = {nullptr, 10, false};
constexpr ServerConfig NEVER_CONNECTED_GAVE_UP = {nullptr, 30 * 60, true};

constexpr uint8_t FAILED_CYCLES_UNTIL_DEBUG_PAGE = 2;

constexpr uint32_t WIFI_TIMEOUT_MS = 15000;
constexpr int32_t CONNECT_TIMEOUT_MS = 2000;
constexpr uint16_t READ_TIMEOUT_MS = 5000;
constexpr uint32_t NTP_TIMEOUT_MS = 3000;

constexpr char TIMEZONE[] = "CET-1CEST,M3.5.0,M10.5.0/3";
constexpr char NTP_SERVER_1[] = "fritz.box";
constexpr char NTP_SERVER_2[] = "pool.ntp.org";
