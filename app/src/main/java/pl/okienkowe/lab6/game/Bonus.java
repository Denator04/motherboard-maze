package pl.okienkowe.lab6.game;

public class Bonus extends Circle {
    private final BonusType type;
    private boolean collected;

    public Bonus(BonusType type, float x, float y) {
        super(x, y, GameRules.BONUS_RADIUS);
        this.type = type;
    }

    public BonusType getType() {
        return type;
    }

    public boolean isCollected() {
        return collected;
    }

    public void collect() {
        collected = true;
    }

    public Bonus copy() {
        return new Bonus(type, x, y);
    }
}
