#pragma once

#include <stdint.h>
#include <time.h>

// Reine Zeitberechnungen ohne Hardware. Als constexpr lassen sie sich beim Kompilieren pruefen.

// Liest zwei Ziffern oder liefert -1.
constexpr int parseTwoDigits(const char* s) {
    if (s[0] < '0' || s[0] > '9' || s[1] < '0' || s[1] > '9') return -1;
    return (s[0] - '0') * 10 + (s[1] - '0');
}

// Liest einen Date-Header wie "Mon, 28 Dec 2026 19:03:36 GMT". Liefert 0, wenn er nicht passt.
constexpr time_t parseHttpDate(const char* s) {
    int length = 0;
    while (s[length] != '\0') length++;
    if (length != 29 || s[26] != 'G' || s[27] != 'M' || s[28] != 'T') return 0;

    const char* months = "JanFebMarAprMayJunJulAugSepOctNovDec";
    int month = 0;
    for (int i = 0; i < 12; i++) {
        if (s[8] == months[i * 3] && s[9] == months[i * 3 + 1] && s[10] == months[i * 3 + 2]) month = i + 1;
    }
    const int day = parseTwoDigits(s + 5);
    const int century = parseTwoDigits(s + 12);
    const int yearOfCentury = parseTwoDigits(s + 14);
    const int hour = parseTwoDigits(s + 17);
    const int minute = parseTwoDigits(s + 20);
    const int second = parseTwoDigits(s + 23);
    if (month == 0 || day < 1 || day > 31 || century < 20 || yearOfCentury < 0 || hour < 0 || hour > 23
        || minute < 0 || minute > 59 || second < 0 || second > 60) {
        return 0;
    }

    // Tage seit 1970. Das Jahr beginnt hier im Maerz, damit der Schalttag am Ende liegt.
    const int64_t year = century * 100 + yearOfCentury - (month <= 2 ? 1 : 0);
    const int64_t dayOfYear = (153 * (month + (month > 2 ? -3 : 9)) + 2) / 5 + day - 1;
    const int64_t days = year * 365 + year / 4 - year / 100 + year / 400 + dayOfYear - 719468;
    return days * 86400 + hour * 3600 + minute * 60 + second;
}

// Sekunden ab t, bis die Uhr das naechste Vielfache des Intervalls erreicht, plus Zuschlag.
constexpr uint32_t secondsUntilNext(time_t t, uint32_t intervalSeconds, uint32_t delaySeconds) {
    return intervalSeconds - (uint32_t)(t % intervalSeconds) + delaySeconds;
}
