package logic.instruction;

import logic.execution.ExecutionContext;
import logic.label.FixedLabel;
import logic.label.Label;
import logic.label.LabelImpl;
import logic.variable.Variable;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static logic.expansionContext.ExpansionContext.findFreeLabelNumber;

public class ZeroVariableInstruction extends AbstractInstruction implements SyntheticInstruction{

    public ZeroVariableInstruction(Variable variable,long instructionNumber,Instruction parent) {
        super(InstructionData.ZERO_VARIABLE,variable,instructionNumber,1,InstructionType.SYNTHETIC,parent);
    }

    public ZeroVariableInstruction(Variable variable,Label label,long instructionNumber,Instruction parent) {
        super(InstructionData.ZERO_VARIABLE, variable,label, instructionNumber,1,InstructionType.SYNTHETIC,parent);
    }

    @Override
    public Label execute(ExecutionContext context) {
        context.updateVariable(getVariable(),0);
        return FixedLabel.EMPTY;
    }

    @Override
    public List<Instruction> expand(Set<Integer> zUsedNumbers, Set<Integer> usedLabelsNumbers,long instructionNumber ) {
        Variable variable = this.getVariable();
        List<Instruction> instructions = new ArrayList<>();
        int freeLabelNumber;
        Label freeLabel, currentLabel = this.getLabel();
        Instruction expansionInstruction;

        if(currentLabel != FixedLabel.EMPTY){
            freeLabel =  currentLabel;
        }
        else {
            freeLabelNumber = findFreeLabelNumber(usedLabelsNumbers);
            usedLabelsNumbers.add(freeLabelNumber);
            freeLabel = new LabelImpl(freeLabelNumber);
        }

        expansionInstruction = new DecreaseInstruction(this.getVariable(), freeLabel, instructionNumber, this);
        instructions.add(expansionInstruction);
        instructionNumber++;

        expansionInstruction = new JumpNotZeroInstruction(this.getVariable(),instructionNumber,freeLabel,this);
        instructions.add(expansionInstruction);
        instructionNumber++;

        return instructions;
    }

    @Override
    public String getInstructionDescription(){
        return (getVariable().getRepresentation() + " <- 0");
    }
}
