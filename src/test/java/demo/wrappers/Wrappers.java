package demo.wrappers;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;

public class Wrappers {
    private WebDriver driver;
    private WebDriverWait wait;
    
    public Wrappers(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    /**
     * Navigates to the specified URL
     * @param url The URL to navigate to
     */
    public void navigateToUrl(String url) {
        driver.get(url);
    }

    /**
     * Handles Flipkart login popup if it appears
     */
    public void handleLoginPopup() {
        try {
            WebElement closeButton = driver.findElement(By.xpath("//button[contains(text(),'✕')]"));
            if (closeButton.isDisplayed()) {
                closeButton.click();
            }
        } catch (Exception e) {
            // Login popup might not appear, continue with the test
        }
    }

    /**
     * Searches for a given term on Flipkart
     * @param searchTerm The term to search for
     */
    public void searchProduct(String searchTerm) {
        WebElement searchBox = driver.findElement(By.name("q"));
        searchBox.clear();
        searchBox.sendKeys(searchTerm);
        searchBox.sendKeys(Keys.ENTER);
    }

    /**
     * Sorts the search results by popularity
     */
    public void sortByPopularity() {
        wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//div[text()='Popularity']")));
        driver.findElement(By.xpath("//div[text()='Popularity']")).click();
        
        // Wait for sorting to complete
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    /**
     * Counts products with ratings less than or equal to the specified rating
     * @param maxRating The maximum rating threshold
     * @return Count of products with ratings less than or equal to maxRating
     */
    public int countProductsByMaxRating(double maxRating) {
        List<WebElement> ratingElements = driver.findElements(By.xpath("//div[contains(@class,'XQDdHH')]"));
        
        int count = 0;
        for (WebElement ratingElement : ratingElements) {
            try {
                double rating = Double.parseDouble(ratingElement.getText());
                if (rating <= maxRating) {
                    count++;
                }
            } catch (NumberFormatException e) {
                // Skip elements that don't contain valid ratings
            }
        }
        return count;
    }

    /**
     * Waits for an element to be visible
     * @param by The locator to find the element
     * @return The WebElement once it is visible
     */
    public WebElement waitForElementVisible(By by) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(by));
    }

    /**
     * Waits for an element to be clickable
     * @param by The locator to find the element
     * @return The WebElement once it is clickable
     */
    public WebElement waitForElementClickable(By by) {
        return wait.until(ExpectedConditions.elementToBeClickable(by));
    }

