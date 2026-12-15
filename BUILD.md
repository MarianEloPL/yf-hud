# Budowanie YF HUD w Windows

Potrzebujesz PowerShell, JDK 17 oraz Android SDK z Platform 34 i Build Tools 34.0.0. Ustaw JAVA_HOME na katalog JDK i ANDROID_HOME na katalog SDK. Przy niestandardowej strukturze możesz ustawić YF_BUILD_TOOLS na katalog narzędzi i YF_ANDROID_JAR na pełną ścieżkę do android.jar.

## Opcjonalna mapa

Pomiń ten krok, jeśli wystarczy Ci licznik GPS bez limitów. Do odtworzenia wariantu z trzema województwami przygotuj Python 3.12 z pakietami osmium i numpy. Testowano z osmium 4.4.0 i numpy 2.5.5.

Z [Geofabrik](https://download.geofabrik.de/europe/poland.html) pobierz wyciągi PBF dla trzech regionów. Umieść je w katalogu roads jako zachodniopomorskie.osm.pbf, pomorskie.osm.pbf i lubuskie.osm.pbf. Z katalogu głównego projektu wykonaj kolejno poniższe polecenia.

```powershell
Set-Location roads
foreach ($region in 'zachodniopomorskie','pomorskie','lubuskie') {
    python buildmap.py $region
    if ($LASTEXITCODE) { throw $region }
}
python buildmap.py combine zachodniopomorskie pomorskie lubuskie
if ($LASTEXITCODE) { throw 'Nie udało się utworzyć mapy' }
Set-Location ..
```

Wynikiem jest hud/assets/roads.bin. Przed udostępnieniem własnej kompilacji uaktualnij datę i zakres danych w hud/assets/NOTICE.txt. Baza pochodna podlega ODbL 1.0. Jest dostępna w APK jako assets/roads.bin.

## Testy i kompilacja

```powershell
.\hud\test.ps1
.\hud\build.ps1
```

Testy wymagają tylko JDK. Przy braku bazy pomijają kontrolę próbek mapy. Skrypt budujący tworzy hud/YF-HUD.apk i weryfikuje podpis. Jeżeli nie ma klucza hud/debug.jks, generuje lokalny klucz testowy z publicznie znanym hasłem. Nie używaj go do podpisywania publicznych wydań. Aktualizacja zainstalowanej aplikacji wymaga zgodnego podpisu.

## Własne wydanie

Polecenie `.\hud\build.ps1 -Release` wymaga pliku roads.bin oraz zmiennych środowiskowych YF_KEYSTORE (pełna ścieżka do magazynu z jednym kluczem) i YF_STOREPASS (hasło magazynu i klucza). Ustaw je wyłącznie w procesie budującym. Zachowaj klucz i hasło poza repozytorium. Skrypt weryfikuje podpis i wypisuje odcisk certyfikatu.
