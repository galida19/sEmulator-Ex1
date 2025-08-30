package logic.variable;

public interface Variable {
    VariableType getVariableType();
    String getRepresentation();
    int getNumber();

    Variable RESULT = new VariableImpl(VariableType.RESULT,0);
}
