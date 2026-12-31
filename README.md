# Orange HRM Web App Test Automation Project

![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-C71A36?logo=apachemaven&logoColor=white)
![Selenium](https://img.shields.io/badge/Selenium-4.55.0-43B02A?logo=selenium&logoColor=white)
![Cucumber](https://img.shields.io/badge/Cucumber-8.1.0-23D96C?logo=cucumber&logoColor=white)
![JUnit](https://img.shields.io/badge/JUnit-4.13.2-25A162?logo=junit5&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-2496ED?logo=docker&logoColor=white)
![Jenkins](https://img.shields.io/badge/Jenkins-D24939?logo=jenkins&logoColor=white)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)


UI test automation for the [OrangeHRM demo app](https://opensource-demo.orangehrmlive.com/web/index.php/auth/login), written as Cucumber BDD scenarios on top of Selenium WebDriver.

## Tech Stack
- Java 21, Maven
- Selenium WebDriver, Cucumber (BDD)
- JUnit Platform Suite (runners) and JUnit assertions
- JavaFaker for test data
- maven-cucumber-reporting for HTML reports
- Design: Page Object Model, Singleton-style thread-local `Driver`

## Covered Features
| Feature | Tag | File |
|---|---|---|
| Login (valid and invalid credentials) | `@login` | `src/test/resources/features/login.feature` |
| PIM - add new employees | `@pim` | `src/test/resources/features/pim.feature` |

## Project Structure
```
src/test
├── java
│   ├── pages     # Page objects (Login, Dashboard, PIM)
│   ├── steps     # Step definitions and Hooks (setup, screenshot on failure, teardown)
│   ├── runners   # TestRunner and FailedTestRunner
│   └── utils     # Driver, ConfigurationReader, BrowserUtils
└── resources
    ├── features  # Gherkin feature files
    └── configuration.properties
```

## Prerequisites
- JDK 21
- Apache Maven 3.9+
- A browser supported below (Chrome by default)
- Docker (optional, for containerized runs)

Recommended IntelliJ IDEA plugins: **Cucumber for Java** and **Gherkin** (both from JetBrains).

## Configuration
`configuration.properties`:

| Key | Description |
|---|---|
| `browser` | Default browser |
| `url` | Application login URL |
| `username` / `password` | Credentials used by the tests |

The browser can be overridden from the command line with `-Dbrowser=<value>`.  
Supported values: `chrome`, `chrome-headless`, `firefox`, `firefox-headless`, `edge` (Windows only), `ie` (Windows only), `safari` (macOS only), `remote_chrome` / `remote_firefox` (Selenium at `http://localhost:4444`, override with `-Dselenium.url=...` or `SELENIUM_URL`).

## Running Tests
Run the tests selected by `TestRunner` (currently tag `@pim`):
```
mvn clean test
```
Choose browser:
```
mvn clean test -Dbrowser=chrome-headless
```
Choose tags (overrides the tag filter in `TestRunner`):
```
mvn clean test -Dcucumber.filter.tags="@login"
```
Tests can also be run from the IDE by running `TestRunner` or an individual feature file.

### Re-running Failed Tests
`TestRunner` writes failed scenarios to `target/rerun.txt`. `FailedTestRunner` reads that file, and both runners are executed during `mvn test`, so failed scenarios are re-run automatically. It can also be run on its own from the IDE. Its report is written to `target/failed-html-report/`.

## Reports
Generate the Cucumber HTML report with:
```
mvn verify
```
(or run `verify` from the Maven lifecycle panel in the IDE.)

| Report | Location |
|---|---|
| Default Cucumber HTML report | `target/default-html-reports.html` |
| Cucumber JSON | `target/json-reports/cucumber.json` |
| Cucumber HTML plugin report | `target/cucumber-html-reports/` (open any `.html` file) |
| Failed-run report | `target/failed-html-report/` |

Screenshots of failed scenarios are attached to the report.

## Docker
Tests run in a Maven container (`Dockerfile`) against a `selenium/standalone-chrome` or `standalone-firefox` container. `docker-entrypoint.sh` waits for Selenium (`SELENIUM_URL`), then runs `mvn verify -Dbrowser=remote_$BROWSER`. Extra arguments are passed to Maven. The report is written to `target/cucumber-html-reports/`.

```
docker compose up --build --abort-on-container-exit tests
BROWSER=firefox docker compose up --build --abort-on-container-exit tests
docker compose down -v
```
- `BROWSER` is `chrome` (default) or `firefox`. The Selenium image tag defaults to `4.55.0-20261212` and can be overridden with `SELENIUM_TAG`.
- Watch the browser at http://localhost:7900 (noVNC).
- `selenium/standalone-chrome` is amd64 only. On Apple Silicon use `firefox`, or run Selenium as `selenium/standalone-chromium` and point `SELENIUM_URL` to it.
- Without compose: `docker run -d -p 4444:4444 --shm-size=2g selenium/standalone-chrome:4.55.0-20261212`, then run the tests locally with `-Dbrowser=remote_chrome`.
- Names: compose project `orangehrm-selenium-java-bdd` (folder name), so containers are `orangehrm-selenium-java-bdd-selenium-1` and `...-tests-1`, and the test image is `orangehrm-selenium-java-bdd-tests`.

## CI/CD (Jenkins)
The `Jenkinsfile` builds the Docker image, starts the Selenium standalone container (`chrome` / `firefox`), runs the tests (failed scenarios are rerun by `FailedTestRunner` inside the same Maven run), and publishes the **Cucumber HTML Report** (HTML Publisher) plus archived artifacts. Failed scenarios mark the build UNSTABLE.

Local Jenkins (fully preconfigured with Jenkins Configuration as Code in `jenkins/jenkins.yaml`; its `Dockerfile` and `plugins.txt` live in `jenkins/` too):
```
cp jenkins/.env.example jenkins/.env   # then edit the values
docker compose -f jenkins/docker-compose-jenkins.yml --env-file jenkins/.env up -d --build
```
Open http://localhost:8080 (login from `JENKINS_ADMIN_USER` / `JENKINS_ADMIN_PASSWORD` in `jenkins/.env`). The `orangehrm-login` credential (from `OHRM_USER` / `OHRM_PASS`) and the `orangehrm-bdd` pipeline job are created automatically. The job reads the committed code of this project, mounted at `/repo`, so commit before building. The first build only registers the parameters, so use *Build with Parameters* from the second run on.

Credentials are passed as environment variables (`OHRM_USER`, `OHRM_PASS`, optionally `OHRM_URL`), which take precedence over `configuration.properties`.

Docker names:
- Jenkins: image `orangehrm-jenkins` (built from `jenkins/Dockerfile`, based on `jenkins/jenkins:lts-jdk21`), compose project `orangehrm-jenkins`, container `orangehrm-jenkins-jenkins-1`, volume `orangehrm-jenkins_jenkins_home`.
- Per build `N` (set in the `Jenkinsfile`, removed after the build): project `ohrm-N` (container `ohrm-N-selenium-1`, network `ohrm-N_default`), test container `ohrm-tests-N`, test image `orangehrm-bdd:N`.

## License

This project is licensed under the [MIT License](LICENSE).
