package com.radwanalbunni.tests.validation;

import com.radwanalbunni.automation.core.base.UiBaseTest;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

@Epic("Automation Framework")
@Feature("Configuration Failure Evidence")
public class ConfigurationFailureValidationTest extends UiBaseTest {

    @BeforeMethod(alwaysRun = true)
    public void failConfigurationForEvidence() {
        throw new IllegalStateException("Intentional setup failure for evidence validation");
    }

    @Test
    @Story("Capture evidence when test setup fails")
    @Description("Verify configuration failures preserve framework logs and browser evidence")
    public void testConfigurationFailureEvidence() {
        Assert.fail("This test must be skipped after its intentional setup failure");
    }
}
