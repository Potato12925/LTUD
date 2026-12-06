package com.example.ltud.feature.auth;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.ltud.feature.auth.InstitutionDomainPolicy.EligibilityResult;
import com.example.ltud.feature.auth.InstitutionDomainPolicy.GoogleIdentityClaims;

import org.junit.Test;

import java.util.Collections;

public class InstitutionDomainPolicyTest {

    @Test
    public void validateEligibility_acceptsVerifiedWorkspaceEduDomains() {
        InstitutionDomainPolicy policy = new InstitutionDomainPolicy();

        assertEquals(EligibilityResult.ELIGIBLE, policy.validateEligibility(
                new GoogleIdentityClaims("sub-1", "tri@hust.edu.vn", true, "hust.edu.vn", "Tri")));
        assertEquals(EligibilityResult.ELIGIBLE, policy.validateEligibility(
                new GoogleIdentityClaims("sub-2", "alice@stanford.edu", true, "stanford.edu", "Alice")));
        assertEquals(EligibilityResult.ELIGIBLE, policy.validateEligibility(
                new GoogleIdentityClaims("sub-3", "bob@ox.ac.uk", true, "ox.ac.uk", "Bob")));
    }

    @Test
    public void validateEligibility_supportsNonEduConfiguredWorkspaceDomains() {
        InstitutionDomainPolicy customPolicy = new InstitutionDomainPolicy()
                .withAdditionalDomains(Collections.singleton("polytechnic.example.org"));

        assertTrue(customPolicy.isDomainAllowed("polytechnic.example.org"));
        assertEquals(EligibilityResult.ELIGIBLE, customPolicy.validateEligibility(
                new GoogleIdentityClaims("sub-4", "stu@polytechnic.example.org", true,
                        "polytechnic.example.org", "Student")));
    }

    @Test
    public void validateEligibility_rejectsUnverifiedMissingHdAndPersonalGmail() {
        InstitutionDomainPolicy policy = new InstitutionDomainPolicy();

        assertEquals(EligibilityResult.UNVERIFIED_EMAIL, policy.validateEligibility(
                new GoogleIdentityClaims("sub-5", "tri@hust.edu.vn", false, "hust.edu.vn", "Tri")));

        // Client-side .edu email without a trusted Google Workspace hostedDomain (hd) claim.
        assertEquals(EligibilityResult.MISSING_TRUSTED_HOSTED_DOMAIN, policy.validateEligibility(
                new GoogleIdentityClaims("sub-6", "tri@hust.edu.vn", true, null, "Tri")));

        // Mismatched hd vs email domain.
        assertEquals(EligibilityResult.MISSING_TRUSTED_HOSTED_DOMAIN, policy.validateEligibility(
                new GoogleIdentityClaims("sub-7", "tri@gmail.com", true, "hust.edu.vn", "Tri")));

        // Consumer or non-allowlisted Workspace domain.
        assertFalse(policy.isDomainAllowed("gmail.com"));
        assertEquals(EligibilityResult.UNSUPPORTED_INSTITUTION_DOMAIN, policy.validateEligibility(
                new GoogleIdentityClaims("sub-8", "user@company.com", true, "company.com", "User")));
    }
}
