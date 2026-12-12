package com.framework.tests;

import com.framework.base.BaseTest;
import com.framework.config.ConfigManager;
import com.framework.data.TestDataReader;
import com.framework.pages.LoginPage;
import com.framework.pages.ProductsPage;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.Map;

import static org.testng.Assert.assertEquals;

@Feature("Authentication")
public class LoginTest extends BaseTest {

    /** Source file comes from config (testdata.file). Override with -Dtestdata.file=... */
    @DataProvider(name = "loginData", parallel = true)
    public Object[][] loginData() {
        return TestDataReader.toDataProvider(
                TestDataReader.load(ConfigManager.get("testdata.file")));
    }

    @Test(dataProvider = "loginData", description = "Login outcomes driven by test data")
    @Story("Login with multiple users")
    @Severity(SeverityLevel.CRITICAL)
    public void verifyLogin(Map<String, String> data) {
        LoginPage loginPage = new LoginPage().open();
        loginPage.login(data.get("username"), data.get("password"));

        String expected = data.get("expected");
        if ("Products".equals(expected)) {
            assertEquals(new ProductsPage().getTitle(), "Products");
        } else {
            assertEquals(loginPage.getErrorMessage(), expected);
        }
    }
}
