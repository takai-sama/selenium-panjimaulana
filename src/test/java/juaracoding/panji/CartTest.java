package juaracoding.panji;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CartTest {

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

    private void loginAndGoToInventory() {
        driver.get("https://www.saucedemo.com");
        driver.findElement(By.id("user-name")).sendKeys("standard_user");
        driver.findElement(By.id("password")).sendKeys("secret_sauce");
        driver.findElement(By.id("login-button")).click();

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        wait.until(ExpectedConditions.urlContains("inventory.html"));
    }

    private void clickElement(WebElement element) {
        try {
            element.click();
        } catch (Exception e) {
            org.openqa.selenium.JavascriptExecutor js = (org.openqa.selenium.JavascriptExecutor) driver;
            js.executeScript("arguments[0].click();", element);
        }
    }

    private void addAnyProductToCart(String expectedBadgeCount) {
        WebElement button = driver.findElement(By.cssSelector("button[id^='add-to-cart']"));
        clickElement(button);

        // Wait for the badge to show the expected count
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        wait.until(ExpectedConditions.textToBe(By.className("shopping_cart_badge"), expectedBadgeCount));
    }

    private void removeAnyProductFromCart() {
        WebElement button = driver.findElement(By.cssSelector("button[id^='remove-']"));
        clickElement(button);
    }

    private boolean isBadgePresent() {
        List<WebElement> badges = driver.findElements(By.className("shopping_cart_badge"));
        return !badges.isEmpty();
    }

    private String getBadgeText() {
        if (isBadgePresent()) {
            return driver.findElement(By.className("shopping_cart_badge")).getText();
        }
        return "";
    }

    @Test(priority = 1)
    public void testAddToCartFromInventory() {
        // TC-CART-001: Menambahkan produk ke keranjang dari halaman inventory
        loginAndGoToInventory();

        addAnyProductToCart("1");

        Assert.assertEquals(getBadgeText(), "1", "Badge should display 1 item");
        WebElement removeButton = driver.findElement(By.cssSelector("button[id^='remove-']"));
        Assert.assertEquals(removeButton.getText(), "Remove", "Button text should change to Remove");
    }

    @Test(priority = 2)
    public void testAddMultipleToCart() {
        // TC-CART-002: Menambahkan lebih dari satu produk ke keranjang
        loginAndGoToInventory();

        addAnyProductToCart("1");
        addAnyProductToCart("2");

        Assert.assertEquals(getBadgeText(), "2", "Badge should display 2 items");
    }

    @Test(priority = 3)
    public void testVerifyRemoveButtonTransition() {
        // TC-CART-003: Verifikasi perubahan tombol menjadi “Remove” setelah produk
        // ditambahkan ke cart
        loginAndGoToInventory();

        addAnyProductToCart("1");
        WebElement button = driver.findElement(By.cssSelector("button[id^='remove-']"));

        Assert.assertEquals(button.getText(), "Remove", "Button should be 'Remove' after clicking 'Add to Cart'");
    }

    @Test(priority = 4)
    public void testVerifyProductAppearsInCartPage() {
        // TC-CART-004: Verifikasi produk tampil pada halaman cart setelah ditambahkan
        loginAndGoToInventory();

        // Get the name of the first product
        String expectedProductName = driver.findElements(By.className("inventory_item_name")).get(0).getText();

        // Click Add to Cart
        addAnyProductToCart("1");

        // Go to Cart Page
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        WebElement cartLink = wait.until(ExpectedConditions.elementToBeClickable(By.className("shopping_cart_link")));
        clickElement(cartLink);

        wait.until(ExpectedConditions.urlContains("cart.html"));

        // Verify product is in cart
        String actualProductName = driver.findElement(By.className("inventory_item_name")).getText();
        Assert.assertEquals(actualProductName, expectedProductName, "Product name in cart should match product added");
    }

    @Test(priority = 5)
    public void testVerifyCartItemCountMatchesSelected() {
        // TC-CART-005: Verifikasi jumlah item pada cart sesuai produk yang dipilih
        loginAndGoToInventory();

        addAnyProductToCart("1");
        addAnyProductToCart("2");
        addAnyProductToCart("3");

        Assert.assertEquals(getBadgeText(), "3", "Badge count should be 3");
    }

    @Test(priority = 6)
    public void testRemoveProductFromCartUsingRemoveButton() {
        // TC-CART-006: Menghapus produk dari cart menggunakan tombol “Remove”
        loginAndGoToInventory();

        // Add to cart
        addAnyProductToCart("1");
        Assert.assertEquals(getBadgeText(), "1");

        // Remove it using the Remove button
        removeAnyProductFromCart();

        // Wait for badge to disappear
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.className("shopping_cart_badge")));

        Assert.assertFalse(isBadgePresent(), "Badge should not be present after removing the product");
    }

    @Test(priority = 7)
    public void testVerifyBadgeDisappearsWhenAllRemoved() {
        // TC-CART-007: Verifikasi badge cart hilang setelah semua produk dihapus
        loginAndGoToInventory();

        // Add 1 product
        addAnyProductToCart("1");
        Assert.assertTrue(isBadgePresent());

        // Remove the product
        removeAnyProductFromCart();

        // Wait for badge to disappear
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.className("shopping_cart_badge")));

        Assert.assertFalse(isBadgePresent(), "Badge should not be visible when no items are in the cart");
    }

    @Test(priority = 8)
    public void testVerifySameProductCannotBeAddedTwice() {
        // TC-CART-008: Verifikasi produk yang sama tidak dapat ditambahkan dua kali
        loginAndGoToInventory();

        addAnyProductToCart("1");

        // If a product is added, its button ID changes to remove-, and there is no
        // add-to-cart button for it.
        // We verify that the first item has a remove button.
        WebElement removeButton = driver.findElement(By.cssSelector("button[id^='remove-']"));
        Assert.assertEquals(removeButton.getText(), "Remove", "Button changed to 'Remove', preventing duplicate add");
    }

    @Test(priority = 9)
    public void testVerifyCartStoresItemsAfterRefresh() {
        // TC-CART-009: Verifikasi cart tetap menyimpan produk setelah halaman
        // di-refresh
        loginAndGoToInventory();

        addAnyProductToCart("1");
        Assert.assertEquals(getBadgeText(), "1");

        // Refresh page
        driver.navigate().refresh();

        // Wait for badge to be present and display "1"
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        wait.until(ExpectedConditions.textToBe(By.className("shopping_cart_badge"), "1"));

        // Verify badge remains
        Assert.assertEquals(getBadgeText(), "1", "Badge should still be 1 after refresh");
    }

    @Test(priority = 10)
    public void testVerifyUnloggedUserCannotAccessCart() {
        // TC-CART-010: Verifikasi user tanpa login tidak dapat mengakses cart
        // Navigate directly to cart page without log in
        driver.get("https://www.saucedemo.com/cart.html");

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        wait.until(ExpectedConditions.or(
                ExpectedConditions.urlToBe("https://www.saucedemo.com/"),
                ExpectedConditions.urlToBe("https://www.saucedemo.com/index.html")));

        List<WebElement> userFields = driver.findElements(By.id("user-name"));
        Assert.assertFalse(userFields.isEmpty(), "Login fields should be visible to authenticate user");
    }
}
