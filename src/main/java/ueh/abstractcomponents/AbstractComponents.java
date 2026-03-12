package ueh.abstractcomponents;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Action;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import ueh.pageobjects.CartDetails;
import ueh.pageobjects.OrderHistory;

import java.time.Duration;

public class AbstractComponents {
    WebDriver driver;
    WebDriverWait explicitWait;
    Actions action;

    public AbstractComponents(WebDriver driver) {
        this.driver = driver;
        explicitWait = new WebDriverWait(driver, Duration.ofSeconds(5));
        action = new Actions(driver);
        PageFactory.initElements(driver, this);
    }

    @FindBy(css = "button[routerlink='/dashboard/cart']")
    WebElement cartButton;
    @FindBy(css = "button[routerlink='/dashboard/myorders']")
    WebElement orderHistoryButton;
    By byOrderHistoryButton = By.cssSelector("button[routerlink='/dashboard/myorders']");


    public void waitForElementToBeVisible(By locator) {
        explicitWait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public void waitForElementToBeInvisible(WebElement element) {
        explicitWait.until(ExpectedConditions.invisibilityOf(element));
    }

    public void waitForElementToBeClickable(By locator) {
        explicitWait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    public void moveToElement(WebElement element) {
        action.moveToElement(element).build().perform();
    }

    public CartDetails clickOnCart() {
        cartButton.click();
        return new CartDetails(driver);
    }
    public OrderHistory clickOnOrderHistory() {
        waitForElementToBeVisible(byOrderHistoryButton);
        orderHistoryButton.click();
        return new OrderHistory(driver);
    }

}
