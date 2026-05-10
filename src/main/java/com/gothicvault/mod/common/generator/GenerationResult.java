package com.gothicvault.mod.common.generator;

import java.util.Optional;

/**
 * Result of a vault generation operation.
 * Contains success status, statistics, and error information.
 */
public class GenerationResult {
    private final boolean success;
    private final int blocksPlaced;
    private final long durationMs;
    private final Optional<String> errorMessage;
    
    private GenerationResult(boolean success, int blocksPlaced, long durationMs, String errorMessage) {
        this.success = success;
        this.blocksPlaced = blocksPlaced;
        this.durationMs = durationMs;
        this.errorMessage = Optional.ofNullable(errorMessage);
    }
    
    /**
     * Creates a successful generation result.
     * 
     * @param blocksPlaced Number of blocks placed
     * @param durationMs Duration in milliseconds
     * @return GenerationResult
     */
    public static GenerationResult success(int blocksPlaced, long durationMs) {
        return new GenerationResult(true, blocksPlaced, durationMs, null);
    }
    
    /**
     * Creates a failed generation result.
     * 
     * @param errorMessage Error message
     * @return GenerationResult
     */
    public static GenerationResult failure(String errorMessage) {
        return new GenerationResult(false, 0, 0, errorMessage);
    }
    
    public boolean isSuccess() {
        return success;
    }
    
    public int getBlocksPlaced() {
        return blocksPlaced;
    }
    
    public long getDurationMs() {
        return durationMs;
    }
    
    public Optional<String> getErrorMessage() {
        return errorMessage;
    }
    
    /**
     * Gets a formatted message for display to the user.
     * 
     * @return Formatted message
     */
    public String getFormattedMessage() {
        if (success) {
            return String.format("✓ Vault generated successfully! Placed %d blocks in %.2f seconds",
                    blocksPlaced, durationMs / 1000.0);
        } else {
            return "✗ Vault generation failed: " + errorMessage.orElse("Unknown error");
        }
    }
}
