package com.radwanalbunni.automation.data.factory;

import com.radwanalbunni.automation.api.clients.AccountClient;
import com.radwanalbunni.automation.api.ServiceUnavailableException;
import com.radwanalbunni.automation.core.reporting.AllureAttachments;
import com.radwanalbunni.automation.data.models.domain.RegistrationDataModel;
import com.radwanalbunni.automation.data.models.domain.UserDataModel;
import com.radwanalbunni.automation.data.models.response.ApiMessageResponse;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Creates and deletes isolated accounts for tests that change server-side user state.
 */
public class TestUserFactory {

    private static final Logger log = LogManager.getLogger(TestUserFactory.class);
    private static final int HTTP_OK = 200;
    private static final int ACCOUNT_CREATED = 201;
    private static final int ACCOUNT_DELETED = 200;
    private final AccountClient accountClient;
    private final Runnable recoveryWait;

    public TestUserFactory() {
        this(new AccountClient(), () -> {
            try {
                Thread.sleep(30_000);
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Account recovery wait interrupted", exception);
            }
        });
    }

    TestUserFactory(AccountClient accountClient, Runnable recoveryWait) {
        this.accountClient = accountClient;
        this.recoveryWait = recoveryWait;
    }

    public UserDataModel createUser() {
        RegistrationDataModel registration = newRegistrationData();
        UserDataModel user = new UserDataModel();
        user.setName(registration.getName());
        user.setEmail(registration.getEmail());
        user.setPassword(registration.getPassword());
        ApiMessageResponse response;
        try {
            response = accountClient.createAccount(registration);
        } catch (ServiceUnavailableException exception) {
            recordRecovery("Account creation returned HTTP 503; waiting 30 seconds before checking account state.");
            recoveryWait.run();
            if (accountExists(user)) {
                recordRecovery("Account creation confirmed through account lookup after HTTP 503.");
                return user;
            }
            recordRecovery("Account was not found; retrying creation once with the same credentials.");
            response = accountClient.createAccount(registration);
        }

        if (response.getHttpStatus() != HTTP_OK) {
            throw new IllegalStateException(
                    "Could not create an isolated test account. HTTP status: " + response.getHttpStatus()
            );
        }

        if (response.getResponseCode() != ACCOUNT_CREATED) {
            throw new IllegalStateException(
                    "Could not create an isolated test account. API response: "
                            + response.getResponseCode() + " - " + response.getMessage()
            );
        }

        return user;
    }

    public void deleteUser(UserDataModel user) {
        if (user != null) {
            ApiMessageResponse response;
            try {
                response = accountClient.deleteAccount(user);
            } catch (ServiceUnavailableException exception) {
                recordRecovery("Account cleanup returned HTTP 503; waiting 30 seconds before checking account state.");
                recoveryWait.run();
                try {
                    if (!accountExists(user)) {
                        recordRecovery("Account is absent after cleanup returned HTTP 503.");
                        return;
                    }
                    recordRecovery("Account still exists; retrying cleanup once.");
                    response = accountClient.deleteAccount(user);
                } catch (ServiceUnavailableException unavailable) {
                    recordRecovery("Cleanup WARNING: HTTP 503 persisted. Account deletion is unconfirmed; the temporary account may remain.");
                    return;
                }
            }
            if (response.getHttpStatus() != HTTP_OK || response.getResponseCode() != ACCOUNT_DELETED) {
                recordRecovery("Cleanup WARNING: deletion is unconfirmed. HTTP " + response.getHttpStatus()
                        + ", responseCode " + response.getResponseCode());
            }
        }
    }

    private boolean accountExists(UserDataModel user) {
        var response = accountClient.getUserDetail(user.getEmail());
        if (response.getHttpStatus() == HTTP_OK && response.getResponseCode() == 404) {
            return false;
        }
        if (response.getHttpStatus() == HTTP_OK && response.getResponseCode() == 200
                && response.getUser() != null && user.getEmail().equals(response.getUser().getEmail())) {
            return true;
        }
        throw new IllegalStateException("Could not determine temporary account state. HTTP "
                + response.getHttpStatus() + ", responseCode " + response.getResponseCode());
    }

    private void recordRecovery(String message) {
        log.warn("[TestUserFactory] {}", message);
        AllureAttachments.attachText("Temporary account recovery", message);
    }

    private RegistrationDataModel newRegistrationData() {
        RegistrationDataModel data = new RegistrationDataModel();
        data.setTitle("Mr");
        data.setName("Automation Test User");
        data.setEmail(UniqueDataFactory.email());
        data.setPassword("Test@123");
        data.setDay("1");
        data.setMonth("January");
        data.setYear("1990");
        data.setFirstname("Automation");
        data.setLastname("User");
        data.setCompany("QA Automation");
        data.setAddress1("1 Test Street");
        data.setAddress2("");
        data.setCountry("India");
        data.setZipcode("12345");
        data.setState("Dubai");
        data.setCity("Dubai");
        data.setMobileNumber("+971500000000");
        return data;
    }
}
