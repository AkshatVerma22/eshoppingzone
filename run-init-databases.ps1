# Run this once to create MySQL databases for EShoppingZone.
# You will be prompted for your MySQL root password.

$mysqlExe = "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe"
$scriptDir = $PSScriptRoot
$sqlFile = Join-Path $scriptDir "init-databases.sql"

if (-not (Test-Path $mysqlExe)) {
    Write-Host "MySQL not found at: $mysqlExe" -ForegroundColor Red
    Write-Host "Edit this script and set `$mysqlExe to your mysql.exe path."
    exit 1
}

if (-not (Test-Path $sqlFile)) {
    Write-Host "Not found: $sqlFile" -ForegroundColor Red
    exit 1
}

Write-Host "Creating databases from init-databases.sql ..." -ForegroundColor Cyan
Write-Host "Enter your MySQL root password when prompted." -ForegroundColor Yellow
Set-Location $scriptDir
cmd /c "`"$mysqlExe`" -u root -p < `"$sqlFile`""

if ($LASTEXITCODE -eq 0) {
    Write-Host "Done. user_db, product_db, cart_db, order_db, payment_db, wallet_db are ready." -ForegroundColor Green
} else {
    Write-Host "Command failed. Check your root password and try again." -ForegroundColor Red
}
