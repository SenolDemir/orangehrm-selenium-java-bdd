package steps;

import pages.LoginPage;
import utils.BrowserUtils;
import utils.ConfigurationReader;
import utils.Driver;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.junit.Assert;
import org.openqa.selenium.By;

public class LoginSteps {

    LoginPage loginPage = new LoginPage();


    @Given("navigate to login page")
    public void navigateToLoginPage() {

        String url = "https://opensource-demo.orangehrmlive.com/web/index.php/auth/login";
        Driver.get().get(ConfigurationReader.get("url"));
        Driver.get().manage().window().maximize();
        BrowserUtils.waitForPageToLoad(5);

        Assert.assertEquals(url, Driver.get().getCurrentUrl());


    }

    @When("the user enter valid {string} and {string}")
    public void theUserEnterValidAnd(String username, String password) {

        loginPage.login(ConfigurationReader.get("username"), ConfigurationReader.get("password"));

    }

    @Then("user should login to application")
    public void userShouldLoginToApplication() {

        BrowserUtils.waitForUrlContains("dashboard", 10);
        String url = "https://opensource-demo.orangehrmlive.com/web/index.php/dashboard/index";
        Assert.assertEquals(url, Driver.get().getCurrentUrl());
    }

    @When("the user submits the login form without credentials")
    public void theUserSubmitsTheLoginFormWithoutCredentials() {

        BrowserUtils.waitForClickablility(loginPage.submit, 10).click();
    }

    @Then("required messages should be displayed for username and password")
    public void requiredMessagesShouldBeDisplayed() {

        By error = By.cssSelector(".oxd-input-field-error-message");
        BrowserUtils.waitForVisibility(error, 10);
        java.util.List<String> messages = BrowserUtils.getElementsText(error);
        Assert.assertEquals(java.util.Arrays.asList("Required", "Required"), messages);
        Assert.assertTrue(Driver.get().getCurrentUrl().contains("auth/login"));
    }

    @When("the user logs out")
    public void theUserLogsOut() {

        loginPage.logout();
    }

    @Then("the user should be redirected to login page")
    public void theUserShouldBeRedirectedToLoginPage() {

        BrowserUtils.waitForUrlContains("auth/login", 10);
        BrowserUtils.waitForVisibility(loginPage.usernameInput, 10);
        Assert.assertTrue(Driver.get().getCurrentUrl().contains("auth/login"));
    }

    @When("the user enter invalid {string} and {string}")
    public void theUserEnterInvalidAnd(String username, String password) {

        loginPage.login(username, password);

    }

    @Then("the user should not login to app")
    public void theUserShouldNotLoginToApp() {

        String expectedMessage = BrowserUtils
                .waitForVisibility(By.xpath("//p[@class='oxd-text oxd-text--p oxd-alert-content-text']"), 10)
                .getText();
        Assert.assertEquals(expectedMessage, "Invalid credentials");

        String url = "https://opensource-demo.orangehrmlive.com/web/index.php/dashboard/index";
        Assert.assertNotEquals(url, Driver.get().getCurrentUrl());

    }
}
