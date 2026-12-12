package com.framework.pages;

import io.qameta.allure.Allure;

public final class ProductsPage extends BasePage {

    private static final String PAGE_TITLE = ".title";

    public String getTitle() {
        return Allure.step("Read products page title", () -> {
            waitForVisible(PAGE_TITLE);
            return text(PAGE_TITLE);
        });
    }
}
