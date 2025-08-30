package logic.instruction;

import logic.execution.ExecutionContext;
import logic.label.FixedLabel;
import logic.label.Label;
import logic.label.LabelImpl;
import logic.variable.Variable;
import logic.variable.VariableImpl;
import logic.variable.VariableType;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static logic.expansionContext.ExpansionContext.findFreeLabelNumber;
import static logic.expansionContext.ExpansionContext.findFreeZNumber;

public class JumpEqualConstantInstruction extends AbstractInstruction implements SyntheticInstruction ,JumpInstruction{

    private final long constantValue;
    private final Label JEConstantLabel;

    public JumpEqualConstantInstruction(Variable variable,long instructionNumber,long constantValue,Label JEConstantLabel,Instruction parent) {
        super(InstructionData.JUMP_EQUAL_CONSTANT,variable,instructionNumber,3,InstructionType.SYNTHETIC,parent);
        this.constantValue = constantValue;
        this.JEConstantLabel = JEConstantLabel;
    }

    public JumpEqualConstantInstruction(Variable variable,Label label,long instructionNumber,long constantValue,Label JEConstantLabel,Instruction parent) {
        super(InstructionData.JUMP_EQUAL_CONSTANT, variable,label,instructionNumber,3,InstructionType.SYNTHETIC,parent);
        this.constantValue = constantValue;
        this.JEConstantLabel = JEConstantLabel;
    }

    @Override
    public List<Instruction> expand(Set<Integer> zUsedNumbers, Set<Integer> usedLabelsNumbers,long instructionNumber) {
        Variable variable = this.getVariable();
        List<Instruction> instructions = new ArrayList<>();
        Instruction expansionInstruction;
        Label newFreeLabel, label = JEConstantLabel;
        int freeLabelNumber, freeZNumber;
        Variable newFreeVariable;
        long k = this.constantValue;

        freeZNumber = findFreeZNumber(zUsedNumbers);
        zUsedNumbers.add(freeZNumber);
        newFreeVariable = new VariableImpl(VariableType.WORK,freeZNumber);//z1

        expansionInstruction = new AssignmentInstruction(newFreeVariable,this.getLabel(),instructionNumber,variable,this);//z1<-V
        instructions.add(expansionInstruction);
        instructionNumber++;

        freeLabelNumber = findFreeLabelNumber(usedLabelsNumbers);
        newFreeLabel = new LabelImpl(freeLabelNumber);//L1
        usedLabelsNumbers.add(freeLabelNumber);

        for(int i = 0; i < k; i++)
        {
            expansionInstruction = new JumpZeroInstruction(newFreeVariable,instructionNumber,newFreeLabel,this);//IF z1=0 GOTO L1
            instructions.add(expansionInstruction);
            instructionNumber++;

            expansionInstruction = new DecreaseInstruction(newFreeVariable, instructionNumber,this);//z1<-z1-1
            instructions.add(expansionInstruction);
            instructionNumber++;
        }

        expansionInstruction = new JumpNotZeroInstruction(newFreeVariable,instructionNumber,newFreeLabel,this);
        instructions.add(expansionInstruction);
        instructionNumber++;

        expansionInstruction= new GotoLabelInstruction(null,instructionNumber,label,this);
        instructions.add(expansionInstruction);
        instructionNumber++;

        expansionInstruction = new NeutralInstruction(Variable.RESULT, newFreeLabel,instructionNumber,this);
        instructions.add(expansionInstruction);
        instructionNumber++;

        return instructions;
    }


    @Override
    public Label execute(ExecutionContext context) {
        long variableValue = context.getVariableValue(getVariable());
        if(variableValue == constantValue)
            return JEConstantLabel;
        else return FixedLabel.EMPTY;
    }

    @Override
    public List<Label> getLabels()
    {
        List<Label> labels = new ArrayList<>();
        labels.add(getLabel());
        labels.add(JEConstantLabel);
        return labels;
    }

    @Override
    public String getInstructionDescription(){

        return ("IF " + getVariable().getRepresentation() + " = " + constantValue + "GOTO " + JEConstantLabel.getLabelName());
    }

    @Override
    public Label getTargetLabel(){
        return JEConstantLabel;
    }
}
