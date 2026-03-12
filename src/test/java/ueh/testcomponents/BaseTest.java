package ueh.testcomponents;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.apache.commons.io.FileUtils;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import ueh.pageobjects.LandingPage;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Properties;

public class BaseTest {
    WebDriver driver;
    public LandingPage landingPage;
    public WebDriver iniDriver() throws IOException {
        Properties prop = new Properties();
        FileInputStream fis = new FileInputStream(System.getProperty("user.dir")+"//src//main//java/ueh//resources//GlobalData.properties");
        prop.load(fis);
        String browser = System.getProperty("browser") != null ?  System.getProperty("browser"): prop.getProperty("browser");
        ChromeOptions chromeOptions = new ChromeOptions();
        if (browser.contains("chrome")) {
            if (browser.contains("headless")) {
                chromeOptions.addArguments("--headless=new");
                chromeOptions.addArguments("--window-size=1440,900");
            }
            WebDriverManager.chromedriver().setup();
            driver = new ChromeDriver(chromeOptions);
        }
        else if (browser.equalsIgnoreCase("firefox")) {
            WebDriverManager.firefoxdriver().setup();
            driver = new FirefoxDriver();
        }
        else if (browser.equalsIgnoreCase("edge")) {
            WebDriverManager.edgedriver().setup();
            driver = new EdgeDriver();
        }

        if (!browser.contains("headless")) {
            driver.manage().window().maximize();
        }

        driver.manage().deleteAllCookies();
        //Add implicit wait to handle some minor issues
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5L));
        return driver;
    }
    @BeforeMethod(alwaysRun = true)
    public LandingPage launchApp() throws IOException {
        driver = iniDriver();
        landingPage = new LandingPage(driver);
        landingPage.goTo();
        return landingPage;
    }
    @AfterMethod(alwaysRun = true)
    public void quitDriver() {
        driver.quit();
    }
    public List<HashMap<String, Object>> getJsonData(String filePath) throws IOException {
        //Read json to String
        String jsonData = Files.readString(Paths.get(filePath), StandardCharsets.UTF_8);
        //Convert String json to Hashmap
        ObjectMapper mapper = new ObjectMapper(); //Jackson databind class
        return mapper.readValue(jsonData, new TypeReference<List<HashMap<String, Object>>>(){});
    }

    public String takeScreenshot(String testCaseName, WebDriver driver) throws IOException {
        //Convert driver to screenshot
        TakesScreenshot ts = (TakesScreenshot) driver;
        //Take screenshot
        File source = ts.getScreenshotAs(OutputType.FILE);
        //Get destination string path
        String destinationPath = System.getProperty("user.dir")+"//reports//testFailedImage//" + testCaseName + ".png";
        //Create file for this destination
        File dest = new File(destinationPath);
        //Copy file screenshot into destination file
        FileUtils.copyFile(source, dest);
        //Return destination path string
        return destinationPath;
    }
}
