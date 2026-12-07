param([switch]$LocalMailpit)
$ErrorActionPreference = 'Stop'
$accountProjectRoot = Split-Path $PSScriptRoot -Parent
$accountEnvironmentPath = Join-Path $accountProjectRoot '.env'
if (-not (Test-Path -LiteralPath $accountEnvironmentPath)) { throw 'Initialize the existing local environment first.' }
$accountContent = [IO.File]::ReadAllText($accountEnvironmentPath)
if ($accountContent -notmatch '(?m)^AUTH_OTP_KEY=\S+') {
    $accountBytes = [byte[]]::new(32)
    [Security.Cryptography.RandomNumberGenerator]::Fill($accountBytes)
    $accountKey = 'AUTH_OTP_KEY=' + [Convert]::ToBase64String($accountBytes)
    if ($accountContent -match '(?m)^AUTH_OTP_KEY=.*$') {
        $accountContent = [regex]::Replace($accountContent, '(?m)^AUTH_OTP_KEY=.*$', $accountKey)
    } else { $accountContent += "`n$accountKey`n" }
}
if ($LocalMailpit) {
    if ($accountContent -notmatch '(?m)^SPRING_PROFILES_ACTIVE=dev\s*$') { throw 'Local Mailpit requires the existing dev profile.' }
    $accountLocalSettings = @{
        AUTH_EMAIL_ENABLED='true'; AUTH_MAIL_FROM='brewskill@local.test'
        AUTH_SMTP_HOST='mailpit'; AUTH_SMTP_PORT='1025'; AUTH_SMTP_AUTH='false'; AUTH_SMTP_STARTTLS='false'
    }
    foreach ($accountSetting in $accountLocalSettings.GetEnumerator()) {
        $accountPattern = '(?m)^' + $accountSetting.Key + '=.*$'
        $accountLine = $accountSetting.Key + '=' + $accountSetting.Value
        if ($accountContent -match $accountPattern) { $accountContent = [regex]::Replace($accountContent,$accountPattern,$accountLine) }
        else { $accountContent += "`n$accountLine`n" }
    }
}
[IO.File]::WriteAllText($accountEnvironmentPath,$accountContent,[Text.UTF8Encoding]::new($false))
Write-Output 'Account security environment initialized. No secret values were printed.'
