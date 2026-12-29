// Holt ein 800x480-Schwarzweissbild vom Server und zeigt es an.
// Board: XIAO_ESP32S3_PLUS auf XIAO ePaper Display Board EE04, Bibliothek: Seeed_GFX2

#include <HTTPClient.h>
#include <Seeed_GFX.h>
#include <WiFi.h>
#include <driver/gpio.h>
#include <sys/time.h>
#include <time.h>

#include "board/boards/XIAO_ePaper_Boards.h"
#include "driver/epaper/Driver_UC8179.h"
#include "panel/Panel_EPaper.h"
#include "panel/configs/Seeed_Panel_Configs.h"

#include "clock_utils.h"
#include "config.h"
#include "secrets.h"

constexpr int IMAGE_WIDTH = 800;
constexpr int IMAGE_HEIGHT = 480;
constexpr size_t IMAGE_BYTES = IMAGE_WIDTH * IMAGE_HEIGHT / 8;
constexpr int NO_SERVER = -1;
const int PANEL_ENABLE_PIN = Config_XIAO_ePaper_EE04_Board::pins().enable;

enum class FetchResult { NewImage, Unchanged, Failed };

Seeed_GFX display;
uint8_t imageBuffer[IMAGE_BYTES];
String serverErrors[SERVER_COUNT];

// Uebersteht Deep Sleep, aber keinen Neustart: Danach beginnt die Serversuche von vorn,
// und das Bild wird neu gezeichnet.
RTC_DATA_ATTR int lastServer = NO_SERVER;
RTC_DATA_ATTR char shownEtag[80] = "";
RTC_DATA_ATTR uint8_t failedCycles = 0;
RTC_DATA_ATTR bool debugPageShown = false;
RTC_DATA_ATTR time_t lastSuccess = 0;

// Zeitpunkt der letzten Antwort oder des letzten Fehlversuchs, ab da zaehlt die Pause.
uint32_t pauseStartMs = 0;
time_t pauseStartTime = 0;

// ---------- Zeit ----------

bool isTimeValid(time_t t) {
    return t > 1700000000;
}

String formatTime(time_t t) {
    if (!isTimeValid(t)) return "unbekannt";
    struct tm local;
    localtime_r(&t, &local);
    char text[24];
    strftime(text, sizeof(text), "%d.%m.%Y %H:%M:%S", &local);
    return text;
}

// Stellt die Uhr nach dem Date-Header des Servers. Nach dessen Uhr ist auch das Bild gezeichnet.
void setClock(const String& httpDate) {
    const time_t serverTime = parseHttpDate(httpDate.c_str());
    if (!isTimeValid(serverTime)) return;
    const timeval now = {serverTime, 0};
    settimeofday(&now, nullptr);
}

void startPause() {
    pauseStartMs = millis();
    pauseStartTime = time(nullptr);
}

// ---------- Netzwerk ----------

bool connectWifi() {
    if (WiFi.status() == WL_CONNECTED) return true;

    WiFi.disconnect();
    WiFi.begin(WIFI_SSID, WIFI_PASSWORD);
    const uint32_t start = millis();
    while (WiFi.status() != WL_CONNECTED) {
        if (millis() - start > WIFI_TIMEOUT_MS) {
            Serial.println("WLAN: keine Verbindung");
            return false;
        }
        delay(50);
    }
    Serial.printf("WLAN: verbunden, IP %s\n", WiFi.localIP().toString().c_str());
    return true;
}

bool readImage(HTTPClient& http) {
    NetworkClient* stream = http.getStreamPtr();
    if (!stream) return false;
    size_t received = 0;
    const uint32_t start = millis();
    while (received < IMAGE_BYTES && millis() - start < READ_TIMEOUT_MS) {
        const int available = stream->available();
        if (available > 0) {
            const size_t wanted = min((size_t)available, IMAGE_BYTES - received);
            const int count = stream->read(imageBuffer + received, wanted);
            if (count > 0) received += count;
        } else if (!stream->connected()) {
            break;
        } else {
            delay(1);
        }
    }
    return received == IMAGE_BYTES;
}

