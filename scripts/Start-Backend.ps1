$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path $PSScriptRoot -Parent
$environmentPath = Join-Path $projectRoot '.env'
if (-not (Test-Path -LiteralPath $environmentPath)) { throw 'Run scripts/Initialize-LocalEnvironment.ps1 first.' }
$settings = @{}
foreach ($line in [IO.File]::ReadAllLines($environmentPath)) {
    if ($line -match '^([A-Z_]+)=(.*)$') { $settings[$matches[1]] = $matches[2].Trim() }
}
foreach ($key in @('POSTGRES_DB', 'POSTGRES_USER', 'POSTGRES_PASSWORD', 'POSTGRES_PORT', 'BACKEND_PORT')) {
    if (-not $settings[$key]) { throw "Missing $key in .env; no values were printed." }
}
$env:DB_HOST = 'localhost'
$env:DB_NAME = $settings.POSTGRES_DB
$env:DB_USERNAME = $settings.POSTGRES_USER
$env:DB_PASSWORD = $settings.POSTGRES_PASSWORD
$env:DB_PORT = $settings.POSTGRES_PORT
$env:SERVER_PORT = $settings.BACKEND_PORT
Push-Location (Join-Path $projectRoot 'backend')
try { & .\mvnw.cmd spring-boot:run; if ($LASTEXITCODE -ne 0) { throw 'Backend startup failed.' } }
finally { Pop-Location }
