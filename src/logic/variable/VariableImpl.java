package logic.variable;

public class VariableImpl implements Variable {

    private final VariableType type;
    public final int number;

    public VariableImpl(VariableType type, int number) {
        this.type = type;
        this.number = number;
    }

    @Override
    public VariableType getVariableType() {
        return type;
    }

    @Override
    public int getNumber() {
        return number;
    }

    @Override
    public String getRepresentation() {
        return type.getVariable(number);
    }
}
