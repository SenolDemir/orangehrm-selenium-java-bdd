package com.orange.runners;


import io.cucumber.junit.*;
import org.junit.runner.RunWith;


@RunWith(Cucumber.class)
@CucumberOptions(
        plugin = {
                "pretty",
                "html:target/default-html-reports.html",
                "json:target/json-reports/cucumber.json",
                "rerun:target/rerun.txt"
        },
        features = "src/test/resources/features",
        glue = "com/orange/stepdefs",
        dryRun = false,
        tags = "@pim"

)

public class TestRunner {
}
