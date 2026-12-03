package com.radwanalbunni.automation.ui.components;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public final class AutomationExerciseOverlayHandler {

    private static final Logger log = LogManager.getLogger(AutomationExerciseOverlayHandler.class);
    private static final By SURVEY_CLOSE = By.xpath(
            "//*[@role='dialog' or contains(concat(' ', normalize-space(@class), ' '), ' modal ')]"
                    + "//*[self::button or self::a][normalize-space()='Close']");
    private static final By AD_CLOSE = By.xpath("//*[normalize-space()='Close' and not(*)]");
    private static final By GOOGLE_SURVEY = By.xpath("//*[contains(normalize-space(), 'Powered by Google')]");

    private final WebDriver driver;

    public AutomationExerciseOverlayHandler(WebDriver driver) {
        this.driver = driver;
    }

    public boolean closeIfPresent() {
        try {
            for (WebElement close : driver.findElements(SURVEY_CLOSE)) {
                if (close.isDisplayed()) {
                    return close(close, "survey overlay");
                }
            }
            for (WebElement close : driver.findElements(AD_CLOSE)) {
                Rectangle bounds = close.getRect();
                if (close.isDisplayed()
                        && bounds.getX() >= driver.manage().window().getSize().getWidth() / 2
                        && bounds.getY() <= driver.manage().window().getSize().getHeight() / 3) {
                    return close(close, "advertisement overlay");
                }
            }
            for (WebElement frame : driver.findElements(By.tagName("iframe"))) {
                try {
                    driver.switchTo().frame(frame);
                    if (!driver.findElements(GOOGLE_SURVEY).isEmpty()) {
                        for (WebElement close : driver.findElements(AD_CLOSE)) {
                            if (close.isDisplayed()) {
                                return close(close, "survey iframe");
                            }
                        }
                    }
                } catch (WebDriverException exception) {
                    log.debug("[Overlay] Survey iframe was not actionable", exception);
                } finally {
                    driver.switchTo().defaultContent();
                }
            }
        } catch (WebDriverException exception) {
            log.debug("[Overlay] Detection was not actionable", exception);
        }
        log.info("[Overlay] No known overlay found");
        return false;
    }

    private boolean close(WebElement button, String kind) {
        log.info("[Overlay] Detected {}; closing", kind);
        try {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", button);
            boolean closed = new WebDriverWait(driver, Duration.ofSeconds(2))
                    .until(ExpectedConditions.invisibilityOf(button));
            log.info("[Overlay] Close result for {}: {}", kind, closed ? "closed" : "still visible");
            return closed;
        } catch (WebDriverException exception) {
            log.warn("[Overlay] Could not close {}", kind, exception);
            return false;
        }
    }
}
