package logic.instruction;

public enum InstructionType {

    BASIC('B'),
    SYNTHETIC('S');

    private final char type;

    InstructionType(char letter) { this.type = letter; }

    public char getType() {
        return type;
    }
}
