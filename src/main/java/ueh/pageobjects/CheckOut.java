package ueh.pageobjects;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import ueh.abstractcomponents.AbstractComponents;

import java.util.List;
import java.util.Objects;

public class CheckOut extends AbstractComponents {
    WebDriver driver;
    public CheckOut(WebDriver driver) {
        super(driver);
        this.driver = driver;
        PageFactory.initElements(driver, this);
    }

    @FindBy(css = ".details__user label[type='text']")
    WebElement userEmail;
    @FindBy(css = "input[placeholder='Select Country']")
    WebElement countryInput;
    @FindBy(css = "button[type = 'button'] span")
    List<WebElement> countryListSuggestions;
    @FindBy(css = ".details__user .actions a")
    WebElement placeOrderButton;

    By pageVisible = By.cssSelector(".details__user a");

    public String getEmailText(){
        waitForElementToBeVisible(pageVisible);
        return userEmail.getText();

    }

    public void enterCountry(String keyword, String country) {
        countryInput.sendKeys(keyword);
        //Click country
        Objects.requireNonNull(countryListSuggestions.stream().filter(s -> s.getText().toLowerCase().contains(country.toLowerCase())).findFirst()
                .orElse(null)).click();
    }

    public OrderConfirmation placeOrder(){
        placeOrderButton.click();
        return new OrderConfirmation(driver);
    }


}