// Genau ein Versuch. Bei NewImage steht das Bild in imageBuffer und sein ETag in newEtag.
FetchResult fetchImage(int server, String& newEtag) {
    HTTPClient http;
    http.setReuse(false);
    http.setConnectTimeout(CONNECT_TIMEOUT_MS);
    http.setTimeout(READ_TIMEOUT_MS);
    http.begin(SERVERS[server].host, SERVER_PORT, IMAGE_PATH);

    const char* headers[] = {"ETag", "Date"};
    http.collectHeaders(headers, 2);
    if (shownEtag[0] != '\0') http.addHeader("If-None-Match", shownEtag);

    FetchResult result = FetchResult::Failed;
    const int code = http.GET();
    if (code == HTTP_CODE_OK || code == HTTP_CODE_NOT_MODIFIED) {
        setClock(http.header("Date"));
        startPause();  // Schon hier, damit Laden und Zeichnen nicht ueber die volle Stunde hinausschieben.
    }
    if (code == HTTP_CODE_NOT_MODIFIED) {
        result = FetchResult::Unchanged;
    } else if (code == HTTP_CODE_OK) {
        if (http.getSize() != (int)IMAGE_BYTES) {
            serverErrors[server] = "falsche Bildgroesse: " + String(http.getSize());
        } else if (!readImage(http)) {
            serverErrors[server] = "Bild unvollstaendig";
        } else {
            newEtag = http.header("ETag");
            result = FetchResult::NewImage;
        }
    } else if (code == HTTPC_ERROR_CONNECTION_REFUSED) {
        serverErrors[server] = "nicht erreichbar";
    } else if (code == HTTPC_ERROR_READ_TIMEOUT) {
        serverErrors[server] = "Timeout";
    } else if (code < 0) {
        serverErrors[server] = http.errorToString(code);
    } else {
        serverErrors[server] = "HTTP " + String(code);
    }
    http.end();

    Serial.printf("%s: %s\n", SERVERS[server].host,
                  result == FetchResult::NewImage    ? "neues Bild"
                  : result == FetchResult::Unchanged ? "unveraendert"
                                                     : serverErrors[server].c_str());
    return result;
}

// ---------- Anzeige ----------

// display.begin<>() legt jedes Mal einen neuen Treiber an, dessen 48-KB-Puffer die Bibliothek
// nie freigibt. Deshalb nur einmal aufrufen und danach dasselbe Panel wieder einschalten.
bool beginDisplay() {
    const bool ok = display.hasPanel()
        ? display.panel().begin()
        : display.begin<Board_XIAO_ePaper_EE04, Config_Seeed_ePaper_7inch5_BW_UC8179>();
    if (!ok) {
        const GfxResult result = display.hasPanel() ? display.panel().lastResult() : display.lastResult();
        Serial.printf("Display: %s\n", result.message);
        return false;
    }
    display.fillScreen(TFT_WHITE);
    return true;
}

// Zeichnet den Puffer und schaltet das Panel danach stromlos. Das Bild bleibt stehen.
// Bewusst panel().end() statt display.end(): Letzteres wirkt nur beim ersten Mal.
bool showAndPowerOff() {
    const GfxResult result = display.panel().refresh();
    if (!result) Serial.printf("Display: %s\n", result.message);
    display.panel().end();
    Serial.printf("Freier Speicher: %u Bytes\n", (unsigned)ESP.getFreeHeap());
    return (bool)result;
}

bool showImage() {
    if (!beginDisplay()) return false;
    display.drawBitmap(0, 0, imageBuffer, IMAGE_WIDTH, IMAGE_HEIGHT, TFT_BLACK, TFT_WHITE);
    return showAndPowerOff();
}

String formatInterval(const ServerConfig& schedule) {
    const uint32_t seconds = schedule.intervalSeconds;
    if (schedule.deepSleep && seconds == 3600) return "zur vollen Stunde";
    return seconds < 120 ? "alle " + String(seconds) + " Sekunden" : "alle " + String(seconds / 60) + " Minuten";
}

// Trauriges Gesicht, Radius 80.
void drawSadFace(int x, int y) {
    for (int i = 0; i < 4; i++) display.drawCircle(x, y, 80 - i, TFT_BLACK);
    display.fillCircle(x - 28, y - 15, 8, TFT_BLACK);
    display.fillCircle(x + 28, y - 15, 8, TFT_BLACK);
    // Mund: Bogen mit haengenden Mundwinkeln
    for (int dx = -32; dx <= 32; dx++) display.fillCircle(x + dx, y + 30 + dx * dx / 60, 2, TFT_BLACK);
}

bool showDebugPage() {
    if (!beginDisplay()) return false;

    display.setTextColor(TFT_BLACK);
    display.setTextSize(4);
    display.drawString("Kein Server antwortet", 30, 30);
    display.drawFastHLine(30, 75, IMAGE_WIDTH - 60, TFT_BLACK);

    display.setTextSize(2);
    int y = 100;
    auto line = [&y](const String& text) {
        display.drawString(text.c_str(), 30, y);
        y += 32;
    };

    if (WiFi.status() == WL_CONNECTED) {
        line("WLAN:            " + String(WIFI_SSID) + " (" + String(WiFi.RSSI()) + " dBm)");
        line("Eigene IP:       " + WiFi.localIP().toString());
    } else {
        line("WLAN:            " + String(WIFI_SSID) + " - keine Verbindung");
    }
    y += 16;
    for (int i = 0; i < SERVER_COUNT; i++) {
        line(String(SERVERS[i].host) + ":" + SERVER_PORT + "  " + serverErrors[i]);
    }
    y += 16;
    line("Letzter Erfolg:    " + formatTime(lastSuccess));
    line("Letzter Server:    " + String(lastServer == NO_SERVER ? "noch keiner" : SERVERS[lastServer].host));
    line("Neuer Versuch:     " + formatInterval(currentSchedule()));

    drawSadFace(690, 330);

    return showAndPowerOff();
}

