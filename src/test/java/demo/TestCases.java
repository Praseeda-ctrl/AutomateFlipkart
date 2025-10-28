package demo;

import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;
import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Map;
import java.util.logging.Level;

// import io.github.bonigarcia.wdm.WebDriverManager;
import demo.wrappers.Wrappers;

public class TestCases {
    ChromeDriver driver;
    Wrappers wrappers;

    /*
     * TODO: Write your tests here with testng @Test annotation. 
     * Follow `testCase01` `testCase02`... format or what is provided in instructions
     */

     
    /*
     * Do not change the provided methods unless necessary, they will help in automation and assessment
     */
    @BeforeTest
    public void startBrowser()
    {
        System.setProperty("java.util.logging.config.file", "logging.properties");

        // NOT NEEDED FOR SELENIUM MANAGER
        // WebDriverManager.chromedriver().timeout(30).setup();

        ChromeOptions options = new ChromeOptions();
        LoggingPreferences logs = new LoggingPreferences();

        logs.enable(LogType.BROWSER, Level.ALL);
        logs.enable(LogType.DRIVER, Level.ALL);
        options.setCapability("goog:loggingPrefs", logs);
        options.addArguments("--remote-allow-origins=*");

        System.setProperty(ChromeDriverService.CHROME_DRIVER_LOG_PROPERTY, "build/chromedriver.log"); 

        driver = new ChromeDriver(options);

        driver.manage().window().maximize();
        wrappers = new Wrappers(driver);
    }

    @AfterTest
    public void endTest()
    {
        driver.close();
        driver.quit();

    }

    @Test
    public void testCase01() {
        // Navigate to Flipkart
        wrappers.navigateToUrl("https://www.flipkart.com");
        
        // Handle login popup if it appears
        wrappers.handleLoginPopup();

        // Search for Washing Machine
        wrappers.searchProduct("Washing Machine");

        // Sort by popularity
        wrappers.sortByPopularity();

        // Count items with rating <= 4 stars
        int count = wrappers.countProductsByMaxRating(4.0);
        
        System.out.println("Number of items with rating <= 4 stars: " + count);
    }
        
    @Test
    public void testCase02() {
        // Navigate to Flipkart
        wrappers.navigateToUrl("https://www.flipkart.com");
        
        // Handle login popup if it appears
        wrappers.handleLoginPopup();

        // Search for iPhone
        wrappers.searchProduct("iPhone");

        // Get products with more than 17% discount
        List<Map<String, String>> discountedProducts = wrappers.getProductsWithMinimumDiscount(17);
        
        // Print the results
        System.out.println("\nProducts with more than 17% discount:");
        System.out.println("=====================================");
        for (Map<String, String> product : discountedProducts) {
            System.out.println("Title: " + product.get("title"));
            System.out.println("Discount: " + product.get("discount"));
            System.out.println("-------------------------------------");
        }
        System.out.println("Total products found: " + discountedProducts.size());
    }

    @Test
    public void testCase03() {
        // Navigate to Flipkart
        wrappers.navigateToUrl("https://www.flipkart.com");
        
        // Handle login popup if it appears
        wrappers.handleLoginPopup();

        // Search for Coffee Mug
        wrappers.searchProduct("Coffee Mug");

        // Apply 4★ & above filter
        wrappers.applyRatingFilter(4);

        // Get top 5 products by review count
        List<Map<String, String>> topProducts = wrappers.getTopProductsByReviewCount(4, 5);
        
        // Print the results
        System.out.println("\nTop 5 Coffee Mugs with 4★ & above (sorted by review count):");
        System.out.println("=====================================================");
        for (Map<String, String> product : topProducts) {
            System.out.println("Title: " + product.get("title"));
            System.out.println("Image URL: " + product.get("image"));
            System.out.println("Reviews: " + product.get("reviews"));
            System.out.println("---------------------------------------------");
        }
    }
}