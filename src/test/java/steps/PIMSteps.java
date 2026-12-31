package steps;

import pages.LoginPage;
import pages.PIMPage;
import utils.BrowserUtils;
import utils.ConfigurationReader;
import utils.Driver;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import com.github.javafaker.Faker;
import org.junit.Assert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class PIMSteps {

        LoginPage loginPage = new LoginPage();
        PIMPage pimPage = new PIMPage();
        private String employeeId;

    @Given("User login to application with valid credentials")
    public void user_login_to_application_with_valid_credentials() {

        loginPage.login(ConfigurationReader.get("username"), ConfigurationReader.get("password"));
        BrowserUtils.waitForUrlContains("dashboard", 10);
        String expectedUrl = "https://opensource-demo.orangehrmlive.com/web/index.php/dashboard/index";
        Assert.assertEquals(expectedUrl, Driver.get().getCurrentUrl());


    }

    @Given("User open the {string} page")
    public void user_open_the_page(String page) {/**/

        System.out.println(page);
        pimPage.navigateToPage(page);

    }

    @Given("user click to add employee page")
    public void user_click_to_add_employee_page() {

        System.out.println("adding employee");
        pimPage.addEmployeeBtn.click();
        String expectedUrl = "https://opensource-demo.orangehrmlive.com/web/index.php/pim/addEmployee";
        Assert.assertEquals(expectedUrl, Driver.get().getCurrentUrl());

    }

    @When("User enter employee information")
    public void user_enter_employee_information() {

        Faker faker = new Faker();
        captureEmployeeId();
        pimPage.firstNameInput.sendKeys(faker.name().firstName());
        pimPage.middleNameInput.sendKeys(faker.name().firstName());
        pimPage.lastNameInput.sendKeys(faker.name().lastName());
        pimPage.submit();

    }

    @Then("new employee should be added to list")
    public void new_employee_should_be_added_to_list() {

        BrowserUtils.waitForUrlContains("pim/viewPersonalDetails/empNumber", 20);
        String expectedUrl = "https://opensource-demo.orangehrmlive.com/web/index.php/pim/viewPersonalDetails/empNumber";
        Assert.assertTrue(Driver.get().getCurrentUrl().contains(expectedUrl));
    }

    @When("User enter employee informations as {string}, {string}, {string}")
    public void userEnterEmployeeInformationsAs(String firstname, String middlename, String lastname) {

        pimPage.firstNameInput.sendKeys(firstname);
        pimPage.middleNameInput.sendKeys(middlename);
        pimPage.lastNameInput.sendKeys(lastname);
        pimPage.submit();
    }

    private void captureEmployeeId() {
        WebElement idInput = BrowserUtils.waitForVisibility(By.xpath(PIMPage.EMPLOYEE_ID_XPATH), 10);
        new WebDriverWait(Driver.get(), Duration.ofSeconds(10))
                .until(d -> !idInput.getAttribute("value").isEmpty());
        employeeId = idInput.getAttribute("value");
    }

    @When("User search the added employee by id")
    public void userSearchTheAddedEmployeeById() {

        pimPage.navigateToPage("PIM");
        BrowserUtils.waitForUrlContains("pim/viewEmployeeList", 10);

        // The search filter panel is expanded by default on the Employee List page.
        // Only toggle it open if the Employee Id field isn't already visible, otherwise
        // clicking the toggle would collapse an already-open panel and hide the field.
        By employeeIdLocator = By.xpath(PIMPage.EMPLOYEE_ID_XPATH);
        boolean employeeIdVisible = Driver.get().findElements(employeeIdLocator).stream()
                .anyMatch(WebElement::isDisplayed);
        if (!employeeIdVisible) {
            BrowserUtils.waitForClickablility(pimPage.filterToggleBtn, 10).click();
        }

        BrowserUtils.waitForVisibility(employeeIdLocator, 10);
        pimPage.searchById(employeeId);
    }

    @Then("the added employee should be listed in search results")
    public void theAddedEmployeeShouldBeListedInSearchResults() {

        Assert.assertNotNull(BrowserUtils.waitForVisibility(pimPage.resultRow(employeeId), 10));
    }

    @When("User delete the found employee")
    public void userDeleteTheFoundEmployee() {

        BrowserUtils.waitForClickablility(
                By.xpath("//div[contains(@class,'oxd-table-card')]//button[.//i[contains(@class,'bi-trash')]]"), 10).click();
        BrowserUtils.waitForClickablility(By.xpath("//button[normalize-space()='Yes, Delete']"), 10).click();
    }

    @Then("the added employee should no longer be found")
    public void theAddedEmployeeShouldNoLongerBeFound() {

        BrowserUtils.waitForVisibility(By.xpath("//span[text()='No Records Found']"), 10);
        Assert.assertTrue(Driver.get().findElements(pimPage.resultRow(employeeId)).isEmpty());
    }
}
