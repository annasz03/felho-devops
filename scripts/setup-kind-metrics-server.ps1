[CmdletBinding()]
param(
  [string]$Cluster = "serviceops-lab"
)

$ErrorActionPreference = "Stop"

$Namespace = "kube-system"
$Version = "v0.9.1"
$Image = "registry.k8s.io/metrics-server/metrics-server:$Version"
$Context = "kind-$Cluster"
$Manifest = "https://github.com/kubernetes-sigs/metrics-server/releases/download/$Version/components.yaml"
$InsecureTlsArgument = "--kubelet-insecure-tls"

foreach ($CommandName in @("kind", "kubectl")) {
  if (-not (Get-Command $CommandName -ErrorAction SilentlyContinue)) {
    throw "Required command '$CommandName' was not found"
  }
}
$KubectlPath = (Get-Command kubectl).Source

$Clusters = @(& kind get clusters)
if ($LASTEXITCODE -ne 0) {
  throw "Could not list local Kind clusters"
}
if ($Clusters -notcontains $Cluster) {
  throw "Kind cluster '$Cluster' was not found; refusing to target a non-Kind cluster"
}

$Contexts = @(& kubectl config get-contexts -o name)
if ($LASTEXITCODE -ne 0) {
  throw "Could not list kubectl contexts"
}
if ($Contexts -notcontains $Context) {
  throw "Expected Kind context '$Context' was not found"
}

$NeedsApply = $false
$DeploymentJson = & kubectl get deployment metrics-server -n $Namespace --context $Context -o json --ignore-not-found
if ($LASTEXITCODE -ne 0) {
  throw "Could not inspect the metrics-server Deployment"
}
if ([string]::IsNullOrWhiteSpace(($DeploymentJson -join ""))) {
  $NeedsApply = $true
} else {
  $Deployment = ($DeploymentJson -join "`n") | ConvertFrom-Json
  $MetricsServerContainer = @($Deployment.spec.template.spec.containers |
    Where-Object { $_.name -eq "metrics-server" }) | Select-Object -First 1
  if (-not $MetricsServerContainer -or $MetricsServerContainer.image -ne $Image) {
    $NeedsApply = $true
  }
}

$RequiredResources = @(
  @{ Type = "serviceaccount"; Name = "metrics-server"; Namespace = $Namespace },
  @{ Type = "service"; Name = "metrics-server"; Namespace = $Namespace },
  @{ Type = "apiservice"; Name = "v1beta1.metrics.k8s.io"; Namespace = $null }
)
foreach ($Resource in $RequiredResources) {
  $ResourceArgs = @("get", $Resource.Type, $Resource.Name, "--context", $Context, "-o", "name", "--ignore-not-found")
  if ($Resource.Namespace) {
    $ResourceArgs += @("-n", $Resource.Namespace)
  }
  $ResourceResult = & kubectl @ResourceArgs
  if ($LASTEXITCODE -ne 0 -or [string]::IsNullOrWhiteSpace(($ResourceResult -join ""))) {
    $NeedsApply = $true
  }
}

if ($NeedsApply) {
  Write-Host "Applying metrics-server $Version to Kind context '$Context'"
  & kubectl apply --context $Context -f $Manifest
  if ($LASTEXITCODE -ne 0) {
    throw "Applying metrics-server $Version failed"
  }
}

$DeploymentJson = & kubectl get deployment metrics-server -n $Namespace --context $Context -o json
if ($LASTEXITCODE -ne 0) {
  throw "Could not read the metrics-server Deployment"
}
$Deployment = ($DeploymentJson -join "`n") | ConvertFrom-Json
$Containers = @($Deployment.spec.template.spec.containers)
$ContainerIndex = -1
for ($Index = 0; $Index -lt $Containers.Count; $Index++) {
  if ($Containers[$Index].name -eq "metrics-server") {
    $ContainerIndex = $Index
    break
  }
}
if ($ContainerIndex -lt 0) {
  throw "The metrics-server container was not found in its Deployment"
}
if ($Containers[$ContainerIndex].image -ne $Image) {
  throw "Expected metrics-server image '$Image', found '$($Containers[$ContainerIndex].image)'"
}
if ($null -eq $Containers[$ContainerIndex].args) {
  throw "The metrics-server container has no argument list to patch"
}

$Arguments = @($Containers[$ContainerIndex].args)
if ($Arguments -notcontains $InsecureTlsArgument) {
  $UpdatedArguments = @($Arguments + $InsecureTlsArgument)
  $PatchOperations = @(
    @{
      op = "replace"
      path = "/spec/template/spec/containers/$ContainerIndex/args"
      value = $UpdatedArguments
    }
  )
  $Patch = ConvertTo-Json -InputObject $PatchOperations -Depth 10 -Compress
  $PatchFile = Join-Path ([System.IO.Path]::GetTempPath()) ([guid]::NewGuid().ToString() + ".json")
  try {
    Set-Content -Path $PatchFile -Value $Patch -Encoding ASCII -NoNewline
    & kubectl patch deployment metrics-server -n $Namespace --context $Context --type=json --patch-file $PatchFile
    $PatchExitCode = $LASTEXITCODE
    if ($PatchExitCode -ne 0) {
      throw "Adding the local Kind-only TLS workaround failed"
    }
  } finally {
    if (Test-Path -LiteralPath $PatchFile) {
      Remove-Item -LiteralPath $PatchFile -Force
    }
  }
}

& kubectl rollout status deployment/metrics-server -n $Namespace --context $Context --timeout=180s
if ($LASTEXITCODE -ne 0) {
  throw "metrics-server did not become ready"
}

Write-Host "Waiting for the Kubernetes Metrics API to return node metrics"
$Deadline = (Get-Date).AddSeconds(120)
$TopOutputFile = [System.IO.Path]::GetTempFileName()
$MetricsErrorFile = Join-Path ([System.IO.Path]::GetTempPath()) ([guid]::NewGuid().ToString() + ".log")
try {
  do {
    Remove-Item -LiteralPath $TopOutputFile, $MetricsErrorFile -Force -ErrorAction SilentlyContinue
    $TopProcess = Start-Process -FilePath $KubectlPath `
      -ArgumentList @("top", "nodes", "--context", $Context, "--request-timeout=5s") `
      -NoNewWindow -Wait -PassThru `
      -RedirectStandardOutput $TopOutputFile `
      -RedirectStandardError $MetricsErrorFile
    $TopExitCode = $TopProcess.ExitCode
    if ($TopExitCode -eq 0) {
      Get-Content -Path $TopOutputFile
      break
    }
    Start-Sleep -Seconds 5
  } while ((Get-Date) -lt $Deadline)

  if ($TopExitCode -ne 0) {
    $MetricsError = Get-Content -Path $MetricsErrorFile -Raw -ErrorAction SilentlyContinue
    throw "Metrics API did not return node metrics within 120 seconds: $MetricsError"
  }
} finally {
  Remove-Item -LiteralPath $TopOutputFile, $MetricsErrorFile -Force -ErrorAction SilentlyContinue
}

Write-Host "Local Kind metrics-server setup and verification succeeded."
