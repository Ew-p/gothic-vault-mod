package com.gothicvault.mod.common.config;

import com.gothicvault.mod.common.validation.ValidationResult;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/**
 * Configuration data model for a Gothic vault.
 * Contains all parameters needed to generate a vault structure.
 */
public class VaultConfiguration {
    // Corner points (A, B, C, D define the quadrilateral base)
    private BlockPos cornerA;
    private BlockPos cornerB;
    private BlockPos cornerC;
    private BlockPos cornerD;
    
    // Height parameters
    private int keystoneHeight;      // Height of the keystone (center top)
    private int perimeterHeight;     // Height of perimeter arcs
    
    // Material configuration
    private Block ribMaterial;       // Material for structural ribs
    private Block webbingMaterial;   // Material for webbing surface
    private int ribThickness;        // Thickness of ribs in blocks
    
    // Generation options
    private boolean generateWebbing; // Whether to generate webbing or ribs only
    
    /**
     * Creates a new VaultConfiguration with default values.
     */
    public VaultConfiguration() {
        this.keystoneHeight = ConfigDefaults.DEFAULT_KEYSTONE_HEIGHT;
        this.perimeterHeight = ConfigDefaults.DEFAULT_PERIMETER_HEIGHT;
        this.ribThickness = ConfigDefaults.DEFAULT_RIB_THICKNESS;
        this.ribMaterial = ConfigDefaults.DEFAULT_RIB_MATERIAL;
        this.webbingMaterial = ConfigDefaults.DEFAULT_WEBBING_MATERIAL;
        this.generateWebbing = ConfigDefaults.DEFAULT_GENERATE_WEBBING;
    }
    
    /**
     * Checks if all required configuration is complete.
     * @return true if all 4 corners are set and all parameters are valid
     */
    public boolean isComplete() {
        return cornerA != null 
            && cornerB != null 
            && cornerC != null 
            && cornerD != null
            && keystoneHeight > 0
            && perimeterHeight > 0
            && ribThickness > 0
            && ribMaterial != null
            && webbingMaterial != null;
    }
    
    /**
     * Validates the configuration and returns detailed validation results.
     * @return ValidationResult containing errors and warnings
     */
    public ValidationResult validate() {
        ValidationResult result = new ValidationResult();
        
        // Check corners are set
        if (cornerA == null || cornerB == null || cornerC == null || cornerD == null) {
            result.addError("All four corners (A, B, C, D) must be set");
        }
        
        // Check height parameters
        if (keystoneHeight <= 0) {
            result.addError("Keystone height must be positive");
        }
        if (perimeterHeight <= 0) {
            result.addError("Perimeter height must be positive");
        }
        if (keystoneHeight <= perimeterHeight) {
            result.addError("Keystone height must be greater than perimeter height");
        }
        
        // Check rib thickness
        if (ribThickness < 1) {
            result.addError("Rib thickness must be at least 1");
        }
        if (ribThickness > 5) {
            result.addWarning("Rib thickness > 5 may result in very thick structures");
        }
        
        // Check materials
        if (ribMaterial == null || ribMaterial == Blocks.AIR) {
            result.addError("Rib material must be a valid solid block");
        }
        if (webbingMaterial == null || webbingMaterial == Blocks.AIR) {
            result.addError("Webbing material must be a valid solid block");
        }
        
        return result;
    }
    
    // Getters and setters
    
    public BlockPos getCornerA() {
        return cornerA;
    }
    
    public void setCornerA(BlockPos cornerA) {
        this.cornerA = cornerA;
    }
    
    public BlockPos getCornerB() {
        return cornerB;
    }
    
    public void setCornerB(BlockPos cornerB) {
        this.cornerB = cornerB;
    }
    
    public BlockPos getCornerC() {
        return cornerC;
    }
    
    public void setCornerC(BlockPos cornerC) {
        this.cornerC = cornerC;
    }
    
    public BlockPos getCornerD() {
        return cornerD;
    }
    
    public void setCornerD(BlockPos cornerD) {
        this.cornerD = cornerD;
    }
    
    public int getKeystoneHeight() {
        return keystoneHeight;
    }
    
    public void setKeystoneHeight(int keystoneHeight) {
        this.keystoneHeight = keystoneHeight;
    }
    
    public int getPerimeterHeight() {
        return perimeterHeight;
    }
    
    public void setPerimeterHeight(int perimeterHeight) {
        this.perimeterHeight = perimeterHeight;
    }
    
    public Block getRibMaterial() {
        return ribMaterial;
    }
    
    public void setRibMaterial(Block ribMaterial) {
        this.ribMaterial = ribMaterial;
    }
    
    public Block getWebbingMaterial() {
        return webbingMaterial;
    }
    
    public void setWebbingMaterial(Block webbingMaterial) {
        this.webbingMaterial = webbingMaterial;
    }
    
    public int getRibThickness() {
        return ribThickness;
    }
    
    public void setRibThickness(int ribThickness) {
        this.ribThickness = ribThickness;
    }
    
    public boolean isGenerateWebbing() {
        return generateWebbing;
    }
    
    public void setGenerateWebbing(boolean generateWebbing) {
        this.generateWebbing = generateWebbing;
    }
    
    /**
     * Gets all four corners as an array.
     * @return Array of [A, B, C, D] corners
     */
    public BlockPos[] getCorners() {
        return new BlockPos[] { cornerA, cornerB, cornerC, cornerD };
    }
}
