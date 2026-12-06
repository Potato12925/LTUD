package com.example.ltud.feature.auth;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * Configurable institution-domain policy for Google Workspace educational accounts.
 * <p>
 * Does not assume all educational institutions use a {@code .edu} suffix and validates
 * eligibility from trusted identity claims ({@code email_verified} + {@code hd} hosted domain)
 * rather than relying solely on client-side email text.
 */
public final class InstitutionDomainPolicy {

    public enum EligibilityResult {
        ELIGIBLE,
        UNVERIFIED_EMAIL,
        MISSING_TRUSTED_HOSTED_DOMAIN,
        UNSUPPORTED_INSTITUTION_DOMAIN
    }

    public static final class GoogleIdentityClaims {
        @NonNull
        public final String subject;
        @NonNull
        public final String email;
        public final boolean emailVerified;
        @Nullable
        public final String hostedDomain;
        @Nullable
        public final String displayName;

        public GoogleIdentityClaims(
                @NonNull String subject,
                @NonNull String email,
                boolean emailVerified,
                @Nullable String hostedDomain,
                @Nullable String displayName
        ) {
            this.subject = subject;
            this.email = email;
            this.emailVerified = emailVerified;
            this.hostedDomain = hostedDomain;
            this.displayName = displayName;
        }
    }

    private static final Set<String> DEFAULT_SUFFIXES = Collections.unmodifiableSet(new HashSet<>(
            Arrays.asList(".edu", ".edu.vn", ".ac.uk", ".ac.jp", ".edu.au", ".edu.sg")
    ));

    private static final Set<String> DEFAULT_EXPLICIT_DOMAINS = Collections.unmodifiableSet(new HashSet<>(
            Arrays.asList(
                    "university.edu.vn",
                    "hust.edu.vn",
                    "vnu.edu.vn",
                    "fpt.edu.vn",
                    "uit.edu.vn",
                    "soict.hust.edu.vn"
            )
    ));

    private final Set<String> allowedSuffixes;
    private final Set<String> allowedExplicitDomains;

    public InstitutionDomainPolicy() {
        this(DEFAULT_SUFFIXES, DEFAULT_EXPLICIT_DOMAINS);
    }

    public InstitutionDomainPolicy(
            @NonNull Set<String> allowedSuffixes,
            @NonNull Set<String> allowedExplicitDomains
    ) {
        this.allowedSuffixes = normalizeSet(allowedSuffixes);
        this.allowedExplicitDomains = normalizeSet(allowedExplicitDomains);
    }

    @NonNull
    public InstitutionDomainPolicy withAdditionalDomains(@NonNull Set<String> extraDomains) {
        Set<String> merged = new HashSet<>(allowedExplicitDomains);
        merged.addAll(normalizeSet(extraDomains));
        return new InstitutionDomainPolicy(allowedSuffixes, merged);
    }

    @NonNull
    public EligibilityResult validateEligibility(@NonNull GoogleIdentityClaims claims) {
        if (!claims.emailVerified || claims.subject.trim().isEmpty() || claims.email.trim().isEmpty()) {
            return EligibilityResult.UNVERIFIED_EMAIL;
        }
        String emailDomain = extractDomain(claims.email);
        if (emailDomain == null) {
            return EligibilityResult.UNVERIFIED_EMAIL;
        }
        if (claims.hostedDomain == null || claims.hostedDomain.trim().isEmpty()) {
            return EligibilityResult.MISSING_TRUSTED_HOSTED_DOMAIN;
        }
        String hd = claims.hostedDomain.trim().toLowerCase(Locale.ROOT);
        if (!hd.equals(emailDomain)) {
            return EligibilityResult.MISSING_TRUSTED_HOSTED_DOMAIN;
        }
        if (!isDomainAllowed(hd)) {
            return EligibilityResult.UNSUPPORTED_INSTITUTION_DOMAIN;
        }
        return EligibilityResult.ELIGIBLE;
    }

    public boolean isDomainAllowed(@Nullable String domain) {
        if (domain == null) {
            return false;
        }
        String normalized = domain.trim().toLowerCase(Locale.ROOT);
        if (normalized.isEmpty()) {
            return false;
        }
        if (allowedExplicitDomains.contains(normalized)) {
            return true;
        }
        for (String suffix : allowedSuffixes) {
            if (normalized.endsWith(suffix) && normalized.length() > suffix.length()) {
                return true;
            }
        }
        return false;
    }

    @Nullable
    static String extractDomain(@Nullable String email) {
        if (email == null) {
            return null;
        }
        String trimmed = email.trim().toLowerCase(Locale.ROOT);
        int at = trimmed.lastIndexOf('@');
        if (at <= 0 || at >= trimmed.length() - 1) {
            return null;
        }
        return trimmed.substring(at + 1);
    }

    @NonNull
    private static Set<String> normalizeSet(@NonNull Set<String> raw) {
        Set<String> out = new HashSet<>();
        for (String item : raw) {
            if (item != null && !item.trim().isEmpty()) {
                out.add(item.trim().toLowerCase(Locale.ROOT));
            }
        }
        return Collections.unmodifiableSet(out);
    }
}
