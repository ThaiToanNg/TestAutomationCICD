package ueh.pageobjects;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import ueh.abstractcomponents.AbstractComponents;

import java.util.List;
import java.util.stream.Collectors;

public class OrderConfirmation extends AbstractComponents {
    WebDriver driver;

    public OrderConfirmation(WebDriver driver) {
        super(driver);
        this.driver = driver;
        PageFactory.initElements(driver, this);
    }

    @FindBy(xpath = "//h1[text()=' Thankyou for the order. ']")
    WebElement confirmationText;
    @FindBy(xpath = "(//td[@style='text-align: center; font-size: 14px;'])[2]")
    WebElement orderPlace;

    By byConfirmationText = By.xpath("//h1[text()=' Thankyou for the order. ']");
    By byLabelOrderId = By.tagName("label");

    public String getConfirmationText() {
        waitForElementToBeVisible(byConfirmationText);
        return confirmationText.getText();
    }

    public boolean verifyConfirmationText() {
        return getConfirmationText().toLowerCase().contains("thankyou");
    }

    public List<String> getOrderIdList() {
        List<WebElement> orderIdList = orderPlace.findElements(byLabelOrderId);
        return orderIdList.stream().map(WebElement::getText).collect(Collectors.toList());
    }

}
