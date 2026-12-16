param([switch]$Release)
$ErrorActionPreference='Stop'
Set-Location $PSScriptRoot
if (!$env:JAVA_HOME) { throw 'Set JAVA_HOME to JDK 17' }
$jdk=$env:JAVA_HOME
$bt=if ($env:YF_BUILD_TOOLS) { $env:YF_BUILD_TOOLS } else { Join-Path $env:ANDROID_HOME 'build-tools/34.0.0' }
$jar=if ($env:YF_ANDROID_JAR) { $env:YF_ANDROID_JAR } else { Join-Path $env:ANDROID_HOME 'platforms/android-34/android.jar' }
if (!(Test-Path assets/roads.bin)) { Write-Warning 'Building without offline speed limits' }
function Invoke-BuildStep($exe) {
    & $exe @args
    if ($LASTEXITCODE) {throw "Failed: $exe"}
}
$out="build-"+[guid]::NewGuid().ToString('N').Substring(0,8)
New-Item -ItemType Directory $out | Out-Null
Invoke-BuildStep "$jdk/bin/javac.exe" -encoding UTF-8 --release 8 -classpath $jar -d $out Hud.java Speed.java Parking.java PowerMonitor.java RoadLimits.java DriveService.java DriveState.java
Invoke-BuildStep "$jdk/bin/jar.exe" cf "$out/classes.jar" -C $out pl
Invoke-BuildStep "$jdk/bin/java.exe" -cp "$bt/lib/d8.jar" com.android.tools.r8.D8 --min-api 29 --lib $jar --output $out "$out/classes.jar"
Invoke-BuildStep "$bt/aapt2.exe" compile --dir res -o "$out/res.zip"
Invoke-BuildStep "$bt/aapt2.exe" link -I $jar --manifest AndroidManifest.xml -A assets -0 bin -o "$out/base.apk" "$out/res.zip"
Push-Location $out
try {Invoke-BuildStep "$jdk/bin/jar.exe" uf base.apk classes.dex} finally {Pop-Location}
Invoke-BuildStep "$bt/zipalign.exe" -f 4 "$out/base.apk" "$out/aligned.apk"
if ($Release) {
 if (!(Test-Path assets/roads.bin) -or !$env:YF_KEYSTORE -or !$env:YF_STOREPASS) { throw 'Release requires roads.bin, YF_KEYSTORE and YF_STOREPASS' }
 $apk='YF-HUD-0.8-beta.apk'
 Invoke-BuildStep "$jdk/bin/java.exe" -jar "$bt/lib/apksigner.jar" sign --ks $env:YF_KEYSTORE --ks-pass env:YF_STOREPASS --out $apk "$out/aligned.apk"
 Invoke-BuildStep "$jdk/bin/java.exe" -jar "$bt/lib/apksigner.jar" verify --verbose --print-certs $apk
 return
}
if (!(Test-Path debug.jks)) {
 Invoke-BuildStep "$jdk/bin/keytool.exe" -genkeypair -keystore debug.jks -alias yf -keyalg RSA -keysize 2048 -validity 3650 -dname CN=YFLocal -storepass android -keypass android
}
Invoke-BuildStep "$jdk/bin/java.exe" -jar "$bt/lib/apksigner.jar" sign --ks debug.jks --ks-pass pass:android --out YF-HUD.apk "$out/aligned.apk"
Invoke-BuildStep "$jdk/bin/java.exe" -jar "$bt/lib/apksigner.jar" verify --verbose YF-HUD.apk
