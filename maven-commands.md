



## run all tests in headless chrome
`mvn clean verify -Dbrowser=chrome-headless`

## run in Docker (needs Selenium Grid, see README)
`docker build -t orangehrm-bdd . && docker run --rm orangehrm-bdd`
