param(
  [string]$Cluster="kind"
)

$Namespace="serviceops-development"
$backendImage="ghcr.io/replace-me/serviceops-backend:development"
$frontendImage="ghcr.io/replace-me/serviceops-frontend:development"
if(-not (kind get clusters | Where-Object {$_ -eq $Cluster})){throw "Kind cluster '$Cluster' was not found"}

docker build -t $backendImage .\backend
if($LASTEXITCODE -ne 0){throw "Backend image build failed"}
docker build -t $frontendImage .\frontend
if($LASTEXITCODE -ne 0){throw "Frontend image build failed"}
kind load docker-image $backendImage --name $Cluster
if($LASTEXITCODE -ne 0){throw "Could not load backend image into Kind"}
kind load docker-image $frontendImage --name $Cluster
if($LASTEXITCODE -ne 0){throw "Could not load frontend image into Kind"}

$envFile=Join-Path (Get-Location) ".env"
if(-not (Test-Path $envFile)){throw "Create local credentials first with scripts/init-local-env.ps1"}
$values=@{}
Get-Content $envFile | ForEach-Object {
  if($_ -match '^([^#=]+)=(.*)$'){$values[$matches[1]]=$matches[2]}
}
kubectl create namespace $Namespace --dry-run=client -o yaml | kubectl apply -f -
kubectl create secret generic serviceops-secrets -n $Namespace `
  --from-literal=POSTGRES_USER=$($values.POSTGRES_USER) `
  --from-literal=POSTGRES_PASSWORD=$($values.POSTGRES_PASSWORD) `
  --from-literal=JWT_SECRET=$($values.JWT_SECRET) `
  --dry-run=client -o yaml | kubectl apply -f -
kubectl apply -k .\kubernetes\overlays\development
if($LASTEXITCODE -ne 0){throw "Kustomize deployment failed"}
kubectl rollout status deployment/backend -n $Namespace --timeout=180s
kubectl rollout status deployment/frontend -n $Namespace --timeout=180s
