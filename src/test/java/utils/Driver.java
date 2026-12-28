package utils;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.ie.InternetExplorerDriver;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.safari.SafariDriver;

import java.net.MalformedURLException;
import java.net.URL;

public class Driver {

    private Driver() {
    }

    // one WebDriver per thread
    private static final ThreadLocal<WebDriver> driverPool = new ThreadLocal<>();

    public static WebDriver get() {
        if (driverPool.get() == null) {
            // -Dbrowser from terminal wins over the properties file
            String browser = System.getProperty("browser", ConfigurationReader.get("browser"));
            driverPool.set(createDriver(browser));
        }
        return driverPool.get();
    }

    private static WebDriver createDriver(String browser) {
        switch (browser) {
            case "chrome":
                return new ChromeDriver();
            case "chrome-headless":
                return new ChromeDriver(new ChromeOptions().addArguments("--headless=new", "--no-sandbox", "--disable-dev-shm-usage", "--window-size=1920,1080"));
            case "firefox":
                return new FirefoxDriver();
            case "firefox-headless":
                return new FirefoxDriver(new FirefoxOptions().addArguments("--headless"));
            case "ie":
                requireOs("windows", "Internet Explorer");
                return new InternetExplorerDriver();
            case "edge":
                requireOs("windows", "Edge");
                return new EdgeDriver();
            case "safari":
                requireOs("mac", "Safari");
                return new SafariDriver();
            case "remote_chrome":
            case "remote_firefox":
                return createRemoteDriver(browser);
            default:
                throw new WebDriverException("Unsupported browser: " + browser);
        }
    }

    private static void requireOs(String os, String browserName) {
        if (!System.getProperty("os.name").toLowerCase().contains(os))
            throw new WebDriverException("Your OS doesn't support " + browserName);
    }

    private static WebDriver createRemoteDriver(String browser) {
        String seleniumUrl = System.getProperty("selenium.url") != null ? System.getProperty("selenium.url")
                : System.getenv("SELENIUM_URL") != null ? System.getenv("SELENIUM_URL") : "http://localhost:4444";
        try {
            if (browser.equals("remote_firefox")) {
                FirefoxOptions options = new FirefoxOptions();
                options.addArguments("--width=1920", "--height=1080");
                options.setCapability("se:name", "OrangeHRM BDD");
                return new RemoteWebDriver(new URL(seleniumUrl), options);
            }
            ChromeOptions options = new ChromeOptions();
            options.addArguments("--no-sandbox", "--disable-dev-shm-usage", "--window-size=1920,1080");
            options.setCapability("se:name", "OrangeHRM BDD");
            return new RemoteWebDriver(new URL(seleniumUrl), options);
        } catch (MalformedURLException e) {
            throw new WebDriverException("Invalid Selenium URL: " + seleniumUrl, e);
        }
    }

    public static void closeDriver() {
        if (driverPool.get() != null) {
            driverPool.get().quit();
            driverPool.remove();
        }
    }
}
