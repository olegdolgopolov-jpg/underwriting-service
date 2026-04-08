# huspy-spring-template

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

## Prerequisites

- Docker
- Java 17+
- Gradle

## Getting Started

Clone the repository:

```bash
git clone https://github.com/huspy/huspy-spring-template.git
cd huspy-spring-template
```

Installing dependencies through `docker-compose`:

```bash
docker-compose up -d
```

Required environment variables:

| Name             | Description     | Value  |
|------------------|-----------------|--------|
| SERVER_PORT      | HTTP port       | 8080   |  
| ENABLE_API_DOCS  | Enables Swagger | true   |
| LOGBACK_APPENDER | Log formatting  | STDOUT |

How to build:

```bash
./gradlew clean build
```

How to run:

```bash
./gradlew bootRun
```

How to test:

```bash
./gradlew test
```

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
5. Run the Github action [Release And Trigger Production Pipeline](https://github.com/huspy/repo-name/actions/workflows/generate_new_tag.yml) _(please update repo name in link)_
   on the `main` branch to create a tag.
6. The tag created should follow [semantic versioning](https://semver.org/) with the following format: `v{{MAJOR}}.{{MINOR}}.{{PATCH}}`
7. Open the repository on [Jenkins](https://jenkins-new.tool.huspy.net/blue/organizations/jenkins/Huspy%2Frepo-name) _(please update repo name in link)_ and build the newly created tag.


#### Development Environment

To ensure your changes are deployed on the `dev` environment, merge your changes into the `develop` branch.

## Contribution Guidelines
We appreciate your contributions to enhance and expand the capabilities of this project. We follow the
[Conventional Commits](https://www.conventionalcommits.org/en/v1.0.0/) specification to maintain a
consistent and meaningful commitment history.

Conventional Commits provide a standardized format for commit messages, making it easier to understand the history, automate the release process, and generate a meaningful changelog.

Here are some examples of conventional commit messages:
```
feat(MB-1234): added a new feature
fix(AB-345): Fixed a bug
chore: update README.md
docs: update the documentation
```

**Please ensure your commit messages adhere to the conventional commits format.**
