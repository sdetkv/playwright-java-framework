package com.framework.pages;

import io.qameta.allure.Allure;

public final class LoginPage extends BasePage {

    private static final String USERNAME_INPUT = "#user-name";
    private static final String PASSWORD_INPUT = "#password";
    private static final String LOGIN_BUTTON   = "#login-button";
    private static final String ERROR_MESSAGE  = "[data-test='error']";

    public LoginPage open() {
        Allure.step("Open login page", () -> {
            navigate("/");
            waitForVisible(LOGIN_BUTTON);
        });
        return this;
    }

    public void login(String username, String password) {
        Allure.step("Login as '" + username + "'", () -> {
            fill(USERNAME_INPUT, username);
            fill(PASSWORD_INPUT, password);
            click(LOGIN_BUTTON);
        });
    }

    public String getErrorMessage() {
        waitForVisible(ERROR_MESSAGE);
        return text(ERROR_MESSAGE);
    }
}
