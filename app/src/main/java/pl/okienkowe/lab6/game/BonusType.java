package pl.okienkowe.lab6.game;

public enum BonusType {
    CAPACITOR('c', "Kondensator"),
    HEATSINK('R', "Radiator"),
    THERMAL_PASTE('P', "Pasta termoprzewodząca");

    private final char symbol;
    private final String label;

    BonusType(char symbol, String label) {
        this.symbol = symbol;
        this.label = label;
    }

    public char getSymbol() {
        return symbol;
    }

    public String getLabel() {
        return label;
    }

    public static BonusType fromSymbol(char symbol) {
        for (BonusType type : values()) {
            if (type.symbol == symbol) {
                return type;
            }
        }
        return null;
    }
}
