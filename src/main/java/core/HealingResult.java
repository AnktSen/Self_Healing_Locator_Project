package core;

public class HealingResult {

    private final boolean healed;
    private final String healedLocator;
    private final String strategy;
    private final String originalLocator;
    private final String engine;

    public HealingResult(boolean healed, String healedLocator,
                         String strategy, String originalLocator, String engine) {
        this.healed = healed;
        this.healedLocator = healedLocator;
        this.strategy = strategy;
        this.originalLocator = originalLocator;
        this.engine = engine;
    }

    public boolean isHealed() { return healed; }
    public String getHealedLocator() { return healedLocator; }
    public String getStrategy() { return strategy; }
    public String getOriginalLocator() { return originalLocator; }
    public String getEngine() { return engine; }
}