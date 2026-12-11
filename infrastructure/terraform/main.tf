terraform {
  required_providers {
    kubernetes = {
      source = "hashicorp/kubernetes"
      version = "~> 2.33"
    }
  }
}

provider "kubernetes" {
  config_path = "~/.kube/config"
}

# Optional namespace provisioning is a local/in-cluster example.
# The Kustomize manifests remain the source of truth for application resources.
resource "kubernetes_namespace" "serviceops" {
  metadata {
    name = "serviceops-terraform"
  }
}
