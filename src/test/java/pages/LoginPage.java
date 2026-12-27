package pages;

import utils.BrowserUtils;
import utils.Driver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

public class LoginPage {


    public LoginPage() {

        PageFactory.initElements(Driver.get(), this);
    }

    @FindBy(name = "username")
    public WebElement usernameInput;

    @FindBy(name = "password")
    public WebElement passwordInput;

    @FindBy(xpath = "//button[@type='submit']")
    public WebElement submit;


    @FindBy(css = ".oxd-userdropdown-tab")
    public WebElement userDropdown;

    @FindBy(xpath = "//a[text()='Logout']")
    public WebElement logoutLink;

    public void logout() {
        BrowserUtils.waitForClickablility(userDropdown, 10).click();
        BrowserUtils.waitForClickablility(logoutLink, 10).click();
    }

    public void login(String username, String password)  {

        BrowserUtils.waitForVisibility(usernameInput, 10);
        usernameInput.sendKeys(username);
        passwordInput.sendKeys(password);
        submit.click();



    }
}
