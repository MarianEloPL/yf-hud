# YF HUD 🚗

**Zamień nieużywany smartfon w dedykowany komputer samochodowy.**

YF HUD to darmowa aplikacja na Androida, która zamienia starszy telefon w poziomy wyświetlacz samochodowy. Duże cyfry pokazują prędkość GPS. Po odłączeniu zasilania aplikacja mierzy czas postoju i zmianę poziomu baterii.

Inspiracją do stworzenia aplikacji były urządzenia takie jak YanBox GTM 2. Jeśli masz już telefon z GPS, uchwyt i ładowarkę samochodową, możesz dać smartfonowi drugie życie. YF HUD działa bez abonamentu.

**Wersja 0.7 · Android 10 lub nowszy · testowano na realme RMX3521 z Androidem 14**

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

Z pomocą MacroDroid telefon może wybudzić ekran i uruchomić Yanosika oraz YF HUD po włączeniu zapłonu, potrząśnięciu lub restarcie urządzenia. Po 5 minutach od odłączenia zasilania ekran może się wygasić. Reakcja na zapłon wymaga gniazda, które odcina zasilanie po wyłączeniu samochodu.

## 📱 Pierwsze uruchomienie

1. [Zbuduj aplikację na Windows](BUILD.md). Repozytorium zawiera kod źródłowy. Jeśli chcesz korzystać z limitów prędkości, przygotuj mapę przed budowaniem.
2. Zainstaluj własny APK i przyznaj YF HUD dostęp do dokładnej lokalizacji podczas używania aplikacji. Włącz GPS i poczekaj na ustalenie pozycji na otwartej przestrzeni.
3. Opcjonalnie zainstaluj [Yanosika](https://play.google.com/store/apps/details?id=pl.neptis.yanosik.mobi.android&hl=pl) i skonfiguruj [automatyczny start w MacroDroid](AUTOMATYZACJA.md).

## 🗺️ Ograniczenia prędkości offline

Instrukcja budowania mapy obejmuje województwa **zachodniopomorskie, pomorskie i lubuskie**.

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
