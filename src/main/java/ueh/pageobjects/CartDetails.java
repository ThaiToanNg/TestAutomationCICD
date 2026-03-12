package ueh.pageobjects;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import ueh.abstractcomponents.AbstractComponents;

import java.util.Arrays;
import java.util.List;

public class CartDetails extends AbstractComponents {
    WebDriver driver;

    public CartDetails(WebDriver driver) {
        super(driver);
        this.driver = driver;
        PageFactory.initElements(driver, this);
    }

    @FindBy(css = ".cartSection h3")
    private List<WebElement> productCartList;
    @FindBy(css = ".subtotal.cf button")
    private WebElement checkOutButton;
    private final By byCheckoutbutton = By.cssSelector(".subtotal.cf button");

    private final By byCartPage = By.xpath("//h1[text()='My Cart']");


    public List<WebElement> getProductList() {
        waitForElementToBeVisible(byCartPage);
        return productCartList;
    }

    public CheckOut clickOnCheckOut() {
        waitForElementToBeVisible(byCheckoutbutton);
        moveToElement(checkOutButton);
        checkOutButton.click();
        return new CheckOut(driver);
    }
}
