$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path $PSScriptRoot -Parent
$environmentPath = Join-Path $projectRoot '.env'
if (-not (Test-Path -LiteralPath $environmentPath)) { throw 'Run scripts/Initialize-LocalEnvironment.ps1 first.' }
$settings = @{}
foreach ($line in [IO.File]::ReadAllLines($environmentPath)) {
    if ($line -match '^([A-Z_]+)=(.*)$') {
        $settingName = $matches[1]
        $settings[$settingName] = if ($settingName -in @('AUTH_BOOTSTRAP_PASSWORD', 'GOOGLE_CLIENT_SECRET', 'AUTH_SMTP_PASSWORD', 'AUTH_OTP_KEY')) { $matches[2] } else { $matches[2].Trim() }
    }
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
foreach ($settingName in $settings.Keys) {
    if ($settingName -match '^(AUTH_|GOOGLE_|REGISTRATION_|AVATAR_|PRACTICE_|TRAINING_)[A-Z_]+$' -or $settingName -in @('SPRING_PROFILES_ACTIVE', 'APP_PUBLIC_URL')) {
        Set-Item -LiteralPath "Env:$settingName" -Value $settings[$settingName]
    }
}
Push-Location (Join-Path $projectRoot 'backend')
try { & .\mvnw.cmd spring-boot:run; if ($LASTEXITCODE -ne 0) { throw 'Backend startup failed.' } }
finally { Pop-Location }
