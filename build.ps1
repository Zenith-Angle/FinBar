$ErrorActionPreference='Stop'
$PSNativeCommandUseErrorActionPreference=$true
$sdk=if($env:ANDROID_HOME){$env:ANDROID_HOME}else{"$env:LOCALAPPDATA\Android\Sdk"}
$bt="$sdk\build-tools\36.1.0"
$api="$sdk\platforms\android-36\android.jar"
$cache="$HOME\.gradle\caches\modules-2\files-2.1\de.robv.android.xposed\api\82"
$xp=(Get-ChildItem $cache -Recurse -Filter api-82.jar -ErrorAction SilentlyContinue | Select-Object -First 1).FullName
$out=Join-Path $PSScriptRoot 'build'
New-Item -ItemType Directory -Force -Path $out,"$HOME\.android" | Out-Null
if (!$xp) {
 $xp=Join-Path $out 'api-82.jar'
 if (!(Test-Path $xp)) {Invoke-WebRequest 'https://api.xposed.info/de/robv/android/xposed/api/82/api-82.jar' -OutFile $xp}
}
if ((Get-FileHash $xp).Hash -ne 'F48C635F1C7469FDEC0E00AD2EA0B7A6B2F5B55065784A35B7CA3A84615E8E25') {throw 'Unexpected API 82 digest'}
$key="$HOME\.android\linefit.p12"
$secret="$key.dpapi"
$build=Join-Path $out ("linefit-"+[guid]::NewGuid())
New-Item -ItemType Directory -Path "$build\classes","$build\dex" | Out-Null
Push-Location $PSScriptRoot
try {
 & "$bt\aapt2.exe" compile --dir res -o "$build\res.zip"
 & "$bt\aapt2.exe" link -I $api --manifest AndroidManifest.xml --java $build -A assets -o "$build\base.apk" "$build\res.zip"
 javac --release 11 -cp $api -d "$build\api" compileOnly\CompositionSamplingListener.java
 javac -encoding UTF-8 --release 11 -cp "$build\api;$api;$xp" -d "$build\classes" "$build\local\ui\linefit\R.java" (Get-ChildItem src -Filter *.java).FullName
 [IO.Compression.ZipFile]::CreateFromDirectory("$build\classes","$build\code.jar")
 & "$bt\d8.bat" --min-api 36 --lib $api --classpath $xp --classpath "$build\api" --output "$build\dex" "$build\code.jar"
 $zip=[IO.Compression.ZipFile]::Open("$build\base.apk",'Update')
 try { [IO.Compression.ZipFileExtensions]::CreateEntryFromFile($zip,"$build\dex\classes.dex","classes.dex") | Out-Null }
 finally { $zip.Dispose() }
 & "$bt\zipalign.exe" 4 "$build\base.apk" "$build\aligned.apk"
 if (!(Test-Path $secret) -and !(Test-Path $key)) {
    ConvertTo-SecureString ([Convert]::ToBase64String([Security.Cryptography.RandomNumberGenerator]::GetBytes(30))) -AsPlainText -Force | ConvertFrom-SecureString | Set-Content $secret
 }
 $env:LINEFIT_SIGN=[System.Net.NetworkCredential]::new('',(Get-Content $secret | ConvertTo-SecureString)).Password
 if (!(Test-Path $key)) {
    keytool -genkeypair -keystore $key -storetype PKCS12 -alias linefit -keyalg RSA -keysize 3072 -validity 10000 -dname 'CN=Line Fit' -storepass:env LINEFIT_SIGN
 }
 $apk="$out\FinBar-1.1.0.apk"
 & "$bt\apksigner.bat" sign --ks $key --ks-pass env:LINEFIT_SIGN --v4-signing-enabled false --out $apk "$build\aligned.apk"
 & "$bt\apksigner.bat" verify --verbose $apk
 Get-FileHash $apk
} finally {
 $env:LINEFIT_SIGN=$null
 Pop-Location
}
