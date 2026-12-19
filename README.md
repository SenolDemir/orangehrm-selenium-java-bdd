# Orange HRM Web App Test Automation Project

![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-C71A36?logo=apachemaven&logoColor=white)
![Selenium](https://img.shields.io/badge/Selenium-4.55.0-43B02A?logo=selenium&logoColor=white)
![Cucumber](https://img.shields.io/badge/Cucumber-8.1.0-23D96C?logo=cucumber&logoColor=white)
![JUnit](https://img.shields.io/badge/JUnit-4.13.2-25A162?logo=junit5&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-2496ED?logo=docker&logoColor=white)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)


- Build Tool: Maven
- Test Framework: Cucumber BDD (with JUnit Assertions)
- Framework design is based on Page Object Model and Singleton Pattern

## System Requirements
Java 8+ JDK  
Apache Maven (to be able to run tests by command line)  
Docker (in case of Dockerization of test project)

## Recommended Plugin for IDE (for IntelliJ IDEA)
1 - Cucumber for Java from JetBrains  
2 - Gherkin from JetBrains

## Environment
https://opensource-demo.orangehrmlive.com/web/index.php/auth/login

## Running Test


### Failed Test Runner
Within Maven Life Cycle failed tests will be re-run.  
Als this file can be used to re-run failed tests.


## Report Generation
To generate "HTML Maven Cucumber Report":
- open Maven right side panel
- double Click Project's Lifecycle
- click "verify"
- or in the root folder of project give the command `mvn verify`

### Report Locations
**Default Cucumber HTLM Reports**  
target -> default-html-reports

**Cucumber HTML Plugin Reports**  
target -> cucumber-html-reports > open any html file



## Dockerization


The driver should be RemoteWebDriver  
and url should be http://localhost:4444

Create DockerFile of project in root folder   
Create Docker Image of project within root folder by following command:
```
docker build -t {nameofimage} .
```

Run the container for selenium/standalone-chrome-debug:latest in same directory
```
docker run -d -p 4444:4444 -p 7900:7900 --shm-size="2g" selenium/standalone-chrome-debug:latest
```
Run the container of docker image of test project
```
docker run -d --network="host" {nameofimage} mvn -f /home/selenium-cucumber-bootcamp/pom.xml clean test -Dbrowser="chrome"
```

If you see the container Id on the console your test should be run.  
To see the details of testing:
```
docker logs {containerId}
```



## License

This project is licensed under the [MIT License](LICENSE).
