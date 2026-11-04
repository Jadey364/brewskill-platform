$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path $PSScriptRoot -Parent
Push-Location (Join-Path $projectRoot 'backend')
try { & .\mvnw.cmd --batch-mode verify; if ($LASTEXITCODE -ne 0) { throw 'Backend verification failed.' } }
finally { Pop-Location }
Push-Location (Join-Path $projectRoot 'frontend')
try {
    & npm.cmd ci; if ($LASTEXITCODE -ne 0) { throw 'Frontend install failed.' }
    & npm.cmd run check; if ($LASTEXITCODE -ne 0) { throw 'Frontend verification failed.' }
} finally { Pop-Location }
Push-Location $projectRoot
try { & docker compose config --quiet; if ($LASTEXITCODE -ne 0) { throw 'Compose validation failed. Initialize .env first.' } }
finally { Pop-Location }