    /**
     * Gets product details for items with discount greater than specified percentage
     * @param minDiscountPercent Minimum discount percentage to filter
     * @return List of Maps containing product title and discount percentage
     */
    public List<Map<String, String>> getProductsWithMinimumDiscount(double minDiscountPercent) {
        // Click on filter for 10% or more discount
        driver.findElement(By.xpath("//div[contains(@class,'_6i1qKy') and text()='10% or more']")).click();

        // Wait for page to load
        try {
            Thread.sleep(10000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        // Wait for product containers to be visible
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//a[contains(@class,'CGtC98')]")));

        // Get all product containers
        List<WebElement> productContainers = driver.findElements(By.xpath("//a[contains(@class,'CGtC98')]"));
        List<Map<String, String>> productsInfo = new ArrayList<>();

        for (WebElement container : productContainers) {
            try {
                // Get discount elements relative to this container
                List<WebElement> discountElements = container.findElements(By.xpath(".//div[@class='UkUFwK']/span"));

                for (WebElement discountElement : discountElements) {
                    if (discountElement.isDisplayed()) {
                        String discountText = discountElement.getText().replaceAll("[^0-9]", ""); // Extract numbers only

                        if (!discountText.isEmpty()) {
                            int discount = Integer.parseInt(discountText);

                            // Check if discount is greater than minimum required
                            if (discount > minDiscountPercent) {
                                // Get title relative to container
                                WebElement titleElement = container.findElement(By.xpath(".//div[@class='KzDlHZ']"));
                                if (titleElement != null) {
                                    String title = titleElement.getText();
                                    System.out.println("Found title: " + title + " Discount: " + discount + "%");

                                    Map<String, String> productInfo = new HashMap<>();
                                    productInfo.put("title", title);
                                    productInfo.put("discount", discount + "%");
                                    productsInfo.add(productInfo);

                                    // Once we found a valid discount for this product, no need to check more spans
                                    break;
                                }
                            }
                        }
                    }
                }
            } catch (Exception e) {
                // Skip products that don't match our expected structure
                continue;
            }
        }

        return productsInfo;
    }

    /**
     * Applies a rating filter (e.g. 4★ & above) if present on the page
     * @param minStars minimum star rating to apply (4 means 4★ & above)
     */
    public void applyRatingFilter(int minStars) {
        String ratingXpathString = "//div[@class='_6i1qKy' and contains(text(),'" + minStars + "') and contains(text(),'above')]";
        System.out.println("Applying rating filter");
        driver.findElement(By.xpath(ratingXpathString)).click();
        try { Thread.sleep(5000); } catch (InterruptedException ie) { }
        }

    /**
     * Returns top N products (title, image url, reviews) filtered by a minimum star rating,
     * ordered by number of reviews (descending).
     * @param minStars minimum star rating (e.g. 4 means 4* & above)
     * @param topN number of top products to return
     */
    public List<Map<String, String>> getTopProductsByReviewCount(int minStars, int topN) {
        // Wait for product containers to appear
        try {
            wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//div[@class='slAVV4']")));
        } catch (Exception e) {
            // ignore if not present
        }

        List<WebElement> productContainers = driver.findElements(By.xpath("//div[@class='slAVV4']"));
        List<Map<String, String>> products = new ArrayList<>();

        for (WebElement container : productContainers) {
            try {
                // Get rating (relative XPath)
                WebElement ratingEl = container.findElement(By.xpath(".//div[@class='XQDdHH']"));
                String ratingText = ratingEl.getText().replaceAll("[^0-9.]", ""); // e.g. "4.5"
                double rating = ratingText.isEmpty() ? 0 : Double.parseDouble(ratingText);

                if (rating >= minStars) {
                    // Get number of reviews (RELATIVE XPath)
                    WebElement reviewsEl = container.findElement(By.xpath(".//span[@class='Wphh3N']"));
                    String reviewsText = reviewsEl.getText().replaceAll("[^0-9]", "");
                    int reviews = reviewsText.isEmpty() ? 0 : Integer.parseInt(reviewsText);

                    // Get title (RELATIVE XPath)
                    WebElement titleEl = container.findElement(By.xpath(".//a[@class='wjcEIp']"));
                    String title = titleEl.getText();

                    // Get image URL (RELATIVE XPath)
                    // Wait until the image element is present inside the container
                    WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
                    WebElement imgEl = wait.until(ExpectedConditions.presenceOfNestedElementLocatedBy(
                        container, By.xpath(".//img[contains(@class,'DByuf4')]")
                    ));

                    // Scroll into view to trigger lazy-loading
                    ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", imgEl);
                    Thread.sleep(300); // short pause for JS to update the src

                    // Try to get the image URL
                    String imgUrl = imgEl.getAttribute("src");
                    if (imgUrl == null || imgUrl.isEmpty() || imgUrl.startsWith("data:")) {
                        imgUrl = imgEl.getAttribute("data-src"); // fallback for lazy-loaded images
                    }

                    Map<String, String> productInfo = new HashMap<>();
                    productInfo.put("title", title);
                    productInfo.put("imageUrl", imgUrl);
                    productInfo.put("reviews", String.valueOf(reviews));

                    products.add(productInfo);
                }
            } catch (Exception e) {
                // Skip any product that doesn't match expected structure
                continue;
            }
        }

        // Sort by number of reviews descending
        products.sort((a, b) -> Integer.parseInt(b.get("reviews")) - Integer.parseInt(a.get("reviews")));

        // Return top N products
        return products.subList(0, Math.min(topN, products.size()));
    }


}
