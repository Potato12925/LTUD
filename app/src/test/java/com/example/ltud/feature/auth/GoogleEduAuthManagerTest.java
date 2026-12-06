package com.example.ltud.feature.auth;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.ltud.R;
import com.example.ltud.feature.auth.GoogleEduAuthManager.AuthCallback;
import com.example.ltud.feature.auth.InstitutionDomainPolicy.GoogleIdentityClaims;

import org.junit.Test;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public class GoogleEduAuthManagerTest {

    @Test
    public void startSignIn_reportsBackendUnavailableUntilServerConfigured() {
        GoogleEduAuthManager manager = new GoogleEduAuthManager();
        AtomicBoolean unavailableCalled = new AtomicBoolean(false);
        AtomicBoolean eligibleCalled = new AtomicBoolean(false);

        manager.startSignIn(new AuthCallback() {
            @Override
            public void onEligible(GoogleIdentityClaims claims) {
                eligibleCalled.set(true);
            }

            @Override
            public void onRejected(int errorMessageRes) {
            }

            @Override
            public void onBackendUnavailable() {
                unavailableCalled.set(true);
            }
        });

        assertTrue(unavailableCalled.get());
        assertFalse(eligibleCalled.get());
    }

    @Test
    public void verifyClaims_routesEligibleAndRejectedOutcomesAccurately() {
        GoogleEduAuthManager manager = new GoogleEduAuthManager();

        AtomicBoolean eligibleCalled = new AtomicBoolean(false);
        manager.verifyClaims(
                new GoogleIdentityClaims("sub-1", "tri@hust.edu.vn", true, "hust.edu.vn", "Tri"),
                new AuthCallback() {
                    @Override
                    public void onEligible(GoogleIdentityClaims claims) {
                        eligibleCalled.set(true);
                    }

                    @Override
                    public void onRejected(int errorMessageRes) {
                    }

                    @Override
                    public void onBackendUnavailable() {
                    }
                });
        assertTrue(eligibleCalled.get());

        AtomicInteger rejectedRes = new AtomicInteger(0);
        manager.verifyClaims(
                new GoogleIdentityClaims("sub-2", "user@gmail.com", true, null, "User"),
                new AuthCallback() {
                    @Override
                    public void onEligible(GoogleIdentityClaims claims) {
                    }

                    @Override
                    public void onRejected(int errorMessageRes) {
                        rejectedRes.set(errorMessageRes);
                    }

                    @Override
                    public void onBackendUnavailable() {
                    }
                });
        assertEquals(R.string.auth_google_edu_unverified, rejectedRes.get());

        AtomicInteger invalidDomainRes = new AtomicInteger(0);
        manager.verifyClaims(
                new GoogleIdentityClaims("sub-3", "user@company.com", true, "company.com", "User"),
                new AuthCallback() {
                    @Override
                    public void onEligible(GoogleIdentityClaims claims) {
                    }

                    @Override
                    public void onRejected(int errorMessageRes) {
                        invalidDomainRes.set(errorMessageRes);
                    }

                    @Override
                    public void onBackendUnavailable() {
                    }
                });
        assertEquals(R.string.auth_google_edu_invalid_domain, invalidDomainRes.get());
    }
}
