package ueh.test;

import lombok.Data;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import ueh.pageobjects.CartDetails;
import ueh.pageobjects.ProductCatalog;
import ueh.testcomponents.BaseTest;
import ueh.testcomponents.Retry;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

public class ErrorCaseTest extends BaseTest {
    @Test(groups = {"ErrorHandling"}, dataProvider = "invalidLoginData", retryAnalyzer = Retry.class)
    public void loginFailed(HashMap<String, Object> inputData) {
        String userName = inputData.get("userName").toString();
        String password = inputData.get("password").toString();
        String errorMessage = "Incorrect email or password.";
        landingPage.login(userName, password);
        Assert.assertTrue(errorMessage.equalsIgnoreCase(landingPage.getErrorLoginMessage().trim()));
    }

    @Test(dataProvider = "productErrorValidationData")
    public void productErrorValidation(HashMap<String, Object> inputData) {
        String userName = inputData.get("userName").toString();
        String password = inputData.get("password").toString();
        List<String> products = (List<String>) inputData.get("productList");
        //Verify login successfully
        String loginURL = landingPage.getURL();
        ProductCatalog productCatalog = landingPage.login(userName, password);

        //Add product zara into cart
        String[] product = products.toArray(new String[0]);

        //1. Get list of product
        List<WebElement> productList = productCatalog.getProductList();
        //2. Get demand product and add to cart and toast verify
        productCatalog.addProductToCart(product);

        //Verify cart label number = product demand list size
        Assert.assertEquals(productCatalog.getCartNumber(), product.length);


        //Click on cart
        CartDetails cartDetails = productCatalog.clickOnCart();
        //Verify the added product appear in cart details
        //1. Get the list of product in cart
        List<WebElement> productCartList = cartDetails.getProductList();
        //2. Check size of the list product in cart vs size of product demand
        Assert.assertEquals(productCartList.size(), product.length);
        //3. For each product in cart, compare with product demand
        for (WebElement p : productCartList) {
            Assert.assertFalse(Arrays.stream(product).anyMatch(s -> p.getText().toLowerCase().contains(s.toLowerCase())));
        }
    }

    @DataProvider
    public Object[][] invalidLoginData() throws IOException {
        List<HashMap<String, Object>> mapList = getJsonData(System.getProperty("user.dir")+"/src/test/java/ueh/testData/InvalidAccount.json");
        return mapList.stream().map(m -> new Object[] {m})
                .toArray(Object[][]::new);
    }

    @DataProvider
    public Object[][] productErrorValidationData() throws IOException {
        List<HashMap<String, Object>> mapList = getJsonData(System.getProperty("user.dir")+"/src/test/java/ueh/testData/ProductErrorValidation.json");
        return mapList.stream()
                .map(m-> new Object[] {m})
                .toArray(Object[][]::new);

    }
}
