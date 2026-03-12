package ueh.test;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import ueh.pageobjects.*;
import ueh.testcomponents.BaseTest;

import javax.print.attribute.standard.JobKOctets;
import java.io.File;
import java.io.IOException;
import java.time.Duration;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class EndToEndTest2 extends BaseTest {
    List<String> orderIdList;
    String userName;
    String password;
    List<String> productList;

    @Test(dataProvider = "getSubmitOrderData", groups = {"Purchase"})
    public void submitOrder(HashMap<String, Object> inputData) {
        //Verify login successfully
        userName = inputData.get("userName").toString();
        password = inputData.get("password").toString();
        String loginURL = landingPage.getURL();
        ProductCatalog productCatalog = landingPage.login(userName, password);

        //Get shop url
        String shopPageURL = productCatalog.getUrl();
        System.out.println("Shop title: " + shopPageURL + "\n" + "Login title: " + loginURL);
        Assert.assertNotEquals(shopPageURL, loginURL); //Verify login successfully

        productList = (List<String>) inputData.get("productList");
        String[] product = productList.toArray(new String[0]);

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
            Assert.assertTrue(Arrays.stream(product).anyMatch(s -> p.getText().toLowerCase().contains(s.toLowerCase())));
        }

        //Checkout
        //1. Click on checkout button
        CheckOut checkOut = cartDetails.clickOnCheckOut();
        //3. Verify your email
        Assert.assertEquals(checkOut.getEmailText(), userName);
        ;
        //4. Enter country and place order
        String countryKeyword = "vie";
        String country = "vietnam";
        checkOut.enterCountry(countryKeyword, country);
        //4.3. Place order
        OrderConfirmation orderConfirmation = checkOut.placeOrder();

        //4.4. Verify place order successfully
        Assert.assertTrue(orderConfirmation.verifyConfirmationText());
        //5. Grab the order id
        //5.1. Get list of order id
        orderIdList = orderConfirmation.getOrderIdList().stream().map(s -> s.replace("|", "").trim()).collect(Collectors.toList());
    }

    @Test(dependsOnMethods = {"submitOrder"}, dataProvider = "getAccount")
    //Verify the product display in order history
    public void verifyOrderPlace(HashMap<String, Object> inputData) {
        userName = inputData.get("userName").toString();
        password = inputData.get("password").toString();
        ProductCatalog productCatalog = landingPage.login(userName, password);
        OrderHistory orderHistory = productCatalog.clickOnOrderHistory();
        int numberOfOrders = orderIdList.size();
        List<String> orderIdHistoryList = orderHistory.getOrderId(numberOfOrders);
        boolean result = orderIdList.containsAll(orderIdHistoryList) && orderIdHistoryList.containsAll(orderIdList);
        Assert.assertTrue(result);
    }

    //Parameterize test cases
    @DataProvider
    public Object[][] getSubmitOrderData() throws IOException {
/*        Map<String,Object> map = new HashMap<>();
        map.put("userName", "thaitoanng2412@gmail.com");
        map.put("password", "Thaitoan@2412");
        map.put("productList", new String[]{"Zara", "adidas"});

        Map<String,Object> map1 = new HashMap<>();
        map1.put("userName", "thaitoanng2412@gmail.com");
        map1.put("password", "Thaitoan@2412");
        map1.put("productList", new String[]{"Zara", "iphone"});*/
//        return new Object[][]{{map},{map1}};
        List<HashMap<String, Object>> mapList = getJsonData(System.getProperty("user.dir") +"/src/test/java/ueh/testData/SubmitOrderData.json");
        return mapList.stream()
                .map(m -> new Object[]{m}) //{map}, {map1}
                .toArray(Object[][]::new); //[{map},{map1}]
/*        Object[][] data = new Object[mapList.size()][1];
        for (int i = 0; i < mapList.size(); i++) {
            data[i][0] = mapList.get(i);
        }
        return data;*/
    }
    @DataProvider
    public Object[][] getAccount() throws IOException {
        List<HashMap<String, Object>> mapList = getJsonData(System.getProperty("user.dir") +"/src/test/java/ueh/testData/Account.json");
        return mapList.stream()
                .map(m-> new Object[] {m})
                .toArray(Object[][]::new);

/*        return new Object[][]{{"thaitoanng2412@gmail.com", "Thaitoan@2412"},
                {"thaitoanng2412@gmail.com", "Thaitoan@2412"}};*/
    }
}
