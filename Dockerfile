FROM maven:3.9.9-eclipse-temurin-21

WORKDIR /home/selenium-cucumber-bootcamp

# Pre-fetch dependencies so they are cached in this layer
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

COPY src ./src

# Runs the tests (no "clean": target/ may be a bind mount) and generates the Cucumber HTML report in target/cucumber-html-reports
ENTRYPOINT ["mvn", "-B", "verify"]

# No browser in the image (Google Chrome has no arm64 build): tests drive a Selenium Grid
ENV GRID_URL=http://host.docker.internal:4444
CMD ["-Dbrowser=remote_chrome"]
