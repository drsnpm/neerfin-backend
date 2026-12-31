
package com.neerfin.backend.customer.validation;

import java.util.regex.Pattern;

public final class IndianMobileNumber {

    private static final Pattern MOBILE_PATTERN =
            Pattern.compile("^(?:\\+91)?[6-9]\\d{9}$");

    private IndianMobileNumber() {
    }

    public static String normalize(String mobileNumber) {

        if (mobileNumber == null || mobileNumber.isBlank()) {
            throw new IllegalArgumentException(
                    "Mobile number is required."
            );
        }

        String value = mobileNumber.trim();

        if (!MOBILE_PATTERN.matcher(value).matches()) {
            throw new IllegalArgumentException(
                    "Enter a valid Indian mobile number."
            );
        }

        // Remove +91 if supplied.
        String tenDigitNumber = value.startsWith("+91")
                ? value.substring(3)
                : value;

        // Always return canonical database format.
        return "+91" + tenDigitNumber;
    }

    public static boolean isValid(String mobileNumber) {

        return mobileNumber != null
                && MOBILE_PATTERN.matcher(
                mobileNumber.trim()
        ).matches();
    }
}
