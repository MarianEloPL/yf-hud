# PowerShell 7. Check the exported category without installing any macros.
$ErrorActionPreference = 'Stop'
$doc = Get-Content "$PSScriptRoot/YF-HUD.category" -Raw | ConvertFrom-Json -AsHashtable
function Assert-MacroData($ok, $label) {
    if (!$ok) { throw "Invalid MacroDroid category: $label" }
}
Assert-MacroData ($doc.categoryExportVersion -eq 1 -and $doc.globalVariables.Count -eq 0) 'format'
$byName = @{}
foreach ($m in $doc.macros) {
    Assert-MacroData ($m.m_enabled -and !$m.localVariables.Count -and !$m.exportedActionBlocks.Count -and !$m.exportedSharedScenes.Count) $m.m_name
    $byName[$m.m_name] = $m
}
Assert-MacroData ($doc.macros.Count -eq 4 -and $byName.Count -eq 4) 'count'
$usb = $byName['YF-Start-USB']
$shake = $byName['YF-Start']
$stop = $byName['YF-Stop']
$map = $byName['YF-Mapa']
foreach ($start in $usb,$shake) {
    $a = $start.m_actionList
    Assert-MacroData ($a[0].m_classType -eq 'ScreenOnAction' -and !$a[0].m_screenOff) 'wake'
    Assert-MacroData ($a[1].launchByPackageName -eq 'pl.neptis.yanosik.mobi.android' -and $a[-1].launchByPackageName -eq 'pl.yfree.hud') 'apps'
    Assert-MacroData ($a[-2].m_delayInSeconds -eq 10 -and !$a[-2].m_constraintList.Count) 'delay'
}
Assert-MacroData ($shake.m_triggerList[0].m_classType -eq 'ShakeDeviceTrigger' -and $shake.m_constraintList[0].m_screenOn -eq $false) 'shake'
Assert-MacroData ($usb.m_triggerList[0].m_powerConnected -and $usb.m_triggerList[1].m_classType -eq 'BootTrigger') 'power'
$delay = $usb.m_actionList[2]
Assert-MacroData ($delay.m_delayInSeconds -eq 10 -and $delay.m_constraintList[0].m_siGuidThatInvoked -eq $usb.m_triggerList[1].m_SIGUID) 'boot link'
Assert-MacroData ($stop.m_triggerList[0].m_powerConnected -eq $false -and $stop.m_triggerList[1].m_classType -eq 'BootTrigger') 'unplug'
Assert-MacroData ($stop.m_actionList[0].m_delayInSeconds -eq 300 -and $stop.m_actionList[1].m_screenOff) 'sleep'
Assert-MacroData ($stop.m_constraintList[0].m_externalPower -eq $false -and $stop.m_actionList[1].m_constraintList[0].m_externalPower -eq $false) 'power checks'
Assert-MacroData ($map.m_triggerList[0].packageNameList[0] -eq 'pl.neptis.yanosik.mobi.android' -and $map.m_triggerList[0].textToMatch -eq 'Mapa' -and $map.m_actionList[0].uiInteractionConfiguration.textContent -eq 'Mapa') 'map'
Assert-MacroData ($map.m_isOrCondition -and $map.m_constraintList.Count -eq 2) 'map OR'
foreach ($start in $usb,$shake) {
    $links = @($map.m_constraintList | Where-Object {
        $_.m_macroIds[0] -eq $start.m_GUID -and $_.m_macroNames[0] -eq $start.m_name -and $_.m_timePeriodSeconds -eq 30
    })
    Assert-MacroData ($links.Count -eq 1) $start.m_name
}
'OK: 4 macros, applications, trigger links, power checks and timers.'
