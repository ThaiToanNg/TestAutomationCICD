package ueh.pageobjects;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import ueh.abstractcomponents.AbstractComponents;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class OrderHistory extends AbstractComponents {
    WebDriver driver;
    public OrderHistory(WebDriver driver) {
        super(driver);
        this.driver = driver;
        PageFactory.initElements(driver, this);
    }

    @FindBy(css = "tbody tr th:nth-child(1)")
    List<WebElement> orderIdListElements;


    public List<String> getOrderId(int numberOfOrders) {
        return orderIdListElements.stream()
                .limit(numberOfOrders)
                .map(WebElement::getText)
                .collect(Collectors.toList());
    }
}
