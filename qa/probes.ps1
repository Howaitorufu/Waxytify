$ErrorActionPreference='Stop'
$s="$env:LOCALAPPDATA/Android/Sdk"
$b="$s/build-tools/36.0.0"
$j="$s/platforms/android-36/android.jar"
New-Item .qa -Type Directory -Force | Out-Null
javac --release 8 -cp $j -d .qa qa/Notify.java
& "$b/d8.bat" --lib $j --min-api 28 --output .qa .qa/qa/Notify.class
if(!(Test-Path .qa/test.jks)){keytool -genkeypair -keystore .qa/test.jks -storepass onlytesting -alias probe -keyalg RSA -dname CN=Test}
Push-Location .qa
foreach($name in 'Alpha','Beta'){
 $pkg="fr.waxy.probe"+$name.ToLower()
 "<manifest xmlns:android='http://schemas.android.com/apk/res/android' package='$pkg' android:versionCode='1' android:versionName='1.0'><uses-sdk android:minSdkVersion='28' android:targetSdkVersion='28'/><application android:icon='@android:drawable/ic_dialog_info' android:label='AAA $name'><activity android:name='qa.Notify' android:exported='true'></activity></application></manifest>" | Set-Content AndroidManifest.xml
 & "$b/aapt.exe" package -f -M AndroidManifest.xml -I $j -F "$name.apk"
 & "$b/aapt.exe" add "$name.apk" classes.dex
 & "$b/apksigner.bat" sign --ks test.jks --ks-pass pass:onlytesting "$name.apk"
}
Pop-Location


