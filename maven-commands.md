



## run all tests in headless chrome
`mvn clean verify -Dbrowser=chrome-headless`

## run in Docker (Selenium standalone container + tests, see README)
`docker compose up --build --abort-on-container-exit tests`
