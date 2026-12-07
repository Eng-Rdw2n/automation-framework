package com.radwanalbunni.automation.ui.pages;

import com.radwanalbunni.automation.core.config.ConfigReader;
import com.radwanalbunni.automation.core.driver.DriverFactory;
import com.radwanalbunni.automation.ui.components.AutomationExerciseOverlayHandler;
import com.radwanalbunni.automation.ui.utils.WaitUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.Select;

import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Paths;
import java.util.Locale;

public class BasePage {

    protected final WebDriver driver;
    protected final WaitUtils waitUtils;
    private final AutomationExerciseOverlayHandler overlays;
    protected static final Logger log = LogManager.getLogger(BasePage.class);

    public BasePage() {
        this.driver = DriverFactory.getDriver();
        this.waitUtils = new WaitUtils(driver, ConfigReader.getInstance().getExplicitWait());
        this.overlays = new AutomationExerciseOverlayHandler(driver);
    }

    public void click(By locator) {
        log.info("[UI ACTION] Click -> {}", locator);
        for (int attempt = 1; attempt <= 2; attempt++) {
            try {
                WebElement element = waitUtils.waitForClickable(locator);

                ((JavascriptExecutor) driver)
                        .executeScript("arguments[0].scrollIntoView({block:'center'});", element);
                element.click();
                log.info("[UI SUCCESS] Clicked -> {}", locator);
                return;
            } catch (StaleElementReferenceException e) {
                if (attempt == 2) {
                    log.error("[UI ERROR] Click failed after stale-element retry -> {}", locator, e);
                    throw e;
                }
                log.warn("[UI WARN] Stale element -> {} (retrying click once)", locator);
            } catch (ElementClickInterceptedException e) {
                if (attempt == 1 && overlays.closeBlockingAd(locator)) {
                    log.info("[UI RETRY] Overlay closed; retrying click once -> {}", locator);
                    continue;
                }
                log.error("[UI ERROR] Click intercepted -> {}", locator, e);
                throw e;
            } catch (TimeoutException e) {
                if (attempt == 1 && overlays.closeIfPresent()) {
                    log.info("[UI RETRY] Overlay closed; retrying click once -> {}", locator);
                    continue;
                }
                log.error("[UI ERROR] Click timed out -> {}", locator, e);
                throw e;
            } catch (Exception e) {
                log.error("[UI ERROR] Click failed -> {}", locator, e);
                throw e;
            }
        }
    }

    public void type(By locator, String text) {
        log.info("[UI ACTION] Enter text -> {}", locator);
        for (int attempt = 1; attempt <= 2; attempt++) {
            try {
                WebElement element = waitUtils.waitForVisibility(locator);
                element.clear();
                element.sendKeys(text);
                log.info("[UI SUCCESS] Text entered -> {}", locator);
                return;
            } catch (ElementClickInterceptedException | TimeoutException e) {
                if (attempt == 1 && overlays.closeIfPresent()) {
                    log.info("[UI RETRY] Overlay closed; retrying text entry once -> {}", locator);
                    continue;
                }
                log.error("[UI ERROR] Enter text failed -> {}", locator, e);
                throw e;
            } catch (Exception e) {
                log.error("[UI ERROR] Enter text failed -> {}", locator, e);
                throw e;
            }
        }
    }

    public void uploadFile(By locator, String filePath) {
        String fileName = Paths.get(filePath).getFileName().toString();
        log.info("[UI ACTION] Upload file '{}' -> {}", fileName, locator);

        String absolutePath = resolveResourcePath(filePath);
        try {
            WebElement element = waitUtils.waitForVisibility(locator);
            element.sendKeys(absolutePath);
            log.info("[UI SUCCESS] Uploaded file '{}'", fileName);
        } catch (RuntimeException exception) {
            log.error("[UI ERROR] Upload failed '{}'", fileName, exception);
            throw exception;
        }
    }

    private String resolveResourcePath(String filePath) {
        URL resource = getClass().getClassLoader().getResource(filePath);
        if (resource == null) {
            throw new IllegalArgumentException("Upload resource was not found: " + filePath);
        }

        try {
            return Paths.get(resource.toURI()).toString();
        } catch (URISyntaxException exception) {
            throw new IllegalStateException("Upload resource path is invalid: " + filePath, exception);
        }
    }

    public String getText(By locator) {
        log.info("[UI ACTION] GetText -> {}", locator);
        for (int attempt = 1; attempt <= 2; attempt++) {
            try {
                String text = waitUtils.waitForVisibility(locator).getText();
                log.info("[UI SUCCESS] Text retrieved -> {}", locator);
                return text;
            } catch (TimeoutException e) {
                if (attempt == 1 && overlays.closeIfPresent()) {
                    log.info("[UI RETRY] Overlay closed; retrying text retrieval once -> {}", locator);
                    continue;
                }
                log.error("[UI ERROR] GetText failed -> {}", locator, e);
                throw e;
            } catch (Exception e) {
                log.error("[UI ERROR] GetText failed -> {}", locator, e);
                throw e;
            }
        }
        throw new IllegalStateException("Text retrieval ended without a result");
    }

    /**
     * Returns the browser's native validation message for a form field.
     */
    public String getNativeValidationMessage(By locator) {
        WebElement element = waitUtils.waitForVisibility(locator);
        return (String) ((JavascriptExecutor) driver).executeScript(
                "return arguments[0].validationMessage;", element
        );
    }

    /**
     * Checks browser-native validation without depending on locale-specific validation text.
     */
    public boolean isFieldValid(By locator) {
        WebElement element = waitUtils.waitForVisibility(locator);
        Object result = ((JavascriptExecutor) driver).executeScript(
                "return arguments[0].checkValidity();", element
        );
        return Boolean.TRUE.equals(result);
    }

    public boolean isDisplayed(By locator) {
        try {
            waitUtils.waitForVisibility(locator);
            log.info("[UI CHECK] Displayed -> {}", locator);
            return true;
        } catch (TimeoutException | NoSuchElementException exception) {
            if (isOverloadPageVisible()) {
                throw new TimeoutException("Site overload page appeared while checking " + locator, exception);
            }
            log.warn("[UI CHECK] NOT displayed -> {}", locator);
            return false;
        }
    }

    private boolean isOverloadPageVisible() {
        String marker = ConfigReader.getInstance().getRetryBackoffPageText();
        if (marker.isBlank()) {
            return false;
        }
        try {
            return driver.getPageSource().toLowerCase(Locale.ROOT)
                    .contains(marker.toLowerCase(Locale.ROOT));
        } catch (WebDriverException exception) {
            log.debug("[UI CHECK] Could not inspect the page for overload", exception);
            return false;
        }
    }

    public void selectByVisibleText(By locator, String text) {
        log.info("[UI ACTION] Select option -> {}", locator);
        try {
            WebElement element = waitUtils.waitForVisibility(locator);
            Select select = new Select(element);
            select.selectByVisibleText(text);
            log.info("[UI SUCCESS] Option selected -> {}", locator);
        } catch (Exception e) {
            log.error("[UI ERROR] Select option failed -> {}", locator, e);
            throw e;
        }
    }

    public void acceptAlert() {
        log.info("[UI ACTION] Accept alert");
        try {
            Alert alert = waitUtils.waitForAlert();
            log.info("[UI ALERT] Alert displayed");
            alert.accept();
            log.info("[UI SUCCESS] Alert accepted");
        } catch (Exception e) {
            log.error("[UI ERROR] Failed to accept alert", e);
            throw e;
        }
    }
}
