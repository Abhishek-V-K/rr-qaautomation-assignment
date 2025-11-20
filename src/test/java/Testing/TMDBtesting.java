package Testing;

import org.testng.annotations.*;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import com.aventstack.extentreports.*;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import TMDBjavaclass.TMDBtestinghelper;

public class TMDBtesting {

    WebDriver driver;
    ExtentReports extent;
    ExtentTest test;

    @BeforeClass
    public void setupReport() {
        ExtentSparkReporter spark = new ExtentSparkReporter("extent-report.html");
        extent = new ExtentReports();
        extent.attachReporter(spark);
    }

    @BeforeMethod
    public void setup() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.get("https://tmdb-discover.surge.sh/");
    }

    @Test(dataProvider = "movieFiltersData", dataProviderClass = DP.class, enabled = true)
    public void selectMovieFiltersTest(String type, String genre, String startYear, String endYear, double rating) {
        test = extent.createTest("Select Movie Filters Test - " + type + " | " + genre);
        TMDBtestinghelper.selectMovieFilters(driver, type, genre, startYear, endYear, rating, test);
    }

    @Test(dataProvider = "searchData", dataProviderClass = DP.class, enabled = true)
    public void movieOrTvShowSearchTest(String moviesOrShows) {
        test = extent.createTest("Search Movie/TV Show Test - " + moviesOrShows);
        TMDBtestinghelper.movieOrTvShowSearch(driver, moviesOrShows, test);
    }

    @Test(enabled = true)
    public void moviePopularAPITest() {
        test = extent.createTest("Movie Popular API Test");
        TMDBtestinghelper.moviePopularAPI(test);
    }

    @Test(enabled = true)
    public void pagination() throws InterruptedException {
        test = extent.createTest("Pagination implementation");
        TMDBtestinghelper.clickPagination(driver,"1",test);
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @AfterClass
    public void flushReport() {
        extent.flush();
    }
}
