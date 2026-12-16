# MacroDroid, Yanosik i YF HUD

Od wersji 0.8-beta dostępna jest również [automatyzacja wbudowana w YF HUD](AUTO.md). Korzystaj z jednego sposobu naraz, aby aplikacje nie uruchamiały się podwójnie.

**[Pobierz YF-HUD.category](https://github.com/MarianEloPL/yf-hud/releases/download/v0.7-beta/YF-HUD.category)** · [Zobacz zawartość pliku](macrodroid/YF-HUD.category)

To opcjonalny pakiet czterech makr. Zawiera ustawienia automatyzacji wyeksportowane z MacroDroid 6.3.6 na realme RMX3521. Sam licznik GPS działa również bez MacroDroid.

## Import na telefonie

1. Na postoju zainstaluj i otwórz [YF HUD](https://github.com/MarianEloPL/yf-hud/releases/tag/v0.7-beta), [Yanosika](https://play.google.com/store/apps/details?id=pl.neptis.yanosik.mobi.android) i [MacroDroid](https://play.google.com/store/apps/details?id=com.arlosoft.macrodroid). Przejdź przez ekrany powitalne.
2. W MacroDroid otwórz **Lista makr → Wszystkie**. Jeśli widzisz już makra YF, nie importuj ich drugi raz. Jeśli masz własne makra, najpierw wykonaj ich kopię w **Dom → Eksport/import → Eksport → Pamięć lokalna**.
3. W darmowej wersji sprawdź dostępne miejsca. Przy limicie pięciu makr pakiet zajmie cztery. Na ekranie Dom sprawdź też licznik pozostałych dni i przycisk „Darmowe Dni”, jeśli są widoczne.
4. Pobierz pakiet z linku powyżej. W aplikacji **Moje pliki → Download** lub **Pobrane** dotknij pliku **YF-HUD.category**. Jeśli pojawi się wybór aplikacji, wskaż MacroDroid. Sprawdź nazwę kategorii „Mapy & Nawigacja” i potwierdź dodanie, jeśli aplikacja o to poprosi. Przerwij, jeśli pojawi się propozycja zastąpienia wszystkich makr.
5. Wróć do **Lista makr → Wszystkie**. Rozwiń „Mapy & Nawigacja”. Porównaj cztery nazwy ze zdjęciami poniżej i sprawdź przełączniki kategorii, poszczególnych makr oraz główny przełącznik na ekranie Dom.
6. Otwórz **YF-Mapa**. W ograniczeniach powinny być widoczne **YF-Start-USB** i **YF-Start**, każde z czasem 30 sekund, połączone przez **LUB**. Jeśli po imporcie brakuje nazwy, wskaż odpowiednie makro ponownie. W **YF-Start-USB** pierwsze opóźnienie musi być powiązane z wyzwalaczem „Uruchamianie urządzenia”.

<p align="center">
  <img src="docs/macro-list.png" width="42%" alt="YF-Mapa i YF-Start na liście makr">
  <img src="docs/macro-power.png" width="42%" alt="YF-Start-USB i YF-Stop na liście makr">
</p>

## Uprawnienia i praca w tle

- **YF HUD** potrzebuje dokładnej lokalizacji podczas używania. Obraz w obrazie przydaje się do wyświetlania małego licznika nad mapą.
- **Yanosik** skonfiguruj do wyświetlania ostrzeżeń. Jeśli chcesz widzieć pływający pasek nad HUD, zezwól Yanosikowi na wyświetlanie nad innymi aplikacjami.
- **MacroDroid** może potrzebować zezwolenia na uruchamianie aplikacji w tle. Jeśli telefon usypia makra, sprawdź w ustawieniach baterii pracę w tle i autostart MacroDroid. Nazwy ustawień zależą od producenta.
- **YF-Mapa** korzysta z odczytu ekranu i klikania przez usługę ułatwień dostępu. **YF-Stop** używa tej usługi do wygaszenia ekranu w testowanej konfiguracji. Usługa może odczytywać treści ekranu i wykonywać gesty. Włącz ją tylko wtedy, gdy ufasz aplikacji i korzystasz z tych funkcji.

## Co robią makra

| Makro | Wyzwalacz i działanie |
|---|---|
| **YF-Start-USB** | Podłączenie ładowarki przewodowej lub rozruch telefonu. Włącza ekran, otwiera Yanosika i po 10 s uruchamia HUD. Po restarcie czeka łącznie 20 s. |
| **YF-Stop** | Po odłączeniu zasilania lub rozruchu bez kabla czeka 5 min. Sprawdza brak zasilania na początku i przed wygaszeniem ekranu. |
| **YF-Start** | Potrząśnięcie przy wygaszonym ekranie uruchamia sekwencję startową. Możesz wyłączyć tylko to makro, aby zachować start po zapłonie. |
| **YF-Mapa** | Przez 30 s od wykonania jednego z makr startowych reaguje na tekst „Mapa” w Yanosiku i klika go. Możesz je wyłączyć, jeśli wolisz otwierać mapę ręcznie. |

## Test na postoju

1. Podłącz ładowarkę. Sprawdź, czy otwiera się Yanosik, a po około 10 s na pierwszy plan wraca HUD. W aucie potrzebujesz gniazda zasilanego po zapłonie.
2. Odłącz ładowarkę i przez 5 minut nie poruszaj telefonem. Ekran powinien zgasnąć. Wygaszenie nie zamyka aplikacji.
3. Powtórz próbę, podłączając ładowarkę po minucie. Po upływie poprzednich 5 minut ekran powinien pozostać włączony.
4. Jeśli korzystasz z ruchu, przy zgaszonym ekranie delikatnie potrząśnij telefonem. Przy kolejnym restarcie sprawdź też kolejność aplikacji. Android może wymagać pierwszego odblokowania.

## Rozwiązywanie problemów

| Objaw | Co sprawdzić |
|---|---|
| Android nie otwiera pliku | Sprawdź końcówkę .category i użyj „Otwórz za pomocą” w menedżerze plików. Jeśli aplikacja nadal nie obsługuje pliku, skorzystaj z konfiguracji ręcznej poniżej. |
| Aplikacje nie startują | Sprawdź dziennik systemowy MacroDroid, pracę w tle i działanie przy bezpośrednim podłączeniu kabla. Niektóre gniazda zasilają telefon również po wyłączeniu zapłonu. |
| Mapa zasłania HUD | Sprawdź oba opóźnienia w YF-Start-USB. Na wolniejszym telefonie wydłuż oczekiwanie przed HUD. |
| Mapa nie otwiera się | Sprawdź polską nazwę „Mapa”, ekran powitalny, uprawnienia usługi i oba odwołania w YF-Mapa. |
| Ekran gaśnie za wcześnie | Sprawdź systemowy czas wygaszania. Po szybkim powrocie i ponownym odcięciu zasilania może zadziałać wcześniejszy licznik. |

## Konfiguracja ręczna

Konfiguracja sprawdzana na realme z Androidem 14 i MacroDroid 6.3.6. Ustawiaj telefon na postoju. Najpierw uruchom ręcznie obie aplikacje i sprawdź ich uprawnienia. Reakcja na zapłon wymaga gniazda, które odcina zasilanie po wyłączeniu samochodu.

### YF-Start-USB

Dodaj makro z dwoma alternatywnymi wyzwalaczami — podłączeniem ładowarki przewodowej i uruchomieniem urządzenia. Włącz ekran, uruchom Yanosika, odczekaj 10 sekund i uruchom YF HUD. Przy rozruchu telefonu dodaj jeszcze 10 sekund przed HUD, żeby mapa nie przykryła licznika. Android może wymagać pierwszego odblokowania po restarcie.

### YF-Stop

Drugie makro uruchamiaj po odłączeniu ładowarki lub po rozruchu urządzenia. Sprawdź, czy zasilanie jest odłączone, odczekaj 5 minut i ponownie sprawdź ten warunek przed wygaszeniem ekranu. Wygaszenie ekranu nie zamyka aplikacji. Po szybkim powrocie i ponownym odcięciu zasilania wcześniejszy licznik może zakończyć się szybciej.

### YF-Start i YF-Mapa

- Przy wyłączonym ekranie potrząśnięcie może wybudzić telefon i uruchomić obie aplikacje w tej samej kolejności. Nasłuch zwiększa zużycie baterii i może przypadkowo wzbudzać telefon.
- Jeśli chcesz automatycznie otworzyć mapę, ogranicz rozpoznawanie tekstu „Mapa” i kliknięcie do aplikacji Yanosik oraz pierwszych 30 sekund po wykonaniu jednego z makr startowych. Zmiana interfejsu może przerwać działanie makra.

## Zakres weryfikacji

Sprawdzono działające makra źródłowe, strukturę eksportu, powiązania i rozpoznawanie typu pliku przez Androida na RMX3521. Nie sprawdzono jeszcze pełnego importu na czystej instalacji. W PowerShell 7 można uruchomić test struktury z katalogu projektu poleceniem `./macrodroid/test.ps1`.
