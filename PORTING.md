# KartelClient: plan integracji modułów 22MOD

## Cel

Rozwijamy KartelClient jako osobny, niezależnie nazwany mod Fabric. Zachowujemy branding KartelClient i nie używamy nazwy ani logo 22MOD/22MC. Kod źródłowy 22MOD jest punktem odniesienia do portowania funkcji, a nie gotowym drop-inem dla obecnej wersji gry.

## Stan techniczny

- Docelowa wersja KartelClient: Minecraft 26.4.1, Java 25, Fabric.
- Źródłowy projekt 22MOD: Minecraft 1.21.4, 1.21.8, 1.21.11, 26.2 i 26.3.
- Źródło zawiera 298 plików Java: GUI (39), mixiny (96), funkcje (32), HUD (27), kompatybilność (17), replay (14), efekty (9), czat (8), kosmetyki (8), Spotify (7), sieć (7), menu (7), optymalizacja (5), dźwięk (4), konfiguracja (3), kolory (2), drag-and-drop (2) i klasa startowa.
- Wersja 26.4.1 nie występuje w macierzy wersji źródłowego projektu. Nie wolno zakładać zgodności API bez kompilacji i testów.

## Kolejność portowania

1. **Fundament:** konfiguracja, rejestr modułów, kategorie, ustawienia, skróty klawiszowe i bezpieczne zapisywanie konfiguracji.
2. **GUI:** menu kategorii, wyszukiwanie, przełączniki, ekrany ustawień i responsywne skalowanie.
3. **HUD:** wspólny system elementów, edytor przeciągania, skala, pozycje i reset.
4. **HUD informacyjny:** FPS, koordynaty, CPS, keystrokes, armor status, potion effects, cooldowns, saturation, scoreboard.
5. **Appearance:** gamma, fog, particles, clear water/lava, held item position, name tags i player trails.
6. **Combat (wizualne/informacyjne):** crosshair, hit effects, hit particles, damage tint, hit sounds, totem counter, shield status i sword percentage.
7. **Tools:** waypoints, slot lock, quick messages, zoom, freelook, resource-pack tools, disconnect confirmation i quick connect.
8. **Zaawansowane:** replay, Discord presence, Spotify integration i funkcje sieciowe, po osobnym audycie prywatności i zależności.

## Zasady portowania

- Nie kopiować w ciemno mixinów ani klas zależnych od API 26.3.
- Każdy etap musi przejść GitHub Actions dla Minecraft 26.4.1, a następnie test uruchomienia klienta.
- Moduły, które nie przeszły portu, nie mogą być pokazywane jako działające przełączniki.
- Nie przenosić tokenów, danych kont, sekretów ani niepotrzebnych połączeń z usługami 22MOD.
- Zachować oryginalne wymagane informacje o autorze i dołączać licencję źródła przy dystrybucji kodu pochodnego.
- KartelClient pozostaje osobnym projektem i nie jest oficjalnym wydaniem 22MOD.

## Źródło

Kod bazowy: https://github.com/Neoszzz8/22MOD-source  
Projekt docelowy: https://github.com/Neoszzz8/KartelClient  
Licencja kodu źródłowego: PolyForm Noncommercial 1.0.0 (plik `LICENSE-22MOD`).
