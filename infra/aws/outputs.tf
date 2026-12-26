output "repository_urls" {
  description = "Where to push each image"
  value       = { for name, r in aws_ecr_repository.this : name => r.repository_url }
}

output "push_role_arn" {
  description = "Role for the GitHub pipeline to assume"
  value       = aws_iam_role.image_push.arn
}
