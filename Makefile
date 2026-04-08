#!make

# The service name option
service ?=

# The default options value when running a target
options ?=

# The default command to execute when spawning up api container
cmd ?= sh

docker-cmd := docker compose -f ./docker-compose.yml

# Ensure that make invocation is not run sequentially
.NOTPARALLEL:

.DEFAULT_GOAL := help

help:
	@echo ''
	@echo 'Usage: make [TARGET] [EXTRA_ARGUMENTS]'
	@echo 'Targets:'
	@echo '  build [OPTIONAL:service=[SERVICE_NAME]] [OPTIONAL:options=[OPTIONS]]                   build docker image for the application'
	@echo '  start [OPTIONAL:service=[SERVICE_NAME]] [OPTIONAL:options=[OPTIONS]]                   start all the containers based on the environment'
	@echo '  stop [OPTIONAL:service=[SERVICE_NAME]] [OPTIONAL:options=[OPTIONS]]                    stop all running containers'
	@echo '  login service=[SERVICE_NAME] [OPTIONAL:options=[OPTIONS]] [OPTIONAL:cmd=[COMMAND]]     login into a currently running container'
	@echo '  run service=[SERVICE_NAME] [OPTIONAL:options=[OPTIONS]] [OPTIONAL:cmd=[COMMAND]]       spawn a temporary container for the service to run a command'
	@echo '  logs [OPTIONAL:service=[SERVICE_NAME]] [OPTIONAL:options=[OPTIONS]]                    view outputs from the containers'
	@echo '  clean [OPTIONAL:options=[OPTIONS]]                                                     remove all the docker images and containers for the application'
	@echo '  list                                                                                   list all running containers'
	@echo '  stats                                                                                  show system statistics from all the running containers'
	@echo '  install                                                                                fresh installation for the application to run'
	@echo '  docker compose-command=[DOCKER_COMPOSE_COMMAND_AND_OPTIONS]                            run a docker-compose command for the project'
	@echo '  format                                                                                 format the application code'
	@echo '  lint                                                                                   lint the application code'
	@echo '  lint-fix                                                                               Fix the issues reported by the linter'
	@echo ''

.PHONY: build .build-service
build:
ifneq ("$(service)","")
	@make .build-service
else
	@make .build-service service=postgres
	@make .build-service service=kafka
	@make .build-service service=api
endif

.build-service:
	$(docker-cmd) build --force-rm --compress $(options) $(service)

.PHONY: start .start-service
start:
ifneq ("$(service)","")
	@make .start-service
else
	@make .start-service service=postgres
	@make .start-service service=kafka
	@make .start-service service=api
endif

.start-service:
	$(docker-cmd) up -d --no-build $(options) $(service)

.PHONY: stop
stop:
	$(docker-cmd) stop $(options) $(service)

.PHONY: login
login:
ifeq ("$(service)","")
	@echo ''
	@echo 'Missing parameter: [SERVICE_NAME]'
	@echo ''
	@echo 'Usage: make login service=[SERVICE_NAME] [OPTIONAL:options=[OPTIONS]] [OPTIONAL:cmd=[COMMAND]]'
	@echo ''
else
	$(docker-cmd) exec $(options) $(service) $(cmd)
endif

.PHONY: run
run:
ifeq ("$(service)","")
	@echo ''
	@echo 'Missing parameter: [SERVICE_NAME]'
	@echo ''
	@echo 'Usage: make run service=[SERVICE_NAME] [OPTIONAL:options=[OPTIONS]] [OPTIONAL:cmd=[COMMAND]]'
	@echo ''
else
	$(docker-cmd) run --rm $(options) $(service) $(cmd)
endif

.PHONY: logs
logs:
	$(docker-cmd) logs --follow --timestamps $(options) $(service)

.PHONY: clean
clean:
	$(docker-cmd) down --remove-orphans $(options)

.PHONY: list
list:
	$(docker-cmd) ps

.PHONY: stats
stats:
	$(docker-cmd) ps -q | xargs docker stats

.PHONY: install
install:
	make build
	@make start service=postgres
	@make start service=kafka
	@echo 'Sleeping for 120 secs, to wait for Postgres to Bootup'
	@sleep 120
	@make run service=api cmd="./gradlew clean"
	@make run service=api cmd="./gradlew build"

.PHONY: docker
docker:
ifeq ("$(compose-command)","")
	@echo ''
	@echo 'Missing parameter: [DOCKER_COMPOSE_COMMAND_AND_OPTIONS]'
	@echo ''
	@echo 'Usage: make docker compose-command=[DOCKER_COMPOSE_COMMAND_AND_OPTIONS]'
	@echo ''
else
	$(docker-cmd) $(compose-command)
endif

.PHONY: test
test:
	make run service=api cmd="./gradlew build"
	make run service=api cmd="./gradlew test"

.PHONY: lint
lint:
	make run service=api cmd="./gradlew ktlintCheck"

.PHONY: lint-fix
lint-fix:
	make run service=api cmd="./gradlew ktlintFormat"
