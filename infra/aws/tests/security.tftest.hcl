# Uses a mock provider, so it needs no AWS account and creates nothing.
mock_provider "aws" {}

variables {
  github_repository = "example/liberty-golden-path"
}

run "only_main_branch_can_push" {
  assert {
    condition     = jsondecode(aws_iam_role.image_push.assume_role_policy).Statement[0].Condition.StringEquals["token.actions.githubusercontent.com:sub"] == "repo:example/liberty-golden-path:ref:refs/heads/main"
    error_message = "The push role must trust only the main branch of one repository."
  }
}

run "tags_are_immutable_and_scanned" {
  assert {
    condition     = alltrue([for r in aws_ecr_repository.this : r.image_tag_mutability == "IMMUTABLE" && r.image_scanning_configuration[0].scan_on_push])
    error_message = "Every repository needs immutable tags and scanning."
  }
}

run "wildcard_repository_is_rejected" {
  command = plan

  variables {
    github_repository = "example/*"
  }

  expect_failures = [var.github_repository]
}
