FROM maven:3.9.9-eclipse-temurin-21

WORKDIR /app

# Pre-fetch dependencies so they are cached in this layer
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

# configuration.properties lives in src/test/resources
COPY src ./src

COPY docker-entrypoint.sh /usr/local/bin/
RUN sed -i 's/\r$//' /usr/local/bin/docker-entrypoint.sh \
    && chmod +x /usr/local/bin/docker-entrypoint.sh

# No browser in the image: tests drive a selenium/standalone-* container (SELENIUM_URL)
ENTRYPOINT ["docker-entrypoint.sh"]
