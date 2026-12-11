$ErrorActionPreference="Stop"

$envFile=Join-Path (Get-Location) ".env"
$composeFile="docker-compose.recovery.yml"
if(-not (Test-Path $envFile)){throw "Create local credentials first with scripts/init-local-env.ps1"}
if(-not (Test-Path $composeFile)){throw "Recovery Compose file not found: $composeFile"}

$values=@{}
Get-Content $envFile | ForEach-Object {
  if($_ -match '^([^#=]+)=(.*)$'){$values[$matches[1]]=$matches[2]}
}
$database=if($values.ContainsKey("POSTGRES_DB")){$values.POSTGRES_DB}else{"serviceops"}
$username=if($values.ContainsKey("POSTGRES_USER")){$values.POSTGRES_USER}else{"serviceops"}
$projectName="serviceops-recovery-$([guid]::NewGuid().ToString('N'))"
$backupDir=Join-Path $env:TEMP $projectName
$composeArgs=@("-p",$projectName,"-f",$composeFile)

try{
  docker compose @composeArgs up -d --wait backend
  if($LASTEXITCODE -ne 0){throw "Could not start the isolated recovery database"}
  $container=(& docker compose @composeArgs ps -q postgres).Trim()
  if(-not $container){throw "The isolated recovery database container was not created"}

  docker compose @composeArgs stop backend
  if($LASTEXITCODE -ne 0){throw "Could not stop the application before restoring the database"}

  $marker="recovery-$([guid]::NewGuid().ToString('N'))@example.invalid"
  $insert="INSERT INTO users (email,password_hash,role,display_name) VALUES ('$marker','recovery-test-hash','USER','Recovery marker');"
  docker exec $container psql -v ON_ERROR_STOP=1 -U $username -d $database -c $insert
  if($LASTEXITCODE -ne 0){throw "Could not insert recovery marker"}

  & .\scripts\backup-db.ps1 -OutputDir $backupDir -Database $database -Username $username -ComposeFile $composeFile -ProjectName $projectName
  if($LASTEXITCODE -ne 0){throw "Database backup failed"}
  $backup=Get-ChildItem $backupDir -Filter "serviceops-*.dump" -File |
    Sort-Object LastWriteTime -Descending | Select-Object -First 1
  if(-not $backup){throw "No backup file was created"}

  $delete="DELETE FROM users WHERE email='$marker';"
  docker exec $container psql -v ON_ERROR_STOP=1 -U $username -d $database -c $delete
  if($LASTEXITCODE -ne 0){throw "Could not simulate data loss"}
  $count=& docker exec $container psql -v ON_ERROR_STOP=1 -U $username -d $database -tAc "SELECT count(*) FROM users WHERE email='$marker';"
  if($LASTEXITCODE -ne 0){throw "Could not verify simulated data loss"}
  if($count.Trim() -ne "0"){throw "Recovery marker was not deleted"}

  & .\scripts\restore-db.ps1 -File $backup.FullName -Database $database -Username $username -ComposeFile $composeFile -ProjectName $projectName
  if($LASTEXITCODE -ne 0){throw "Database restore failed"}
  $restored=& docker exec $container psql -v ON_ERROR_STOP=1 -U $username -d $database -tAc "SELECT count(*) FROM users WHERE email='$marker';"
  if($LASTEXITCODE -ne 0){throw "Could not verify the restored database"}
  if($restored.Trim() -ne "1"){throw "Recovery marker was not restored"}

  Write-Host "Recovery test passed: isolated backup restored the deleted marker."
}finally{
  docker compose @composeArgs down --volumes --remove-orphans
  $cleanupExit=$LASTEXITCODE
  if(Test-Path -LiteralPath $backupDir){Remove-Item -LiteralPath $backupDir -Recurse -Force}
  if($cleanupExit -ne 0){throw "Could not remove the isolated recovery environment"}
}
