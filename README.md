# Orange HRM Web App Test Automation Project

![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-C71A36?logo=apachemaven&logoColor=white)
![Selenium](https://img.shields.io/badge/Selenium-4.55.0-43B02A?logo=selenium&logoColor=white)
![Cucumber](https://img.shields.io/badge/Cucumber-8.1.0-23D96C?logo=cucumber&logoColor=white)
![JUnit](https://img.shields.io/badge/JUnit-4.13.2-25A162?logo=junit5&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-2496ED?logo=docker&logoColor=white)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)


UI test automation for the [OrangeHRM demo app](https://opensource-demo.orangehrmlive.com/web/index.php/auth/login), written as Cucumber BDD scenarios on top of Selenium WebDriver.

## Tech Stack
- Java 21, Maven
- Selenium WebDriver, Cucumber (BDD), JUnit Platform Suite (runners) and JUnit assertions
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
`src/test/resources/configuration.properties`:

| Key | Description |
|---|---|
| `browser` | Default browser |
| `url` | Application login URL |
| `username` / `password` | Credentials used by the tests |

The browser can be overridden from the command line with `-Dbrowser=<value>`.  
Supported values: `chrome`, `chrome-headless`, `firefox`, `firefox-headless`, `edge` (Windows only), `ie` (Windows only), `safari` (macOS only), `remote_chrome` (Selenium at `http://localhost:4444`).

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
Tests run in a container against a Selenium standalone Chrome container, so the `remote_chrome` browser (`http://localhost:4444`) is required.

1. Build the test image from the project root:
```
docker build -t {nameofimage} .
```
2. Start Selenium Chrome:
```
docker run -d -p 4444:4444 -p 7900:7900 --shm-size="2g" selenium/standalone-chrome:latest
```
3. Run the tests in the test image:
```
docker run -d --network="host" {nameofimage} mvn -f /home/selenium-cucumber-bootcamp/pom.xml clean test -Dbrowser="remote_chrome"
```
4. Follow the output using the container id printed by the previous command:
```
docker logs -f {containerId}
```
The browser session can be watched at http://localhost:7900.



## License

This project is licensed under the [MIT License](LICENSE).
