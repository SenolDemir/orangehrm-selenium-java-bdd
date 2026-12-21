package pages;

import utils.BrowserUtils;
import utils.Driver;
import org.junit.Assert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class DashboardPage {


    public DashboardPage() {

        PageFactory.initElements(Driver.get(), this);
    }



    @FindBy(xpath = "//span[text()='PIM']")
    public WebElement pageButton;

    @FindBy(xpath = "//span[@class='oxd-topbar-header-breadcrumb']")
    public WebElement pageTitle;


    public void navigateToPage(String title) {

        BrowserUtils.verifyElementDisplayed(By.xpath("//span[text()='" + title + "']"));
        Driver.get().findElement(By.xpath("//span[text()='" + title + "']")).click();
        new WebDriverWait(Driver.get(), Duration.ofSeconds(10))
                .until(ExpectedConditions.textToBePresentInElement(pageTitle, title));
        Assert.assertTrue(pageTitle.getText().contains(title));
    }
}
