# Requires PowerShell 7, Python 3 and the existing local Docker Compose runtime.
[CmdletBinding()]
param(
    [switch]$Apply,
    [switch]$Verify,
    [switch]$Replace,
    [string]$Confirm = ''
)
$ErrorActionPreference = 'Stop'
$arguments = @((Join-Path $PSScriptRoot 'demo/prepare.py'))
if ($Apply) { $arguments += '--apply' }
if ($Verify) { $arguments += '--verify' }
if ($Replace) { $arguments += '--replace' }
if ($Confirm) { $arguments += @('--confirm', $Confirm) }
& python @arguments
if ($LASTEXITCODE -ne 0) { throw 'Demo preparation failed. Read the reported backup/journal before retrying.' }
