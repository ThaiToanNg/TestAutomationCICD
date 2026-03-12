package ueh.test;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import ueh.pageobjects.LandingPage;

import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class EndToEndTest {
    public static void main(String[] args) throws InterruptedException {
        //Just comment to test automation CICD
        //Add Webdriver manager dependency
        WebDriverManager.chromedriver().setup();
        WebDriver driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.manage().deleteAllCookies();
        driver.get("https://rahulshettyacademy.com/client/#/auth/login");

        //Add implicit wait to handle some minor issues
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5L));

        //Verify login successfully
        String loginURL = driver.getCurrentUrl();
        String userName = "thaitoanng2412@gmail.com";
        String password = "Thaitoan@2412";
        LandingPage landingPage = new LandingPage(driver);
        driver.findElement(By.id("userEmail")).sendKeys(userName);
        driver.findElement(By.id("userPassword")).sendKeys(password);
        driver.findElement(By.id("login")).click();
        //Explicit wait
        WebDriverWait explicitlyWait = new WebDriverWait(driver, Duration.ofSeconds(5));
        explicitlyWait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("a[class='blinkingText']")));
        String shopPageURL = driver.getCurrentUrl();
        System.out.println("Shop title: "+ shopPageURL+"\n"+"Login title: "+ loginURL);
        Assert.assertNotEquals(shopPageURL, loginURL); //Verify login successfully

        //Add product zara into cart
        String[] product = {"Zara","adidas"};

        //1. Get list of product
        List<WebElement> productList = driver.findElements(By.cssSelector("div[class='card-body']"));
        //2. Get demand product and add to cart and toast verify
        for(WebElement p : productList) {
            String productName = p.findElement(By.cssSelector("h5 b")).getText().toLowerCase();
            boolean match = Arrays.stream(product).anyMatch(s -> productName.contains(s.toLowerCase()));
            if(match) {
                p.findElement(By.cssSelector("button[class='btn w-10 rounded']")).click();
                explicitlyWait.until(ExpectedConditions.visibilityOfElementLocated(By.id("toast-container")));
                Assert.assertTrue(driver.findElement(By.id("toast-container")).isDisplayed());
                explicitlyWait.until(ExpectedConditions.invisibilityOf(driver.findElement(By.className("ngx-spinner-overlay"))));
                //ngx-spinner-overlay
            }
        }

        //Verify cart label number = product demand list size
        Assert.assertEquals(Integer.parseInt(driver.findElement(By.cssSelector("button[routerlink='/dashboard/cart'] label")).getText()),product.length);
        //Click on cart
        driver.findElement(By.cssSelector("button[routerlink='/dashboard/cart']")).click();
        //Explicit wait cart details page
        explicitlyWait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//h1[text()='My Cart']")));
        //Verify the added product appear in cart details
        //1. Get the list of product in cart
        List<WebElement> productCartList = driver.findElements(By.cssSelector(".cartSection h3"));
        //2. Check size of the list product in cart vs size of product demand
        Assert.assertEquals(productCartList.size(), product.length);
        //3. For each product in cart, compare with product demand
        for (WebElement p : productCartList) {
            Assert.assertTrue(Arrays.stream(product).anyMatch(s -> p.getText().toLowerCase().contains(s.toLowerCase())));
        }

        //Checkout
        //1. Click on checkout button
        driver.findElement(By.cssSelector(".subtotal.cf button")).click();
        //2. Explicict wait
        explicitlyWait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".details__user a")));
        //3. Verify your email
        Assert.assertEquals(driver.findElement(By.cssSelector(".details__user label[type='text']")).getText(),userName);;
        //4. Enter country and place order
        String countryKeyword = "vie";
        String country = "vietnam";
        driver.findElement(By.cssSelector("input[placeholder='Select Country']")).sendKeys(countryKeyword);
        //4.1. Get list of country suggestion
        List<WebElement> countryListSuggestion = driver.findElements(By.cssSelector("button[type = 'button'] span"));
        //4.2. Click country
        Objects.requireNonNull(countryListSuggestion.stream().filter(s -> s.getText().toLowerCase().contains(country.toLowerCase())).findFirst()
                .orElse(null)).click();
        //4.3. Place order
        driver.findElement(By.cssSelector(".details__user .actions a")).click();
        //Explicit wait
        explicitlyWait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//h1[text()=' Thankyou for the order. ']")));
        //4.4. Verify place order successfully
        Assert.assertTrue(driver.findElement(By.xpath("//h1[text()=' Thankyou for the order. ']")).getText().toLowerCase().contains("thankyou"));
        //5. Grab the order id
        //5.1. Get list of order id
        WebElement orderPlace = driver.findElements(By.xpath("//td[@style='text-align: center; font-size: 14px;']")).get(1);
        List<WebElement> orderIdList= orderPlace.findElements(By.tagName("label"));
        List<String> orderIdListTring = orderIdList.stream().map(WebElement::getText).collect(Collectors.toList());
        orderIdListTring.forEach(System.out::println);
    }

}
