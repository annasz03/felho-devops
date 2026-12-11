param(
  [Parameter(Mandatory=$true)][string]$File,
  [string]$Database="serviceops",
  [string]$Username="serviceops",
  [string]$ComposeFile="docker-compose.yml",
  [string]$ProjectName
)

if(-not (Test-Path $File)){throw "Backup file not found: $File"}
$composeArgs=@("-f",$ComposeFile)
if($ProjectName){$composeArgs=@("-p",$ProjectName)+$composeArgs}
$container=(& docker compose @composeArgs ps -q postgres).Trim()
if(-not $container){throw "The postgres Compose service is not running"}
$containerFile="/tmp/serviceops-restore.dump"

docker cp (Resolve-Path $File).Path "${container}:$containerFile"
if($LASTEXITCODE -ne 0){throw "Could not copy backup into database container"}
docker exec $container pg_restore --clean --if-exists --no-owner --username $Username --dbname $Database $containerFile
if($LASTEXITCODE -ne 0){throw "pg_restore failed"}
docker exec $container rm -f $containerFile
Write-Host "Database restored from $File"
