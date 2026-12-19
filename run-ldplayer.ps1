$device = "emulator-5554"
$apk = "app\build\intermediates\apk\debug\app-debug.apk"
$pkg = "com.mhyddnn.mubarokappmobile"
$port = 53103

Write-Host "[1/4] Tunggu device..."
& adb -s $device wait-for-device
do {
    $state = (& adb -s $device get-state 2>$null)
    if ($state -ne "device") { Start-Sleep -Milliseconds 800 }
} while ($state -ne "device")
Write-Host "      device siap: $device" -ForegroundColor Green

Write-Host "[2/4] Reverse tcp:$port ..."
& adb -s $device reverse tcp:$port tcp:$port
& adb -s $device reverse --list

Write-Host "[3/4] Install APK..."
if (Test-Path $apk) {
    & adb -s $device install -r -t $apk
} else {
    Write-Host "      APK tidak ada: $apk" -ForegroundColor Yellow
    exit 1
}

Write-Host "[4/4] Start aplikasi..."
& adb -s $device shell am force-stop $pkg
& adb -s $device shell am start -n "$pkg/.MainActivity"

Write-Host "Selesai." -ForegroundColor Green