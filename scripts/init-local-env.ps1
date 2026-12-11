$envFile=Join-Path (Get-Location) ".env"
if(-not (Test-Path $envFile)){throw "Copy .env.example to .env before running this script"}

function New-RandomSecret([int]$ByteCount){
  $bytes=New-Object byte[] $ByteCount
  $rng=[System.Security.Cryptography.RandomNumberGenerator]::Create()
  try{$rng.GetBytes($bytes)}finally{$rng.Dispose()}
  return [Convert]::ToBase64String($bytes).TrimEnd('=').Replace('+','-').Replace('/','_')
}

function Set-EnvValue([string]$Text,[string]$Name,[string]$Value){
  $pattern="(?m)^$([regex]::Escape($Name))=.*$"
  if([regex]::IsMatch($Text,$pattern)){
    return [regex]::Replace($Text,$pattern,"$Name=$Value")
  }
  if($Text.Length -gt 0 -and -not $Text.EndsWith("`n")){$Text+="`r`n"}
  return "$Text$Name=$Value"
}

function Ensure-EnvSecret([string]$Text,[string]$Name,[int]$ByteCount){
  $pattern="(?m)^$([regex]::Escape($Name))=(.*)$"
  $match=[regex]::Match($Text,$pattern)
  if(-not $match.Success -or [string]::IsNullOrWhiteSpace($match.Groups[1].Value) -or
     $match.Groups[1].Value -eq "generate-locally"){
    return Set-EnvValue $Text $Name (New-RandomSecret $ByteCount)
  }
  return $Text
}

$content=Get-Content $envFile -Raw
$content=Ensure-EnvSecret $content "POSTGRES_PASSWORD" 24
$content=Ensure-EnvSecret $content "JWT_SECRET" 32
$content=Ensure-EnvSecret $content "GRAFANA_ADMIN_PASSWORD" 24
Set-Content -Path $envFile -Value $content -NoNewline
Write-Host "Ensured random local-only credentials in .env"
