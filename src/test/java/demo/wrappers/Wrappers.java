package demo.wrappers;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.openqa.selenium.By;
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
        List<WebElement> ratingElements = driver.findElements(By.xpath("//div[@class='_3LWZlK']"));
        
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
        driver.findElement(By.xpath("//div[@class ='_6i1qKy' and text()='10% or more']")).click();

        // Wait for product container to be visible
        wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//*[@id=\"container\"]/div/div[3]/div/div[2]/div[2]/div/div/div")));
        
        // Get all product containers
        List<WebElement> productContainers = driver.findElements(By.xpath("//a[@class = 'CGtC98']"));
        List<Map<String, String>> productsInfo = new ArrayList<>();

        for (WebElement container : productContainers) {
            try {
                // Get discount text
                WebElement discountElement = container.findElement(By.xpath("//div[@class = 'UkUFwK']"));
                String discountText = discountElement.getText().replaceAll("[^0-9]", ""); // Extract numbers only
                
                if (!discountText.isEmpty()) {
                    int discount = Integer.parseInt(discountText);
                    
                    // Check if discount is greater than minimum required
                    if (discount > minDiscountPercent) {
                        // Get product title
                        WebElement titleElement = container.findElement(By.xpath("//div[@class ='KzDlHZ']"));
                        String title = titleElement.getText();
                        
                        Map<String, String> productInfo = new HashMap<>();
                        productInfo.put("title", title);
                        productInfo.put("discount", discount + "%");
                        productsInfo.add(productInfo);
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
        // Try common text patterns used on Flipkart filters
        String[] patterns = new String[] {
            "//div[contains(text('' , '" + minStars + "★ & above'))]",
            "//div[contains(text(),'" + minStars + "★') ]"
        };

        for (String xpath : patterns) {
            try {
                WebElement el = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(xpath)));
                if (el != null && el.isDisplayed()) {
                    el.click();
                    // wait for results to refresh
                    try { Thread.sleep(1500); } catch (InterruptedException ie) { }
                    return;
                }
            } catch (Exception e) {
                // ignore and try next pattern
            }
        }
    }

    /**
     * Returns top N products (title, image url, reviews) filtered by a minimum star rating,
     * ordered by number of reviews (descending).
     * @param minStars minimum star rating (e.g. 4 means 4★ & above)
     * @param topN number of top products to return
     */
    public List<Map<String, String>> getTopProductsByReviewCount(int minStars, int topN) {
        // wait for results area
        try {
            wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("div._1YokD2._3Mn1Gg")));
        } catch (Exception e) {
            // ignore and proceed to collect whatever is present
        }

        List<WebElement> productContainers = driver.findElements(By.cssSelector("div._1AtVbE.col-12-12"));
        List<Map<String, String>> products = new ArrayList<>();

        for (WebElement container : productContainers) {
            try {
                // rating element inside product card
                List<WebElement> ratingEls = container.findElements(By.cssSelector(".\\u003c!-- rating --\\u003e div._3LWZlK, div._3LWZlK"));
                double rating = -1;
                if (!ratingEls.isEmpty()) {
                    try {
                        rating = Double.parseDouble(ratingEls.get(0).getText());
                    } catch (Exception e) {
                        rating = -1;
                    }
                } else {
                    // alternative selector
                    List<WebElement> altRating = container.findElements(By.xpath(".//div[contains(@class,'_3LWZlK')]") );
                    if (!altRating.isEmpty()) {
                        try { rating = Double.parseDouble(altRating.get(0).getText()); } catch (Exception e) { rating = -1; }
                    }
                }

                if (rating < minStars) continue;

                // title (grid or list)
                String title = "";
                List<WebElement> titleEls = container.findElements(By.cssSelector("div._4rR01T"));
                if (!titleEls.isEmpty()) title = titleEls.get(0).getText();
                else {
                    List<WebElement> altTitle = container.findElements(By.cssSelector("a.s1Q9rs"));
                    if (!altTitle.isEmpty()) title = altTitle.get(0).getText();
                }
                if (title == null || title.isEmpty()) continue;

                // image
                String imageUrl = "";
                List<WebElement> imgs = container.findElements(By.tagName("img"));
                if (!imgs.isEmpty()) {
                    imageUrl = imgs.get(0).getAttribute("src");
                    if (imageUrl == null || imageUrl.isEmpty()) imageUrl = imgs.get(0).getAttribute("data-src");
                }

                // reviews count extraction
                String reviewsDigits = "0";
                List<WebElement> reviewEls = container.findElements(By.cssSelector("span._2_R_DZ"));
                if (!reviewEls.isEmpty()) {
                    String txt = reviewEls.get(0).getText(); // e.g. "12,345 Ratings & 1,234 Reviews"
                    if (txt.contains("Reviews")) {
                        int idx = txt.indexOf("Reviews");
                        String before = txt.substring(0, idx);
                        if (before.contains("&")) {
                            String afterAmp = before.substring(before.lastIndexOf("&") + 1);
                            reviewsDigits = afterAmp.replaceAll("[^0-9]", "");
                        } else {
                            reviewsDigits = txt.replaceAll("[^0-9]", "");
                        }
                    } else {
                        reviewsDigits = txt.replaceAll("[^0-9]", "");
                    }
                } else {
                    // fallback selectors
                    List<WebElement> alt = container.findElements(By.cssSelector("span._13vcmD"));
                    if (!alt.isEmpty()) reviewsDigits = alt.get(0).getText().replaceAll("[^0-9]", "");
                }

                int reviews = 0;
                try { reviews = Integer.parseInt(reviewsDigits.replaceAll(",", "")); } catch (Exception e) { reviews = 0; }

                Map<String, String> product = new HashMap<>();
                product.put("title", title);
                product.put("image", imageUrl == null ? "" : imageUrl);
                product.put("reviews", String.valueOf(reviews));
                products.add(product);
            } catch (Exception e) {
                // ignore malformed cards
                continue;
            }
        }

        // sort by reviews desc
        Collections.sort(products, (a, b) -> Integer.parseInt(b.get("reviews")) - Integer.parseInt(a.get("reviews")));

        if (products.size() > topN) return products.subList(0, topN);
        return products;
    }
}
