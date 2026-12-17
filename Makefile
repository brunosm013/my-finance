.DEFAULT_GOAL := help

# SDK for adb: explicit SDK, local.properties, then ANDROID_HOME.
SDK ?= $(shell sed -n 's/^sdk\.dir=//p' local.properties 2>/dev/null)
ifeq ($(strip $(SDK)),)
SDK := $(ANDROID_HOME)
endif
ADB ?= $(if $(strip $(SDK)),$(SDK)/platform-tools/adb,adb)
ANDROID_CLI ?= android
# Leave empty to use the Android CLI's SDK (e.g. the Homebrew installation).
EMULATOR_SDK ?=
AVD ?=
SERIAL ?=
GRADLE_FLAGS ?= --console=plain
APK := app/build/outputs/apk/debug/app-debug.apk
APP_ID := com.example.myfinance
# MainActivity lives in the com.example source package; keep the application
# package (left side) aligned with applicationId from app/build.gradle.kts.
ACTIVITY := $(APP_ID)/com.example.MainActivity
DEVICE = $(if $(strip $(SERIAL)),-s "$(SERIAL)",)
CLI_SDK = $(if $(strip $(EMULATOR_SDK)),--sdk="$(EMULATOR_SDK)",)

.PHONY: help build debug release bundle install run launch stop devices logs clean lint test test-ui check tasks emulator-list emulator-start emulator-stop device-check

help: ## Lista os comandos disponíveis (padrão).
	@awk 'BEGIN {FS = ":.*## "} /^[a-z-]+:.*## / {printf "  make %-17s %s\n", $$1, $$2}' $(MAKEFILE_LIST)
	@printf '\nOpções: SERIAL=emulator-5554 AVD=nome EMULATOR_SDK=/caminho/sdk\n'
	@printf 'Outras: SDK=/caminho/sdk ADB=/caminho/adb GRADLE_FLAGS="--console=plain --stacktrace"\n'

build: ## Gera o APK debug.
	./gradlew :app:assembleDebug $(GRADLE_FLAGS)

debug: build ## Alias de build para gerar o APK debug.

release: ## Gera APK release (sem assinatura de distribuição configurada).
	./gradlew :app:assembleRelease $(GRADLE_FLAGS)

bundle: ## Gera AAB release (assinatura de publicação ainda não configurada).
	./gradlew :app:bundleRelease $(GRADLE_FLAGS)

device-check:
	@"$(ADB)" $(DEVICE) get-state >/dev/null || { printf 'Abra um emulador ou selecione um dispositivo com SERIAL=...\n' >&2; exit 1; }

install: device-check build ## Compila e instala no emulador (ou SERIAL), preservando dados.
	"$(ADB)" $(DEVICE) install -r "$(APK)"

run: install ## Compila, instala e abre o app no emulador (ou SERIAL).
	"$(ADB)" $(DEVICE) shell am start -W -n "$(ACTIVITY)"

launch: device-check ## Abre o app já instalado, sem compilar.
	"$(ADB)" $(DEVICE) shell am start -W -n "$(ACTIVITY)"

stop: device-check ## Encerra o app, sem apagar dados.
	"$(ADB)" $(DEVICE) shell am force-stop "$(APP_ID)"

devices: ## Lista dispositivos e emuladores conectados e seus seriais.
	"$(ADB)" devices -l

logs: device-check ## Acompanha logs do processo atual do app; Ctrl+C para sair.
	@pid=$$("$(ADB)" $(DEVICE) shell pidof -s "$(APP_ID)"); \
	if [ -z "$$pid" ]; then printf 'App não está aberto. Execute make launch ou make run.\n' >&2; exit 1; fi; \
	"$(ADB)" $(DEVICE) logcat --pid="$$pid"

lint: ## Executa Android Lint da variante debug.
	./gradlew :app:lintDebug $(GRADLE_FLAGS)

test: ## Executa testes unitários do módulo Android.
	./gradlew :app:testDebugUnitTest $(GRADLE_FLAGS)

check: lint test ## Executa lint e testes unitários Android/host.

test-ui: ## Executa testes de interface no dispositivo conectado; aceita SERIAL=...
	$(if $(strip $(SERIAL)),ANDROID_SERIAL="$(SERIAL)" ,)./gradlew :app:connectedDebugAndroidTest $(GRADLE_FLAGS)

clean: ## Limpa artefatos de build, sem apagar SDK, caches globais ou dados do app.
	./gradlew clean $(GRADLE_FLAGS)

tasks: ## Lista todas as tarefas Gradle disponíveis.
	./gradlew tasks --all $(GRADLE_FLAGS)

emulator-list: ## Lista AVDs pelo Android CLI.
	"$(ANDROID_CLI)" $(CLI_SDK) emulator list

emulator-start: ## Abre o único AVD ou mostra um menu; AVD=nome é opcional.
	@bash scripts/emulator.sh start "$(ANDROID_CLI)" "$(EMULATOR_SDK)" "$(ADB)" "$(AVD)"

emulator-stop: ## Desliga o único emulador ligado ou mostra um menu; AVD=nome é opcional.
	@bash scripts/emulator.sh stop "$(ANDROID_CLI)" "$(EMULATOR_SDK)" "$(ADB)" "$(AVD)"
