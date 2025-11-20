package TMDBjavaclass;

import io.restassured.RestAssured;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import static io.restassured.RestAssured.*;

import io.restassured.response.Response;
import io.restassured.path.json.JsonPath;

import java.time.Duration;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;


import static org.hamcrest.Matchers.*;


import org.testng.Assert;


public class TMDBtestinghelper {

    private static final Logger logger = LoggerFactory.getLogger(TMDBtestinghelper.class);

    // ============================================================
    // UNIVERSAL EXPLICIT WAIT METHOD (15 seconds default)
    // ============================================================

    public static WebElement waitForElement(WebDriver driver, By locator) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        wait.until(ExpectedConditions.presenceOfElementLocated(locator));
        wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        wait.until(ExpectedConditions.elementToBeClickable(locator));
        return driver.findElement(locator);
    }

    // ============================================================
    // SELECT MOVIE FILTERS
    // ============================================================

    public static void selectMovieFilters(WebDriver driver, String type, String genre,
            String startYear, String endYear, double rating,
            ExtentTest test) {

        try {
            test.info("Selecting movie filters");
            logger.info("Selecting movie filters");

            // ------- TYPE -------
            By typeInputLocator = By.cssSelector("input[id='react-select-2-input']");
            WebElement typeInput = waitForElement(driver, typeInputLocator);
            typeInput.sendKeys(type, Keys.ENTER);
            logStepWithScreenshot(driver, test, "Entered Type: " + type);

            // ------- GENRE -------
            By genreInputLocator = By.cssSelector("input[id='react-select-3-input']");
            WebElement genreInput = waitForElement(driver, genreInputLocator);
            genreInput.sendKeys(genre, Keys.ENTER);
            logStepWithScreenshot(driver, test, "Entered Genre: " + genre);

            // ------- START YEAR -------
            By startYearLocator = By.cssSelector("input[id='react-select-4-input']");
            WebElement startYearInput = waitForElement(driver, startYearLocator);
            startYearInput.sendKeys(startYear, Keys.ENTER);
            logStepWithScreenshot(driver, test, "Entered Start Year: " + startYear);

            // ------- END YEAR -------
            By endYearLocator = By.cssSelector("input[id='react-select-5-input']");
            WebElement endYearInput = waitForElement(driver, endYearLocator);
            endYearInput.sendKeys(endYear, Keys.ENTER);
            logStepWithScreenshot(driver, test, "Entered End Year: " + endYear);

            try {
                // 1️⃣ Calculate aria-posinset (1–5)
                int posinset = (int) Math.ceil(rating);

                // 2️⃣ Determine if half or full
                int halfOrFull = (rating % 1 == 0.5) ? 1 : 2;

                // Final XPath
                String xpath = "//div[@aria-posinset='" + posinset + "']/div[" + halfOrFull + "]";

                WebElement element = driver.findElement(By.xpath(xpath));

                // 3️⃣ Click using Actions (no offset)
                Actions actions = new Actions(driver);
                actions.moveToElement(element).click().perform();

                test.pass("Selected rating: " + rating,
                        MediaEntityBuilder.createScreenCaptureFromBase64String(getBase64Screenshot(driver)).build());

            } catch (Exception e) {
                test.fail("Rating selection failed: " + e.getMessage(),
                        MediaEntityBuilder.createScreenCaptureFromBase64String(getBase64Screenshot(driver)).build());
            }

        } catch (Exception e) {
            logger.error("Error selecting movie filters", e);
            test.fail("Failed to select filters: " + e.getMessage(),
                    MediaEntityBuilder.createScreenCaptureFromBase64String(getBase64Screenshot(driver)).build());
        }
    }

    // ============================================================
    // SEARCH MOVIE / TV SHOW
    // ============================================================

    public static void movieOrTvShowSearch(WebDriver driver, String movieOrShow, ExtentTest test) {
        try {
            logger.info("Searching for: {}", movieOrShow);
            test.info("Searching for: " + movieOrShow);

            By searchBox = By.xpath("//input[@name='search']");
            WebElement element = waitForElement(driver, searchBox);

            element.sendKeys(movieOrShow);
            element.sendKeys(Keys.ENTER);

            Thread.sleep(2000);

            By displayedText = By.xpath("//div[@class='grid grid-cols-3 gap-4']/div/p");
            WebElement element1 = waitForElement(driver, displayedText);

            String text = element1.getText();
            Assert.assertTrue(text.contains(movieOrShow),"Movie or show not displayed");

            logStepWithScreenshot(driver, test, "Searched for: " + movieOrShow);

        } catch (Exception e) {
            logger.error("Error during search", e);
            test.fail("Search failed: " + e.getMessage(),
                    MediaEntityBuilder.createScreenCaptureFromBase64String(getBase64Screenshot(driver)).build());
        }
    }

    // ============================================================
    // POPULAR MOVIE API CALL
    // ============================================================

    public static void moviePopularAPI(ExtentTest test) {
        try {
            RestAssured.baseURI = "https://api.themoviedb.org/3";
            RestAssured.useRelaxedHTTPSValidation();

            test.info("Calling Movie Popular API...");
            logger.info("Calling Movie Popular API...");

            Response response = given()
                    .queryParam("api_key", "add494e96808c55b3ee7f940c9d5e5b6")
                    .queryParam("page", "1")
                    .when()
                    .get("/movie/popular");

// Validate Status Code
            response.then().statusCode(200);

// Validate Response Time
            response.then().time(lessThan(3400L));

// Validate Response Fields
            response.then()
                    .body("results", notNullValue())
                    .body("results.size()", greaterThan(0))
                    .body("page", equalTo(1));

// Additional Assertions
            JsonPath json = response.jsonPath();
            List<String> titles = json.getList("results.title");

            Assert.assertTrue(titles.size() > 0, "No movies returned!");
            Assert.assertNotNull(titles.get(0), "Title should not be null");


            test.pass("API Status Code: " + response.getStatusCode());
            logger.info("Status Code: {}", response.getStatusCode());

            test.pass("Popular Titles: " + titles);
            logger.info("Popular Titles: {}", titles);

        } catch (Exception e) {
            logger.error("API Error", e);
            test.fail("API Error: " + e.getMessage());
        }
    }

    // ============================================================
    // BASE64 SCREENSHOT METHOD
    // ============================================================

    public static String getBase64Screenshot(WebDriver driver) {
        return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BASE64);
    }

    // ============================================================
    // LOG STEP + BASE64 SCREENSHOT
    // ============================================================

    public static void logStepWithScreenshot(WebDriver driver, ExtentTest test, String message) {
        test.pass(message,
                MediaEntityBuilder.createScreenCaptureFromBase64String(getBase64Screenshot(driver)).build());
    }

    public static void clickPagination(WebDriver driver, String option,ExtentTest test) throws InterruptedException {
        option = option.trim().toLowerCase();

        test.info("Pagination");
        logger.info("Clicking on desired page");

        Thread.sleep(2000);

        // All pagination <a> elements
        List<WebElement> pages = driver.findElements(By.xpath("//div[@id='react-paginate']/ul/li/a"));

        for (WebElement page : pages) {
            String text = page.getText().trim().toLowerCase();

            if (text.equals(option)) {
                page.click();
                return; // Stop after clicking
            }
        }

        throw new RuntimeException("Pagination option not found: " + option);
    }

}
