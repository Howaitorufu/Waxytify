# Android 9 emulator. Open the editor or app picker before running.
param([Parameter(Mandatory)][string]$Serial, [switch]$Keyboard)
$ErrorActionPreference = 'Stop'
function Read-Device {
    & "$env:ANDROID_HOME/platform-tools/adb.exe" -s $Serial @args
    if ($LASTEXITCODE) { throw 'ADB failed' }
}
$raw = Read-Device exec-out uiautomator dump /dev/tty
$tree = [xml](($raw -join '') -replace '</hierarchy>.*','</hierarchy>')
$label = $tree.SelectSingleNode('//node[@package="fr.waxy.waxytify" and (@text="Enregistrer" or starts-with(@text,"Valider ("))]')
if (!$label) { throw 'Header missing' }
$button = $label.SelectSingleNode('ancestor-or-self::node[@clickable="true"][1]')
if (!$button -or $button.enabled -ne 'true') { throw 'Header unavailable' }
$cancel = $tree.SelectSingleNode('//node[@text="Annuler"]')
if (!$cancel -or $tree.SelectNodes('//node[@text="Enregistrer" or starts-with(@text,"Valider (")]').Count -ne 1) { throw 'Expected one action and Cancel' }
$window = (Read-Device shell dumpsys window) -join "`n"
$ime = ((Read-Device shell dumpsys input_method) -join "`n") -match 'mInputShown=true'
if ($ime -ne $Keyboard.IsPresent) { throw "Unexpected IME state $ime" }
$rect = '\[(\d+),(\d+)\]\[(\d+),(\d+)\]'
if ($button.bounds -notmatch $rect) { throw 'Missing button bounds' }
$x,$y,$right,$bottom = 1..4 | ForEach-Object { [int]$Matches[$_] }
if ($cancel.bounds -notmatch $rect -or [int]$Matches[3] -ge $x -or [int]$Matches[2] -lt $y -or [int]$Matches[4] -gt $bottom) {
    throw 'Cancel must be left of the action in the same row'
}
foreach ($area in 'mStable','mContent') {
    if ($window -notmatch " $area=$rect") { throw "Missing $area" }
    if ($y -gt ([int]$Matches[2] + 100) -or $x -lt $Matches[1] -or $y -lt $Matches[2] -or $right -gt $Matches[3] -or $bottom -gt $Matches[4]) {
        throw "Overlap $($button.bounds) $($Matches[0])"
    }
    Write-Output "$($label.text) $($button.bounds) $($Matches[0]) IME=$ime"
}

