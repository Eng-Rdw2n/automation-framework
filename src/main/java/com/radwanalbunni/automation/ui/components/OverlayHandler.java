package com.radwanalbunni.automation.ui.components;

import com.radwanalbunni.automation.core.config.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public interface OverlayHandler {
    boolean closeBlockingAd(By target);
    boolean closeIfPresent();

    static OverlayHandler forSite(WebDriver driver) {
        return switch (ConfigReader.getInstance().getOverlayHandler()) {
            case "automation-exercise" -> new AutomationExerciseOverlayHandler(driver);
            case "none" -> new OverlayHandler() {
                public boolean closeBlockingAd(By target) { return false; }
                public boolean closeIfPresent() { return false; }
            };
            default -> throw new IllegalArgumentException("Unknown UI overlay handler configuration");
        };
    }
}
