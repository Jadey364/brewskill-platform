#requires -Version 7.2
param([string]$KeyDirectory = (Join-Path (Split-Path $PSScriptRoot -Parent) 'private-assets/auth'))
$ErrorActionPreference = 'Stop'
$privateKeyPath = Join-Path $KeyDirectory 'private.pem'
$publicKeyPath = Join-Path $KeyDirectory 'public.pem'
$privateExists = Test-Path -LiteralPath $privateKeyPath
$publicExists = Test-Path -LiteralPath $publicKeyPath
if ($privateExists -and $publicExists) {
    Write-Output 'Existing authentication keys preserved.'
    return
}
if ($privateExists -or $publicExists) { throw 'Incomplete key pair. Existing files were preserved; provision a matching pair explicitly.' }
$null = New-Item -ItemType Directory -Path $KeyDirectory -Force
$keyPair = [Security.Cryptography.RSA]::Create(3072)
try {
    [IO.File]::WriteAllText($privateKeyPath, $keyPair.ExportPkcs8PrivateKeyPem())
    [IO.File]::WriteAllText($publicKeyPath, $keyPair.ExportSubjectPublicKeyInfoPem())
} finally { $keyPair.Dispose() }
Write-Output 'Development authentication keys created privately. Restrict access to the private key.'