// ---------- Ablauf ----------

const ServerConfig& currentSchedule() {
    return lastServer == NO_SERVER ? SEARCHING : SERVERS[lastServer];
}

void onSuccess(int server, FetchResult result, const String& newEtag) {
    lastServer = server;
    failedCycles = 0;
    lastSuccess = time(nullptr);
    if (result != FetchResult::NewImage) return;

    // Schon vor dem Zeichnen zuruecksetzen: Klappt es nicht, soll der naechste Ausfall trotzdem erscheinen.
    debugPageShown = false;
    // Erst nach erfolgreichem Zeichnen merken, sonst wuerde ein Fehlversuch nie wiederholt.
    shownEtag[0] = '\0';
    if (showImage() && newEtag.length() < sizeof(shownEtag)) {
        strlcpy(shownEtag, newEtag.c_str(), sizeof(shownEtag));
    }
}

void onFailure() {
    if (failedCycles < 255) failedCycles++;
    if (failedCycles < FAILED_CYCLES_UNTIL_DEBUG_PAGE || debugPageShown) return;

    // Ohne ETag liefert der naechste erreichbare Server das Bild sicher neu.
    shownEtag[0] = '\0';
    debugPageShown = showDebugPage();
}

void runCycle() {
    if (connectWifi()) {
        for (int server = 0; server < SERVER_COUNT; server++) {
            String newEtag;
            const FetchResult result = fetchImage(server, newEtag);
            if (result != FetchResult::Failed) {
                onSuccess(server, result, newEtag);
                return;
            }
        }
    } else {
        for (String& error : serverErrors) error = "nicht versucht (kein WLAN)";
    }
    startPause();
    onFailure();
}

// Haelt die Versorgung des Panels im Deep Sleep sicher aus. Ohne Hold waere der Pin dort undefiniert.
void holdPanelPowerOff() {
    pinMode(PANEL_ENABLE_PIN, OUTPUT);
    digitalWrite(PANEL_ENABLE_PIN, LOW);
    gpio_hold_en((gpio_num_t)PANEL_ENABLE_PIN);
    gpio_deep_sleep_hold_en();
}

// Gibt den Pin nach dem Aufwachen wieder frei, sonst liesse sich das Panel nicht mehr einschalten.
void releasePanelPower() {
    pinMode(PANEL_ENABLE_PIN, OUTPUT);
    digitalWrite(PANEL_ENABLE_PIN, LOW);
    gpio_deep_sleep_hold_dis();
    gpio_hold_dis((gpio_num_t)PANEL_ENABLE_PIN);
}

uint32_t pauseSeconds(const ServerConfig& schedule) {
    if (!schedule.deepSleep) return schedule.intervalSeconds;
    if (failedCycles == 1) return RETRY_SECONDS;
    if (!isTimeValid(pauseStartTime)) return schedule.intervalSeconds;
    // Ist der Client zu frueh aufgewacht, ergibt das nur eine kurze Pause bis nach der vollen Stunde.
    return secondsUntilNext(pauseStartTime, schedule.intervalSeconds, WAKE_DELAY_SECONDS);
}

// Die Pause zaehlt ab der Antwort des Servers, die Zeit fuers Zeichnen ist also schon enthalten.
void waitForNextCycle() {
    const ServerConfig& schedule = currentSchedule();
    const uint32_t pauseMs = pauseSeconds(schedule) * 1000UL;
    const uint32_t elapsedMs = millis() - pauseStartMs;
    const uint32_t remainingMs = elapsedMs < pauseMs ? pauseMs - elapsedMs : 0;
    Serial.printf("Pause: noch %u s%s\n", (unsigned)(remainingMs / 1000),
                  schedule.deepSleep ? " (Deep Sleep)" : "");
    if (!schedule.deepSleep) {
        delay(remainingMs);
        return;
    }
    Serial.flush();
    WiFi.disconnect(true);
    WiFi.mode(WIFI_OFF);
    holdPanelPowerOff();
    esp_sleep_enable_timer_wakeup(remainingMs * 1000ULL);
    esp_deep_sleep_start();  // Kehrt nicht zurueck, danach laeuft setup() neu.
}

void setup() {
    releasePanelPower();
    Serial.begin(115200);
    setenv("TZ", TIMEZONE, 1);
    tzset();

    WiFi.persistent(false);
    WiFi.mode(WIFI_STA);
}

void loop() {
    runCycle();
    waitForNextCycle();
}
