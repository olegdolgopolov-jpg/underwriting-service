FROM eclipse-temurin:21-alpine

# Set Environment Variables
ENV APP_HOME=/usr/src/app \
    DEBIAN_FRONTEND=noninteractive \
    TZ=UTC

RUN mkdir -p ${APP_HOME} && \
    apk update && \
    apk upgrade --no-cache && \
    apk add --update --no-cache git

# Set work directory
WORKDIR ${APP_HOME}

# Set Timezone
RUN ln -snf /usr/share/zoneinfo/${TZ} /etc/localtime && echo ${TZ} > /etc/timezone

# Set the GitHub Token
# The following git configuration is required to ensure dependencies from private repositories can be installed.
ARG GITHUB_TOKEN
ARG GITHUB_USERNAME
ENV GIT_USERNAME="${GITHUB_USERNAME}" \
    GIT_PASSWORD="${GITHUB_TOKEN}"

USER ${USER}

## Setup Gradle
COPY gradlew ${APP_HOME}
COPY gradle/ ${APP_HOME}/gradle/
RUN ./gradlew --no-daemon

# Build application
COPY . ${APP_HOME}

# Build the application and delete the source code and only keep the jar file
RUN ./gradlew clean bootJar --no-daemon && \
    cp ${APP_HOME}/application/build/libs/*.jar ${APP_HOME}/../ && \
    rm -rf ${APP_HOME} && \
    mkdir -p ${APP_HOME} && \
    mv ${APP_HOME}/../application.jar ${APP_HOME}/application.jar

EXPOSE 5000
