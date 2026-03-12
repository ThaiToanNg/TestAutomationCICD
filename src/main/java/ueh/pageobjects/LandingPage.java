package ueh.pageobjects;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import ueh.abstractcomponents.AbstractComponents;

public class LandingPage extends AbstractComponents {
    WebDriver driver;
    public LandingPage(WebDriver driver) {
        super(driver); //Send driver in child to parent constructor
        this.driver = driver;
        PageFactory.initElements(driver, this);

    }
    @FindBy(id = "userEmail")
    WebElement userNameInput;
    @FindBy(id = "userPassword")
    WebElement passwordInput;
    @FindBy(id = "login")
    WebElement loginButton;
    @FindBy(css = "div[role='alert']")
    WebElement alertMessage;

    By byAlertMessage = By.cssSelector("div[role='alert']");

    //Create login method
    public ProductCatalog login(String userName, String password) {
        userNameInput.sendKeys(userName);
        passwordInput.sendKeys(password);
        loginButton.click();
        return new ProductCatalog(driver);
    }
    //Create goTo method
    public void goTo(){
        driver.get("https://rahulshettyacademy.com/client/#/auth/login");
    }
    //Get url
    public String getURL(){
        return driver.getCurrentUrl();
    }

    public String getErrorLoginMessage(){
        waitForElementToBeVisible(byAlertMessage);
        return alertMessage.getText();
    }

}
