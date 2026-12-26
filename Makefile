.PHONY: help test image smoke kind-test lint terraform clean
help: ## Show the available commands
	@grep -E '^[a-z-]+:.*##' $(MAKEFILE_LIST) | sed 's/:.*##/\t/' | expand -t 14
test: ## Unit tests and WAR
	mvn -B -ntp -f app/pom.xml verify
image: test ## Golden image, then the application image
	docker build -t liberty-golden:dev images/liberty
	docker build -t cutoff-service:dev app
smoke: image ## Run the image as a random user and check it
	scripts/smoke.sh cutoff-service:dev
kind-test: image ## Deploy to a local cluster and restart under load
	scripts/kind-test.sh
lint: ## Chart checks
	for p in openshift eks kind; do helm lint --strict charts/liberty-service -f deploy/cutoff-service/values-$$p.yaml || exit 1; done
terraform: ## Terraform checks, no AWS account needed
	cd infra/aws && terraform fmt -check -recursive && terraform init -backend=false && terraform validate && terraform test
clean: ## Remove build output and the local cluster
	rm -rf app/target
	kind delete cluster --name golden-path
