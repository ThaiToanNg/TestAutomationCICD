package ueh.pageobjects;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import ueh.abstractcomponents.AbstractComponents;

import java.util.Arrays;
import java.util.List;

public class ProductCatalog extends AbstractComponents {
    WebDriver driver;

    public ProductCatalog(WebDriver driver) {
        super(driver);
        this.driver = driver;
        PageFactory.initElements(driver, this);
    }

    By shopIdentification = By.cssSelector("a[class='blinkingText']");
    By byProductName = By.cssSelector("h5 b");
    By byButtonAddToCart = By.cssSelector("button[class='btn w-10 rounded']");
    By byToast = By.id("toast-container");
    By bySpinner = By.className("ngx-spinner-overlay");

    @FindBy(css = "div[class='card-body']")
    List<WebElement> productList;
    @FindBy(id = "toast-container")
    WebElement toast;
    @FindBy(className = "ngx-spinner-overlay")
    WebElement spinner;
    @FindBy(css = "button[routerlink='/dashboard/cart'] label")
    WebElement cartNumber;



    public String getUrl() {
        waitForElementToBeVisible(shopIdentification);
        return driver.getCurrentUrl();
    }

    public List<WebElement> getProductList() {
        return productList;
    }

    public void addProductToCart(String[] product) {
        waitForElementToBeVisible(shopIdentification);
        for (WebElement p : productList) {
            String productName = p.findElement(byProductName).getText().toLowerCase();
            boolean match = Arrays.stream(product).anyMatch(s -> productName.contains(s.toLowerCase()));
            if (match) {
                moveToElement(p.findElement(byButtonAddToCart));
                p.findElement(byButtonAddToCart).click();
                waitForElementToBeVisible(byToast);
                waitForElementToBeInvisible(spinner);
            }
        }
    }

    public boolean verifySpinner(){
        productList.get(0).findElement(byButtonAddToCart).click();
        try{
            waitForElementToBeVisible(bySpinner);
            waitForElementToBeInvisible(spinner);
            return true;
        }
        catch(TimeoutException e){
            return false;
        }
    }
    public int getCartNumber(){
        return Integer.parseInt(cartNumber.getText());
    }

}
