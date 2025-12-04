SHELL := pwsh.exe

.PHONY: setup test lint run-collector run-dashboard

setup:
	cd clients/kotlin-tracker; ./gradlew publishToMavenLocal
	cd services/collector-service; ./gradlew build
	cd web/dashboard; pnpm install

run-collector:
	cd services/collector-service; ./gradlew bootRun

run-dashboard:
	cd web/dashboard; pnpm dev

test:
	cd clients/kotlin-tracker; ./gradlew test
	cd services/collector-service; ./gradlew test
	cd web/dashboard; pnpm test

lint:
	cd web/dashboard; pnpm lint
