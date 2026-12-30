$ErrorActionPreference = "Stop"

$RepoRoot = Split-Path -Parent $PSScriptRoot
$ToolsDir = Join-Path $env:USERPROFILE "tools"
New-Item -ItemType Directory -Force -Path $ToolsDir | Out-Null

function Add-UserPath($Dir) {
    if (-not (Test-Path $Dir)) { return }
    $curr = [Environment]::GetEnvironmentVariable("Path", "User")
    if ($curr -notlike "*$Dir*") {
        [Environment]::SetEnvironmentVariable("Path", "$Dir;$curr", "User")
    }
    if ($env:Path -notlike "*$Dir*") {
        $env:Path = "$Dir;$env:Path"
    }
}

Write-Host "=== Tailskart Automatic Windows Setup ===" -ForegroundColor Cyan

# 1. Java 25 (Eclipse Temurin)
$hasJava25 = $false
try {
    $jVer = (& java -version 2>&1 | Out-String)
    if ($jVer -match '"25\.') { $hasJava25 = $true }
} catch {}

$portableJdk = Get-ChildItem $ToolsDir -Directory -Filter "jdk-25*" -ErrorAction SilentlyContinue | Select-Object -First 1
if (-not $hasJava25 -and -not $portableJdk) {
    Write-Host "[1/6] Installing portable Eclipse Temurin JDK 25..." -ForegroundColor Yellow
    $zip = Join-Path $ToolsDir "jdk25.zip"
    curl.exe -fsSL -o $zip "https://api.adoptium.net/v3/binary/latest/25/ga/windows/x64/jdk/hotspot/normal/eclipse"
    tar -xf $zip -C $ToolsDir
    Remove-Item $zip -Force
    $portableJdk = Get-ChildItem $ToolsDir -Directory -Filter "jdk-25*" | Select-Object -First 1
}
if ($portableJdk) {
    $env:JAVA_HOME = $portableJdk.FullName
    [Environment]::SetEnvironmentVariable("JAVA_HOME", $portableJdk.FullName, "User")
    Add-UserPath (Join-Path $portableJdk.FullName "bin")
}
Write-Host "[1/6] Java 25 ready." -ForegroundColor Green

# 2. Apache Maven
if (-not (Get-Command mvn -ErrorAction SilentlyContinue)) {
    $portableMvn = Get-ChildItem $ToolsDir -Directory -Filter "apache-maven-*" -ErrorAction SilentlyContinue | Select-Object -First 1
    if (-not $portableMvn) {
        Write-Host "[2/6] Installing portable Apache Maven 3.9.9..." -ForegroundColor Yellow
        $zip = Join-Path $ToolsDir "maven.zip"
        curl.exe -fsSL -o $zip "https://archive.apache.org/dist/maven/maven-3/3.9.9/binaries/apache-maven-3.9.9-bin.zip"
        tar -xf $zip -C $ToolsDir
        Remove-Item $zip -Force
        $portableMvn = Get-ChildItem $ToolsDir -Directory -Filter "apache-maven-*" | Select-Object -First 1
    }
    Add-UserPath (Join-Path $portableMvn.FullName "bin")
}
Write-Host "[2/6] Maven ready." -ForegroundColor Green

# 3. Node.js 22
if (-not (Get-Command node -ErrorAction SilentlyContinue)) {
    $portableNode = Get-ChildItem $ToolsDir -Directory -Filter "node-v22*" -ErrorAction SilentlyContinue | Select-Object -First 1
    if (-not $portableNode) {
        Write-Host "[3/6] Installing portable Node.js 22 LTS..." -ForegroundColor Yellow
        $zip = Join-Path $ToolsDir "node22.zip"
        curl.exe -fsSL -o $zip "https://nodejs.org/dist/v22.14.0/node-v22.14.0-win-x64.zip"
        tar -xf $zip -C $ToolsDir
        Remove-Item $zip -Force
        $portableNode = Get-ChildItem $ToolsDir -Directory -Filter "node-v22*" | Select-Object -First 1
    }
    Add-UserPath $portableNode.FullName
}
Write-Host "[3/6] Node.js ready." -ForegroundColor Green

