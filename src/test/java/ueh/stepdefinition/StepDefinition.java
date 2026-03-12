package ueh.stepdefinition;

import io.cucumber.java.After;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import ueh.pageobjects.*;
import ueh.testcomponents.BaseTest;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class StepDefinition extends BaseTest {
    //Variables:
    LandingPage landingPage;
    ProductCatalog productCatalog;
    CartDetails cartDetails;
    CheckOut checkOut;
    OrderConfirmation orderConfirmation;
    String[] product;

    @Given("I navigate to Landing page")
    public void navigateToLandingPage() throws IOException {
        landingPage = launchApp();
    }

    @Given ("^I logged in with user name and password (.+) and (.+)$")
    public void logInWithUserNameAndPassword(String userName, String password) {
        productCatalog = landingPage.login(userName, password);

    }

    @When("^I add products (.+) to cart$")
    public void addProductsToCart(String products) {
        product = products.split(",");

        //2. Get demand product and add to cart and toast verify
        productCatalog.addProductToCart(product);

        //Verify cart label number = product demand list size
        Assert.assertEquals(productCatalog.getCartNumber(), product.length);
    }
    @And("I click on cart button to initialize checkout")
    public void clickOnCart(){
        //Click on cart
        cartDetails = productCatalog.clickOnCart();
        //Verify the added product appear in cart details
        //1. Get the list of product in cart
        List<WebElement> productCartList = cartDetails.getProductList();
        //2. Check size of the list product in cart vs size of product demand
        Assert.assertEquals(productCartList.size(), product.length);
        //3. For each product in cart, compare with product demand
        for (WebElement p : productCartList) {
            Assert.assertTrue(Arrays.stream(product).anyMatch(s -> p.getText().toLowerCase().contains(s.toLowerCase())));
        }
    }
    @And("^I checkout and submit the order with (.+)$")
    public void submitOrder(String userName) {
        //Checkout
        //1. Click on checkout button
        checkOut = cartDetails.clickOnCheckOut();
        //3. Verify your email
        Assert.assertEquals(checkOut.getEmailText(), userName);
        ;
        //4. Enter country and place order
        String countryKeyword = "vie";
        String country = "vietnam";
        checkOut.enterCountry(countryKeyword, country);
        //4.3. Place order
        orderConfirmation = checkOut.placeOrder();
    }
    @Then("system should navigate me to Confirmation page with the productList I ordered")
    public void navigateToConfirmationPage() {
        //4.4. Verify place order successfully
        Assert.assertTrue(orderConfirmation.verifyConfirmationText());
        //5. Grab the order id
        //5.1. Get list of order id
        List<String> orderIdList = orderConfirmation.getOrderIdList().stream().map(s -> s.replace("|", "").trim()).collect(Collectors.toList());
    }
    @After
    public void tearDown() {
        quitDriver();
    }
    @Then("system should display error message: {string}")
    public void displayErrorMessage(String message) {
        Assert.assertTrue(message.equalsIgnoreCase(landingPage.getErrorLoginMessage().trim()));
    }



}
