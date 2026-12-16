<p align="center"><img src="docs/logo.svg" width="128" alt="Logo YF HUD"></p>

# YF HUD

**Zamień nieużywany smartfon w dedykowany komputer samochodowy.**

YF HUD to darmowa aplikacja na Androida, która zamienia starszy telefon w poziomy wyświetlacz samochodowy. Duże cyfry pokazują prędkość GPS. Po odłączeniu zasilania aplikacja mierzy czas postoju i zmianę poziomu baterii.

Inspiracją do stworzenia aplikacji były urządzenia takie jak YanBox GTM 2. Jeśli masz już telefon z GPS, uchwyt i ładowarkę samochodową, możesz dać smartfonowi drugie życie. YF HUD działa bez abonamentu.

**[Pobierz APK 0.7-beta (48 MiB)](https://github.com/MarianEloPL/yf-hud/releases/download/v0.7-beta/YF-HUD-0.7-beta.apk)** · [Wydanie i suma SHA-256](https://github.com/MarianEloPL/yf-hud/releases/tag/v0.7-beta) · [Historia zmian](CHANGELOG.md) · [Plan rozwoju](ROADMAP.md)

Android 10 lub nowszy. Wersje testowe sprawdzano na realme RMX3521 z Androidem 14.

![Licznik podczas wyszukiwania sygnału GPS z pływającym oknem Yanosika po prawej](docs/hud.png)

<details>
<summary>Zobacz diagnostykę GPS i historię postoju</summary>

![Panel GPS podczas oczekiwania na ustalenie pozycji, wersja 0.7](docs/gps.png)

![Podsumowanie ostatniego postoju, wersja 0.6](docs/parking.png)

Zrzuty pochodzą z wersji testowych. Pływający pasek po prawej należy do oddzielnie uruchomionego Yanosika.
</details>

## ✨ Funkcje i obsługa

| Element ekranu | Działanie |
|---|---|
| Licznik | Pokazuje prędkość GPS w km/h. Kreski oznaczają brak wiarygodnego pomiaru. |
| Maksymalna / Średnia | Dotknij, aby przełączyć statystykę. |
| GPS | Dotknij, aby sprawdzić liczbę satelitów, dokładność pozycji i dostępność mapy. |
| Bateria | Na postoju dotknij, aby zobaczyć historię do 10 postojów. Zmiana z 60% na 57% oznacza spadek o 3 punkty procentowe. |
| Przyciemnij | Zmienia jasność widoku na noc. |
| Yanosik | Otwiera osobno zainstalowaną aplikację. Małe okno HUD wymaga obsługi trybu obrazu w obrazie. |

## ⚙️ Automatyzacja

**[Pobierz 4 makra dla MacroDroid](https://github.com/MarianEloPL/yf-hud/releases/download/v0.7-beta/YF-HUD.category)** · [Import krok po kroku, zrzuty i test na postoju](AUTOMATYZACJA.md)

Jeśli masz już makra YF, pomiń import. Pakiet zawiera całą kategorię „Mapy & Nawigacja”. Android rozpoznaje plik na telefonie testowym. Import na czystej instalacji czeka na potwierdzenie.

Z pomocą MacroDroid telefon może wybudzić ekran i uruchomić Yanosika oraz YF HUD po włączeniu zapłonu, potrząśnięciu lub restarcie urządzenia. Po 5 minutach od odłączenia zasilania ekran może się wygasić. Reakcja na zapłon wymaga gniazda, które odcina zasilanie po wyłączeniu samochodu.

## 📱 Pierwsze uruchomienie

1. Pobierz plik YF-HUD-0.7-beta.apk z [wydania na GitHubie](https://github.com/MarianEloPL/yf-hud/releases/tag/v0.7-beta). Otwórz go w telefonie. Jeżeli Android wymaga zgody na instalację z tego źródła, po instalacji możesz ją cofnąć.
2. Otwórz YF HUD i przyznaj dostęp do dokładnej lokalizacji podczas używania aplikacji. Włącz GPS i poczekaj na ustalenie pozycji na otwartej przestrzeni.
3. Opcjonalnie zainstaluj [Yanosika](https://play.google.com/store/apps/details?id=pl.neptis.yanosik.mobi.android&hl=pl) i skonfiguruj [automatyczny start w MacroDroid](AUTOMATYZACJA.md).

Możesz też [zbudować aplikację w Windows](BUILD.md). APK podpisany lokalnym kluczem testowym nie przyjmie aktualizacji z kluczem publicznego wydania. Odinstalowanie usuwa lokalną historię postojów.

## 🗺️ Ograniczenia prędkości offline

APK zawiera dane z 14 grudnia 2026 r. dla województw **zachodniopomorskiego, pomorskiego i lubuskiego**.

Funkcja eksperymentalna. Znak pod prędkością pochodzi z lokalnej bazy OpenStreetMap. Przy przekroczeniu o 5–9 km/h obramowanie jest żółte, od 10 km/h czerwone. Kolory są umowne. Zawsze kieruj się znakami drogowymi.

Przy braku danych lub niepewnym dopasowaniu pojawia się „LIMIT —”. HUD wymaga dwóch zgodnych wyników i dokładności GPS do 15 m. Na drogach równoległych może wybrać błędny odcinek. Dane nie uwzględniają wszystkich ograniczeń tymczasowych, warunkowych ani zależnych od pojazdu. Mapy wymagają ręcznej aktualizacji.

## Prywatność i ograniczenia

YF HUD przetwarza pozycję lokalnie, nie zapisuje trasy i nie żąda uprawnienia do internetu. Historia postojów jest przechowywana w telefonie. Postój jest szacowany na podstawie odłączenia zasilania. Jeśli Android zakończy proces, czas może być przybliżony. Ustawienia prywatności innych aplikacji są niezależne.

To niezależny projekt bez oficjalnego powiązania z producentem Yanosika ani urządzeń YanBox. Yanosik i MacroDroid są opcjonalnymi aplikacjami innych dostawców. Ostrzeżenia głosowe i graficzne zapewnia Yanosik. Projekt nie zawiera tych aplikacji ani ich zasobów.

## Licencja

Kod YF HUD jest dostępny na [licencji MIT](LICENSE).

Dane mapowe © [OpenStreetMap contributors](https://www.openstreetmap.org/copyright), [ODbL 1.0](https://opendatacommons.org/licenses/odbl/1-0/). [Informacje o źródle danych](hud/assets/NOTICE.txt).

## Zgłaszanie błędów

Podaj model telefonu, wersję Androida, wersję HUD, kroki odtworzenia problemu oraz oczekiwany i faktyczny wynik. Przed dodaniem zdjęcia zasłoń adresy, powiadomienia i inne dane prywatne. Nie publikuj współrzędnych domu ani identyfikatorów urządzenia.
