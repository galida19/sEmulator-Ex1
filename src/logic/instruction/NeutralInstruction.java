package logic.instruction;

import logic.execution.ExecutionContext;
import logic.label.FixedLabel;
import logic.label.Label;
import logic.variable.Variable;

public class NeutralInstruction extends AbstractInstruction implements BasicInstruction{

    public NeutralInstruction(Variable variable,long instructionNumber,Instruction parent) {
        super(InstructionData.NEUTRAL,variable,instructionNumber,0,InstructionType.BASIC,parent);
    }

    public NeutralInstruction(Variable variable, Label label,long instructionNumber,Instruction parent) {
        super(InstructionData.NEUTRAL, variable,label,instructionNumber,0,InstructionType.BASIC,parent);
    }

    @Override
    public Instruction copyWithNumber(long newNumber) {
        return new NeutralInstruction(getVariable(),getLabel(), newNumber,this.getParent());
    }

    @Override
    public Label execute(ExecutionContext context) {
         return FixedLabel.EMPTY;
    }

    @Override
    public String getInstructionDescription(){
        return (getVariable().getRepresentation() + " <- " + getVariable().getRepresentation());
    }
}
