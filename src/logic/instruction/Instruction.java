package logic.instruction;

import logic.execution.ExecutionContext;
import logic.label.Label;
import logic.variable.Variable;
import java.util.List;

public interface Instruction {

    String getName();
    Label execute(ExecutionContext context);
    int cycles();
    Label getLabel();
    Variable getVariable();
    List<Variable> getVariables();
    List<Label> getLabels();
    long getInstructionNumber();
    InstructionType getInstructionType();
    String getInstructionDescription();
    int getDegreeOfExpansion();
    Instruction getParent();
}
