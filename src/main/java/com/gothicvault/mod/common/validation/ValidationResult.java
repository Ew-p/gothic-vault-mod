package com.gothicvault.mod.common.validation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Result of a validation operation.
 * Contains errors (blocking issues) and warnings (non-blocking issues).
 */
public class ValidationResult {
    private final List<String> errors;
    private final List<String> warnings;
    
    /**
     * Creates a new ValidationResult with no errors or warnings.
     */
    public ValidationResult() {
        this.errors = new ArrayList<>();
        this.warnings = new ArrayList<>();
    }
    
    /**
     * Adds an error message.
     * Errors indicate blocking issues that prevent operation.
     * @param error Error message
     */
    public void addError(String error) {
        this.errors.add(error);
    }
    
    /**
     * Adds a warning message.
     * Warnings indicate non-blocking issues that should be reviewed.
     * @param warning Warning message
     */
    public void addWarning(String warning) {
        this.warnings.add(warning);
    }
    
    /**
     * Checks if the validation passed (no errors).
     * @return true if there are no errors, false otherwise
     */
    public boolean isValid() {
        return errors.isEmpty();
    }
    
    /**
     * Gets all error messages.
     * @return Unmodifiable list of error messages
     */
    public List<String> getErrors() {
        return Collections.unmodifiableList(errors);
    }
    
    /**
     * Gets all warning messages.
     * @return Unmodifiable list of warning messages
     */
    public List<String> getWarnings() {
        return Collections.unmodifiableList(warnings);
    }
    
    /**
     * Checks if there are any warnings.
     * @return true if there are warnings
     */
    public boolean hasWarnings() {
        return !warnings.isEmpty();
    }
    
    /**
     * Gets a formatted string with all errors and warnings.
     * @return Formatted validation message
     */
    public String getFormattedMessage() {
        StringBuilder sb = new StringBuilder();
        
        if (!errors.isEmpty()) {
            sb.append("Errors:\n");
            for (String error : errors) {
                sb.append("  - ").append(error).append("\n");
            }
        }
        
        if (!warnings.isEmpty()) {
            if (sb.length() > 0) {
                sb.append("\n");
            }
            sb.append("Warnings:\n");
            for (String warning : warnings) {
                sb.append("  - ").append(warning).append("\n");
            }
        }
        
        return sb.toString();
    }
    
    /**
     * Creates a successful validation result (no errors or warnings).
     * @return ValidationResult with no issues
     */
    public static ValidationResult success() {
        return new ValidationResult();
    }
    
    /**
     * Creates a failed validation result with a single error.
     * @param error Error message
     * @return ValidationResult with the error
     */
    public static ValidationResult failure(String error) {
        ValidationResult result = new ValidationResult();
        result.addError(error);
        return result;
    }
}
