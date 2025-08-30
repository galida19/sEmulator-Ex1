package logic.instruction;

import logic.execution.ExecutionContext;
import logic.label.FixedLabel;
import logic.label.Label;
import logic.variable.Variable;

public class DecreaseInstruction extends AbstractInstruction implements BasicInstruction{

    public DecreaseInstruction(Variable variable,long instructionNumber,Instruction parent) {
        super(InstructionData.DECREASE,variable,instructionNumber,0,InstructionType.BASIC,parent);
    }

    public DecreaseInstruction(Variable variable,Label label,long instructionNumber,Instruction parent) {
        super(InstructionData.DECREASE, variable,label,instructionNumber,0,InstructionType.BASIC,parent);
    }

    @Override
    public Instruction copyWithNumber(long newNumber) {
        return new DecreaseInstruction(getVariable(),getLabel(), newNumber,this.getParent());
    }

    @Override
    public Label execute(ExecutionContext context) {
        long variableValue = context.getVariableValue(getVariable());
        variableValue = variableValue - 1;
        if(variableValue<0){
            variableValue = 0;
        }
        context.updateVariable(getVariable(),variableValue);
        return FixedLabel.EMPTY;
    }

    @Override
    public String getInstructionDescription(){

        return (getVariable().getRepresentation() + " <- " + getVariable().getRepresentation() + " - 1");
    }
}
