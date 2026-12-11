param(
  [string]$OutputDir="backups",
  [string]$Database="serviceops",
  [string]$Username="serviceops",
  [int]$RetentionDays=14,
  [string]$ComposeFile="docker-compose.yml",
  [string]$ProjectName
)

$composeArgs=@("-f",$ComposeFile)
if($ProjectName){$composeArgs=@("-p",$ProjectName)+$composeArgs}
$container=(& docker compose @composeArgs ps -q postgres).Trim()
if(-not $container){throw "The postgres Compose service is not running"}
New-Item -ItemType Directory -Force -Path $OutputDir | Out-Null
$stamp=Get-Date -Format "yyyyMMdd-HHmmss"
$fileName="serviceops-$stamp.dump"
$containerFile="/tmp/$fileName"
$file=Join-Path $OutputDir $fileName

docker exec $container pg_dump -U $Username -Fc -f $containerFile $Database
if($LASTEXITCODE -ne 0){throw "pg_dump failed"}
docker cp "${container}:$containerFile" $file
if($LASTEXITCODE -ne 0){throw "Could not copy database dump from container"}
docker exec $container rm -f $containerFile

$cutoff=(Get-Date).AddDays(-$RetentionDays)
Get-ChildItem -Path $OutputDir -Filter "serviceops-*.dump" -File |
  Where-Object {$_.LastWriteTime -lt $cutoff} |
  Remove-Item -Force

Write-Host "Backup created: $file"
