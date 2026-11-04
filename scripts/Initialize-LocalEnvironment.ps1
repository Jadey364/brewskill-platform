param([string]$EnvironmentFile = (Join-Path (Split-Path $PSScriptRoot -Parent) '.env'))
$ErrorActionPreference = 'Stop'
$templatePath = Join-Path (Split-Path $PSScriptRoot -Parent) '.env.example'
$environmentPath = [IO.Path]::GetFullPath($EnvironmentFile)
if (-not (Test-Path -LiteralPath $environmentPath)) {
    Copy-Item -LiteralPath $templatePath -Destination $environmentPath -ErrorAction Stop
}
$contents = [IO.File]::ReadAllText($environmentPath)
$passwordLine = [regex]::Match($contents, '(?m)^POSTGRES_PASSWORD=([^\r\n]*)')
if ($passwordLine.Success -and -not [string]::IsNullOrWhiteSpace($passwordLine.Groups[1].Value)) {
    Write-Output 'Existing local environment preserved.'
    return
}
$bytes = New-Object byte[] 32
$generator = [Security.Cryptography.RandomNumberGenerator]::Create()
try { $generator.GetBytes($bytes) } finally { $generator.Dispose() }
$replacement = 'POSTGRES_PASSWORD=' + ([BitConverter]::ToString($bytes)).Replace('-', '').ToLowerInvariant()
if ($passwordLine.Success) {
    $contents = $contents.Remove($passwordLine.Index, $passwordLine.Length).Insert($passwordLine.Index, $replacement)
} else { $contents = $contents.TrimEnd() + "`n" + $replacement + "`n" }
[IO.File]::WriteAllText($environmentPath, $contents, (New-Object Text.UTF8Encoding($false)))
Write-Output 'Local database password generated privately. Existing settings preserved.'
