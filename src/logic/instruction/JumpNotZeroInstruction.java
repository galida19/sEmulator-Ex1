package logic.instruction;

import logic.execution.ExecutionContext;
import logic.label.FixedLabel;
import logic.label.Label;
import logic.variable.Variable;

import java.util.ArrayList;
import java.util.List;

public class JumpNotZeroInstruction extends AbstractInstruction implements BasicInstruction,JumpInstruction{

    private final Label jnzLabel;

    public JumpNotZeroInstruction(Variable variable,long instructionNumber,Label jnzLabel,Instruction parent) {
        super(InstructionData.JUMP_NOT_ZERO,variable,instructionNumber,0,InstructionType.BASIC,parent);
        this.jnzLabel = jnzLabel;
    }

    public JumpNotZeroInstruction(Variable variable,Label label,long instructionNumber,Label jnzLabel,Instruction parent) {
        super(InstructionData.JUMP_NOT_ZERO, variable,label,instructionNumber,0,InstructionType.BASIC,parent);
        this.jnzLabel = jnzLabel;
    }

    @Override
    public Instruction copyWithNumber(long newNumber) {
        return new JumpNotZeroInstruction(getVariable(),getLabel(), newNumber,this.jnzLabel,this.getParent());
    }

    @Override
    public Label execute(ExecutionContext context) {
        long variableValue = context.getVariableValue(getVariable());
        if(variableValue != 0)
            return jnzLabel;
        else return FixedLabel.EMPTY;
    }

    @Override
    public List<Label> getLabels()
    {
        List<Label> labels = new ArrayList<>();
        labels.add(getLabel());
        labels.add(jnzLabel);
        return labels;
    }


    @Override
    public String getInstructionDescription(){

        return ("IF " + getVariable().getRepresentation() + " != 0 " + "GOTO " + jnzLabel.getLabelName());
    }

    @Override
    public Label getTargetLabel(){
        return jnzLabel;
    }
}
