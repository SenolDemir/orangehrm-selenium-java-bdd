package pages;

import utils.Driver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class PIMPage extends DashboardPage {


    public PIMPage() {
        PageFactory.initElements(Driver.get(), this);
    }

    @FindBy(xpath = "//button[@class='oxd-button oxd-button--medium oxd-button--secondary']/i")
    public WebElement addEmployeeBtn;

    @FindBy(xpath = "//input[@name='firstName']")
    public WebElement firstNameInput;

    @FindBy(xpath = "//input[@name='middleName']")
    public WebElement middleNameInput;

    @FindBy(xpath = "//input[@name='lastName']")
    public WebElement lastNameInput;

    @FindBy(xpath = "//button[@type='submit' and normalize-space()='Save']")
    public WebElement submitBtn;

    public static final String EMPLOYEE_ID_XPATH =
            "//label[text()='Employee Id']/ancestor::div[contains(@class,'oxd-input-group')]//input";

    @FindBy(css = ".oxd-table-filter-header-options .--toggle button")
    public WebElement filterToggleBtn;

    @FindBy(xpath = EMPLOYEE_ID_XPATH)
    public WebElement employeeIdInput;

    @FindBy(xpath = "//button[@type='submit' and normalize-space()='Search']")
    public WebElement searchBtn;

    public void searchById(String id) {
        employeeIdInput.sendKeys(id);
        searchBtn.click();
    }

    public By resultRow(String id) {
        return By.xpath("//div[contains(@class,'oxd-table-card')][.//div[text()='" + id + "']]");
    }

    public void submit() {
//        new WebDriverWait(Driver.get(), Duration.ofSeconds(10))
//                .until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".oxd-form-loader")));
        submitBtn.click();
    }

}