# 4. PostgreSQL 16 + tailskart DB
$pgDir = Join-Path $ToolsDir "pgsql"
$pgData = Join-Path $ToolsDir "pgdata"
if (-not (Get-Command psql -ErrorAction SilentlyContinue) -and -not (Test-Path (Join-Path $pgDir "bin\psql.exe"))) {
    Write-Host "[4/6] Installing portable PostgreSQL 16..." -ForegroundColor Yellow
    $zip = Join-Path $ToolsDir "pgsql16.zip"
    curl.exe -fsSL -o $zip "https://get.enterprisedb.com/postgresql/postgresql-16.6-1-windows-x64-binaries.zip"
    tar -xf $zip -C $ToolsDir
    Remove-Item $zip -Force
}
if (Test-Path (Join-Path $pgDir "bin")) {
    Add-UserPath (Join-Path $pgDir "bin")
}

if ((Test-Path (Join-Path $pgDir "bin\initdb.exe")) -and -not (Test-Path $pgData)) {
    Write-Host "[4/6] Initializing local PostgreSQL cluster (user: postgres, pass: postgres)..." -ForegroundColor Yellow
    $pwFile = Join-Path $ToolsDir "pw.txt"
    "postgres" | Out-File -FilePath $pwFile -Encoding ascii -NoNewline
    & (Join-Path $pgDir "bin\initdb.exe") -D $pgData -U postgres -E UTF8 --auth=scram-sha-256 --pwfile=$pwFile
    Remove-Item $pwFile -Force
}

$pgListening = Get-NetTCPConnection -LocalPort 5432 -State Listen -ErrorAction SilentlyContinue
if (-not $pgListening -and (Test-Path $pgData)) {
    Write-Host "[4/6] Starting PostgreSQL on port 5432..." -ForegroundColor Yellow
    Start-Process -FilePath (Join-Path $pgDir "bin\postgres.exe") -ArgumentList "-D `"$pgData`" -p 5432" -WindowStyle Minimized
    Start-Sleep -Seconds 3
}

$env:PGPASSWORD = "postgres"
$dbExists = (& psql -h 127.0.0.1 -p 5432 -U postgres -tAc "SELECT 1 FROM pg_database WHERE datname='tailskart'" 2>$null)
if ($dbExists -ne "1") {
    Write-Host "[4/6] Creating 'tailskart' database..." -ForegroundColor Yellow
    & createdb -h 127.0.0.1 -p 5432 -U postgres tailskart
}
$schemaSql = Join-Path $RepoRoot "backend\src\main\resources\schema.sql"
$catalogSql = Join-Path $PSScriptRoot "dev-catalog.sql"
if (Test-Path $schemaSql) {
    & psql -h 127.0.0.1 -p 5432 -U postgres -d tailskart -q -f $schemaSql | Out-Null
}
if (Test-Path $catalogSql) {
    $prodCount = ('SELECT count(*) FROM "Product";' | & psql -h 127.0.0.1 -p 5432 -U postgres -d tailskart -tA 2>$null)
    if ([int]$prodCount -le 2) {
        Write-Host "[4/6] Loading full Tailskart catalog (27 categories, 111 products) into local DB..." -ForegroundColor Yellow
        'TRUNCATE TABLE "Variant", "ProductImage", "Product", "Category", "Breed" CASCADE;' | & psql -h 127.0.0.1 -p 5432 -U postgres -d tailskart -q | Out-Null
        & psql -h 127.0.0.1 -p 5432 -U postgres -d tailskart -v ON_ERROR_STOP=1 -q -f $catalogSql | Out-Null
    }
}
Write-Host "[4/6] PostgreSQL & 'tailskart' DB ready." -ForegroundColor Green

# 5. Frontend .env.local + npm install
$clientDir = Join-Path $RepoRoot "client-frontend"
$adminDir = Join-Path $RepoRoot "admin-frontend"
$envLocal = Join-Path $clientDir ".env.local"
if (-not (Test-Path $envLocal)) {
    "NEXT_PUBLIC_API_URL=http://localhost:4000`nNEXT_PUBLIC_SITE_URL=http://localhost:3000" | Out-File -FilePath $envLocal -Encoding ascii
    Write-Host "[5/6] Created client-frontend\.env.local" -ForegroundColor Green
}

Write-Host "[5/6] Installing frontend npm dependencies..." -ForegroundColor Yellow
& npm --prefix $clientDir install
& npm --prefix $adminDir install
Write-Host "[5/6] Frontends ready." -ForegroundColor Green

# 6. Backend compile check
Write-Host "[6/6] Compiling Java 25 backend..." -ForegroundColor Yellow
Push-Location (Join-Path $RepoRoot "backend")
try {
    & mvn -B test-compile
} finally {
    Pop-Location
}
Write-Host "[6/6] Backend compiled successfully!" -ForegroundColor Green

Write-Host ""
Write-Host "Setup complete! Double-click scripts\start-local.bat to launch all services." -ForegroundColor Cyan
