variable "region" {
  description = "AWS region for the registries"
  type        = string
  default     = "us-east-2"
}

variable "github_repository" {
  description = "Repository allowed to push images, as owner/name"
  type        = string

  validation {
    condition     = can(regex("^[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+$", var.github_repository))
    error_message = "Use the form owner/name, with no wildcards."
  }
}

variable "repositories" {
  description = "Image repositories to create"
  type        = set(string)
  default     = ["liberty-golden", "cutoff-service"]
}
