# template-service

> **Note:** This is a template repository. When creating a new service, make sure to update the information in this `README.md` file to reflect the specifics of your new service.


## Description

Huspy template project for Spring Boot and Kotlin, following Huspy's modularization standards.

## Repository Structure

The repository is structured as follows:

```
/huspy-spring-template
├── core/
│   └── models/
├── infra/
|   ├── postgresql/
│   |   └── repositories/
│   └── * (other infrastructure modules)
├── web/
|   ├── requests/
|   ├── responses/
│   └── controllers/
└── application/
│    └── Application.kt
└── docker-compose.yaml
```

## Repository Architecture

### ObjectMapper Placement

ObjectMapper should be placed only in infra/web layers.

Following clean architecture principles, ObjectMapper should not live in the core domain modules. 
The domain should be completely agnostic to how data is serialized, transmitted, or stored. In that same line of logic, the core business rules should not be coupled to a specific framework. (e.g. Jackson)

## Getting Started

Clone the repository:

```bash
git clone https://github.com/huspy/huspy-spring-template.git
cd huspy-spring-template
```

## Installation

### Native installation

Requirements:

- Java 21
- JDK: eclipse-temurin:21

1. Generate a Private GitHub token and add it to your environment as follows(_This is required to ensure
   dependencies from private repositories can be installed_):

```dotenv
export GIT_USERNAME=github-username
export GIT_PASSWORD=${GITHUB_PRIVATE_ACCESS_TOKEN}
```

2. Install dependencies

```bash
./gradlew clean build
```

3. Run the application

```bash
./gradlew bootRun
```

Required environment variables:

| Name            | Description     | Value  |
|-----------------|-----------------|--------|
| SERVER_PORT     | HTTP port       | 8080   |
| ENABLE_API_DOCS | Enables Swagger | true   |
| LOG_LEVEL       | Log level       | INFO   |
| LOG_FORMAT      | Log format      | SIMPLE |

### Local Development

The repository is already installed with spring-boot-devtools and automatically restarts when changes are made. To
ensure changes are auto-compiled, run the following command:

```bash
./gradlew build --continuous
```

## Swagger

Swagger for the Application is supported out-of-the-box. To access the Swagger page:

[http://localhost:{PORT}/swagger-ui/index.html](http://localhost:{PORT}/swagger-ui/index.html)

## Kafka Consumers & Topic Initialization

When adding a **new Kafka consumer** to the service, you **must update the local Kafka initialization container** to ensure the required topics are created at startup.

### Why this is required

In local and non-production environments, Kafka consumers may start **before** their topics exist. This can lead to errors such as: `UNKNOWN_TOPIC_OR_PARTITION`

To prevent this, all consumer topics must be explicitly created by the `kafka-init` service defined in `docker-compose.yml`.

### What to do when adding a new consumer

1. Identify the **Kafka topic name(s)** used by the new consumer.
2. Open `docker-compose.yml`.
3. Update the `kafka-init` service to include the new topic(s) in the topic creation commands.

Example:

```yaml
kafka-topics --bootstrap-server kafka:29092 \
  --create --if-not-exists \
  --topic <new-topic-name> \
  --partitions 1 \
  --replication-factor 1
```

## Lint the Code

#### Native installation directly

* `./gradlew ktlintCheck` to see all the errors
* `./gradlew ktlintFormat` to fix them

## Test

#### Native installation directly

* `./gradlew test`

## Troubleshooting

### 1. Cleaning gradle dependency cache (--refresh-dependencies)

If you are experiencing issues with the Gradle cache, you can try running the following command:

```bash
./gradlew clean build --refresh-dependencies
```

## Deployment Process

#### Production Environment

1. Create a new branch for your feature or bug fix of the `main` branch
2. Make your changes adhere to the project's coding standards.
3. Submit a pull request to the `main` branch with a clear description of your changes and the problem it solves.
4. Merge your changes to the `main` branch
5. Run the Github
   action [Release And Trigger Production Pipeline](https://github.com/huspy/repo-name/actions/workflows/generate_new_tag.yml)
   on the `main` branch to create a tag.
6. The tag created should follow [semantic versioning](https://semver.org/) with the following format:
   `v{{MAJOR}}.{{MINOR}}.{{PATCH}}`
7. Open the repository on [Jenkins](https://jenkins-new.tool.huspy.net/blue/organizations/jenkins/Huspy%2Frepo-name)
   _(please update repo name in link)_ and build the newly created tag.

#### Development Environment

To ensure your changes are deployed on the `dev` environment, merge your changes into the `develop` branch.

## Contribution Guidelines

We appreciate your contributions to enhance and expand the capabilities of this project. We follow the
[Conventional Commits](https://www.conventionalcommits.org/en/v1.0.0/) specification to maintain a
consistent and meaningful commitment history.

Conventional Commits provide a standardized format for commit messages, making it easier to understand the history,
automate the release process, and generate a meaningful changelog.

Here are some examples of conventional commit messages:

```
feat(MB-1234): added a new feature
fix(AB-345): Fixed a bug
chore: update README.md
docs: update the documentation
```

**Please ensure your commit messages adhere to the conventional commits format.**
