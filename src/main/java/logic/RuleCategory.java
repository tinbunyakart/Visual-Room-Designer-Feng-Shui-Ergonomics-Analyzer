package logic;

/**
 * Groups analysis rules so whole families can be switched on or off (for example Feng Shui mode).
 */
public enum RuleCategory {
    /** Basic validity checks such as overlaps and budget. */
    GENERAL,
    /** Comfort and usability checks based on ergonomic standards. */
    ERGONOMICS,
    /** Optional traditional Feng Shui guidelines. */
    FENG_SHUI
}
