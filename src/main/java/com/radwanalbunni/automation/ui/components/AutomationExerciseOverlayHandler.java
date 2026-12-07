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
    private static final By FULL_SCREEN_GOOGLE_AD = By.cssSelector(
            "iframe[id^='aswift_'][title='Advertisement'][src*='googleads.g.doubleclick.net']");

    private final WebDriver driver;

    public AutomationExerciseOverlayHandler(WebDriver driver) {
        this.driver = driver;
    }

    public boolean closeBlockingAd(By target) {
        try {
            WebElement element = driver.findElement(target);
            WebElement blocker = (WebElement) ((JavascriptExecutor) driver).executeScript(
                    "const r = arguments[0].getBoundingClientRect();"
                            + "return document.elementFromPoint(r.left + r.width / 2, r.top + r.height / 2);",
                    element);
            if (blocker != null && !blocker.equals(element)) {
                String tag = blocker.getTagName();
                String title = blocker.getAttribute("title");
                log.info("[Overlay] Click blocker: tag={} title={}", tag, title);
                if ("iframe".equalsIgnoreCase(tag) && isKnownAdFrame(blocker)) {
                    removeKnownAdFrame(blocker);
                    return waitUntilUnblocked(target);
                }
            }
        } catch (WebDriverException exception) {
            log.debug("[Overlay] Could not inspect click blocker for {}", target, exception);
        }
        return closeIfPresent();
    }

    private boolean isKnownAdFrame(WebElement frame) {
        String source = frame.getAttribute("src");
        String title = frame.getAttribute("title");
        return "Advertisement".equalsIgnoreCase(title)
                && source != null
                && (source.contains("doubleclick.net/") || source.contains("googlesyndication.com/"));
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
            if (driver.getCurrentUrl().contains("#google_vignette")) {
                for (WebElement frame : driver.findElements(FULL_SCREEN_GOOGLE_AD)) {
                    if (frame.isDisplayed() && coversViewport(frame)) {
                        log.warn("[Overlay] Full-screen Google vignette detected");
                        removeKnownAdFrame(frame);
                        return true;
                    }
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

    private boolean coversViewport(WebElement frame) {
        Rectangle bounds = frame.getRect();
        return bounds.getWidth() >= driver.manage().window().getSize().getWidth() * 0.9
                && bounds.getHeight() >= driver.manage().window().getSize().getHeight() * 0.9;
    }

    private void removeKnownAdFrame(WebElement frame) {
        String frameId = frame.getAttribute("id");
        if (frameId != null && frameId.matches("aswift_\\d+")) {
            for (WebElement host : driver.findElements(By.id(frameId + "_host"))) {
                boolean containsFrame = Boolean.TRUE.equals(((JavascriptExecutor) driver).executeScript(
                        "return arguments[0].contains(arguments[1]);", host, frame));
                if (containsFrame) {
                    ((JavascriptExecutor) driver).executeScript("arguments[0].remove();", host);
                    log.warn("[Overlay] Removed verified external ad host {}", frameId + "_host");
                    return;
                }
            }
        }
        ((JavascriptExecutor) driver).executeScript("arguments[0].remove();", frame);
        log.warn("[Overlay] Removed verified external ad frame {}", frameId);
    }

    private boolean waitUntilUnblocked(By target) {
        try {
            return new WebDriverWait(driver, Duration.ofSeconds(2)).until(d -> {
                WebElement element = d.findElement(target);
                return Boolean.TRUE.equals(((JavascriptExecutor) d).executeScript(
                        "const r = arguments[0].getBoundingClientRect();"
                                + "const top = document.elementFromPoint(r.left + r.width / 2, r.top + r.height / 2);"
                                + "return top === arguments[0] || arguments[0].contains(top);",
                        element));
            });
        } catch (WebDriverException exception) {
            log.warn("[Overlay] Target is still blocked after removing the ad: {}", target);
            return false;
        }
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
