# Automatyzacja bez MacroDroid

Wersja 0.8-beta przenosi obsługę zasilania, restartu, ruchu i przycisku „Mapa” do YF HUD. Zwykły licznik działa również przy wyłączonej usłudze.

## Pierwsze ustawienie

1. Zaparkuj. Otwórz ręcznie Yanosika, przejdź ekrany powitalne i sprawdź, czy działa GPS.
2. Jeśli używasz pakietu YF w MacroDroid, wyłącz kategorię „Mapy & Nawigacja”. Zachowaj makra na wypadek powrotu do wcześniejszej konfiguracji.
3. W YF HUD dotknij zegara. Wybierz **Usługa Androida → Ustawienia**. W ułatwieniach dostępu znajdź **YF HUD – automatyzacja**, przeczytaj komunikat systemowy i zdecyduj, czy włączyć usługę. Jeżeli nie chcesz nadawać tego dostępu, zostaw usługę wyłączoną.
4. Wróć do HUD i ponownie dotknij zegara. Kiedy status zmieni się na „aktywna”, wybierz **Test startu**. Yanosik powinien otworzyć się na około 10 sekund, a następnie na ekran wróci HUD.

![Ustawienia automatyzacji pod zegarem](docs/auto08.png)

## Co dzieje się po włączeniu

- **Zasilanie.** Przejście z baterii na zasilanie zewnętrzne rozpoczyna sekwencję startową. Dotyczy też kabla podłączonego do komputera. Reakcja na zapłon wymaga gniazda odcinającego zasilanie.
- **Restart.** Gdy Android ponownie połączy usługę po restarcie, YF HUD rozpoznaje zmianę licznika uruchomień urządzenia i daje Yanosikowi około 20 sekund. Android może wymagać pierwszego odblokowania. Usługa nie omija blokady.
- **Przemieszczanie.** Opcja domyślnie wyłączona. Wymaga sprzętowego czujnika znaczącego ruchu. Przy wygaszonym ekranie sygnał może wywołać start również na baterii. Krótkie potrząśnięcie nie zawsze wystarczy. Wyłącz tę opcję, jeżeli telefon budzi się przypadkowo.
- **Mapa.** Podczas sekwencji startowej usługa szuka widocznego tekstu „Mapa” w aplikacji Yanosik i próbuje go kliknąć raz. Zmiana języka lub układu Yanosika może uniemożliwić kliknięcie. Funkcję można wyłączyć pod zegarem.
- **Postój.** Po pięciu minutach bez zasilania usługa może zablokować ekran, jeśli HUD jest nadal na pierwszym planie. Powrót zasilania anuluje oczekiwanie. Przy rozruchu lub wybudzeniu z ruchu na baterii czas biegnie od startu. Blokada może wymagać późniejszego podania PIN-u.

## Uprawnienia i prywatność

Usługa ułatwień dostępu ma szerokie uprawnienia systemowe, w tym dostęp do zawartości okien i możliwość wykonywania działań. YF HUD filtruje zdarzenia do pakietu Yanosika. Podczas automatycznego startu sprawdza pakiet aktywnego okna przed wyszukaniem tekstu „Mapa”. Treść ekranu nie jest zapisywana ani wysyłana. Aplikacja nie żąda dostępu do internetu.

## Próba na postoju i powrót do makr

Odłącz i podłącz ładowarkę. Sprawdź kolejność aplikacji. Odłącz ją ponownie, zostaw HUD na ekranie i odczekaj pięć minut. Powtórz próbę, podłączając ładowarkę po minucie. Tym razem ekran powinien pozostać włączony. Restart i ruch sprawdź oddzielnie. Zachowanie zależy od czujników, blokady ekranu i zarządzania energią w telefonie.

Jeśli pływający pasek Yanosika zasłania kafelki, ustaw telefon poziomo i przeciągnij środkową część paska na wolne miejsce przy prawej krawędzi. Położeniem paska zarządza Yanosik. YF HUD nie przesuwa go automatycznie.

Jeśli chcesz wrócić do [MacroDroid](AUTOMATYZACJA.md), najpierw wyłącz usługę YF HUD w ułatwieniach dostępu Androida, a następnie włącz kategorię z makrami.

## Wyniki testu na realme RMX3521 z Androidem 14

16 grudnia 2026 r. przy wyłączonych makrach YF sprawdzono przejście z pulpitu Yanosika do mapy i powrót do HUD. Podczas symulacji odłączenia zasilania ekran był włączony po 293 sekundach i wygaszony po 304 sekundach. Przywrócenie stanu USB uruchomiło mapę i HUD. Po fizycznym restarcie telefonu z podłączonym USB mapa otworzyła się automatycznie, a HUD wrócił na pierwszy plan około 21 sekund po rozpoczęciu sekwencji.

Android zarejestrował nasłuch czujnika ruchu przy wygaszonym ekranie. Do sprawdzenia pozostają wybudzenie podczas rzeczywistej jazdy i restart na samej baterii.
