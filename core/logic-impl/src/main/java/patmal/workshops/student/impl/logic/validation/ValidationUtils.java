package patmal.workshops.student.impl.logic.validation;

import org.apache.commons.validator.routines.EmailValidator;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class ValidationUtils {

    private static final Logger LOG = LogManager.getLogger(ValidationUtils.class);
    private static final EmailValidator EMAIL_VALIDATOR = EmailValidator.getInstance();

    private ValidationUtils() {
        // Private constructor to prevent instantiation
    }

    // Logs a rejected operation at warn level and returns the exception to throw.
    public static IllegalArgumentException reject(String message) {
        LOG.warn("Rejected: {}", message);
        return new IllegalArgumentException(message);
    }

    // Validates the email format and throws an exception if invalid.
    public static void validateEmail(String email) {
        if (!EMAIL_VALIDATOR.isValid(email)) {
            throw reject("Invalid e-mail address: " + email);
        }
    }

}
