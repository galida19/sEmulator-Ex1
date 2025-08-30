package logic.instruction;

import logic.execution.ExecutionContext;
import logic.label.FixedLabel;
import logic.label.Label;
import logic.variable.Variable;

public class IncreaseInstruction extends AbstractInstruction implements BasicInstruction{

    public IncreaseInstruction(Variable variable,long instructionNumber,Instruction parent) {
        super(InstructionData.INCREASE, variable,instructionNumber,0,InstructionType.BASIC,parent);
    }

    public IncreaseInstruction(Variable variable,Label label,long instructionNumber,Instruction parent) {
        super(InstructionData.INCREASE,variable, label,instructionNumber,0,InstructionType.BASIC,parent);
    }

    @Override
    public Instruction copyWithNumber(long newNumber) {
        return new IncreaseInstruction (getVariable(),getLabel(), newNumber,this.getParent());
    }

    @Override
    public Label execute(ExecutionContext context) {
        long variableValue = context.getVariableValue(getVariable());
        variableValue = variableValue + 1;
        context.updateVariable(getVariable(),variableValue);
        return FixedLabel.EMPTY;
    }

    @Override
    public String getInstructionDescription(){

        return (getVariable().getRepresentation() + " <- " + getVariable().getRepresentation() + " + 1");
    }
}
