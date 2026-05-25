package juaracoding.panji;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

public class LoginTest {

    private WebDriver driver;

    @BeforeMethod
    public void setUp() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        Map<String, Object> prefs = new HashMap<>();

        prefs.put("credentials_enable_service", false);
        prefs.put("profile.password_manager_enabled", false);

        // Disable password leak detection
        prefs.put("profile.password_manager_leak_detection", false);

        options.setExperimentalOption("prefs", prefs);
        driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        driver.manage().window().maximize();
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    private void login(String username, String password) {
        driver.get("https://www.saucedemo.com");

        WebElement usernameField = driver.findElement(By.id("user-name"));
        WebElement passwordField = driver.findElement(By.id("password"));
        WebElement loginButton = driver.findElement(By.id("login-button"));

        usernameField.clear();
        usernameField.sendKeys(username);
        passwordField.clear();
        passwordField.sendKeys(password);
        loginButton.click();
    }

    @Test(priority = 1)
    public void testLoginValid() {
        // TC-LGN-001: Login menggunakan username valid standard_user dan password valid
        login("standard_user", "secret_sauce");

        String currentUrl = driver.getCurrentUrl();
        Assert.assertTrue(currentUrl.contains("inventory.html"),
                "Should navigate to inventory page on successful login");
    }

    @Test(priority = 2)
    public void testLoginLockedOutUser() {
        // TC-LGN-002: Login menggunakan username locked_out_user
        login("locked_out_user", "secret_sauce");

        WebElement errorMsg = driver.findElement(By.cssSelector("[data-test='error']"));
        String errorText = errorMsg.getText();
        Assert.assertTrue(errorText.contains("Sorry, this user has been locked out"),
                "Error message should mention locked out user");
    }

    @Test(priority = 3)
    public void testLoginEmptyUsername() {
        // TC-LGN-003: Login dengan username kosong
        login("", "secret_sauce");

        WebElement errorMsg = driver.findElement(By.cssSelector("[data-test='error']"));
        String errorText = errorMsg.getText();
        Assert.assertTrue(errorText.contains("Username is required"), "Error message should say Username is required");
    }

    @Test(priority = 4)
    public void testLoginEmptyPassword() {
        // TC-LGN-004: Login dengan password kosong
        login("standard_user", "");

        WebElement errorMsg = driver.findElement(By.cssSelector("[data-test='error']"));
        String errorText = errorMsg.getText();
        Assert.assertTrue(errorText.contains("Password is required"), "Error message should say Password is required");
    }

    @Test(priority = 5)
    public void testLoginEmptyUsernameAndPassword() {
        // TC-LGN-005: Login dengan username dan password kosong
        login("", "");

        WebElement errorMsg = driver.findElement(By.cssSelector("[data-test='error']"));
        String errorText = errorMsg.getText();
        Assert.assertTrue(errorText.contains("Username is required"), "Error message should say Username is required");
    }

    @Test(priority = 6)
    public void testLoginInvalidUsername() {
        // TC-LGN-006: Login dengan username tidak terdaftar
        login("invalid_user", "secret_sauce");

        WebElement errorMsg = driver.findElement(By.cssSelector("[data-test='error']"));
        String errorText = errorMsg.getText();
        Assert.assertTrue(errorText.contains("Username and password do not match any user in this service"),
                "Error message should indicate credentials do not match");
    }

    @Test(priority = 7)
    public void testLoginWrongPassword() {
        // TC-LGN-007: Login dengan password salah
        login("standard_user", "wrong_password");

        WebElement errorMsg = driver.findElement(By.cssSelector("[data-test='error']"));
        String errorText = errorMsg.getText();
        Assert.assertTrue(errorText.contains("Username and password do not match any user in this service"),
                "Error message should indicate credentials do not match");
    }
}
