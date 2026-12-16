$ErrorActionPreference='Stop'
if (!$env:JAVA_HOME) { throw 'Set JAVA_HOME to JDK 17' }
Push-Location $PSScriptRoot
try {
    & "$env:JAVA_HOME/bin/javac.exe" -encoding UTF-8 -d build-tests Speed.java SpeedTest.java Parking.java ParkingTest.java RoadLimits.java RoadTest.java DriveState.java DriveTest.java
    if ($LASTEXITCODE) { throw 'Compilation failed' }
    foreach ($suite in 'SpeedTest','ParkingTest','RoadTest','DriveTest') {
        & "$env:JAVA_HOME/bin/java.exe" -cp build-tests "pl.yfree.hud.$suite"
        if ($LASTEXITCODE) { throw "$suite failed" }
    }
} finally {
    Pop-Location
}
