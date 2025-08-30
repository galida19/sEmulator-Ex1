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

public class JumpEqualVariableInstruction extends AbstractInstruction implements SyntheticInstruction, JumpInstruction{

    private final Label JEVariableLabel;
    private final Variable targetVariable;

    public JumpEqualVariableInstruction(Variable variable,long instructionNumber,Label JEVariableLabel,Variable targetVariable,Instruction parent) {
        super(InstructionData.JUMP_EQUAL_VARIABLE,variable,instructionNumber,3,InstructionType.SYNTHETIC,parent);
        this.JEVariableLabel = JEVariableLabel;
        this.targetVariable = targetVariable;
    }

    public JumpEqualVariableInstruction(Variable variable,Label label,long instructionNumber,Label JEVariableLabel,Variable targetVariable,Instruction parent) {
        super(InstructionData.JUMP_EQUAL_VARIABLE, variable,label, instructionNumber,3,InstructionType.SYNTHETIC,parent);
        this.JEVariableLabel = JEVariableLabel;
        this.targetVariable = targetVariable;
    }

    @Override
    public Label execute(ExecutionContext context) {
        long variableValue = context.getVariableValue(getVariable());
        long targetValue = context.getVariableValue(targetVariable);
        if(variableValue == targetValue)
            return JEVariableLabel;
        else return FixedLabel.EMPTY;
    }

    @Override
    public List<Instruction> expand(Set<Integer> zUsedNumbers, Set<Integer> usedLabelsNumbers,long instructionNumber) {
        Variable variable = this.getVariable();
        List<Instruction> instructions = new ArrayList<>();
        Instruction expansionInstruction;
        Label newFreeLabel1,newFreeLabel2,newFreeLabel3;
        int freeLabelNumber, freeZNumber1, freeZNumber2;
        Variable newFreeVariable1, newFreeVariable2;

        freeZNumber1 = findFreeZNumber(zUsedNumbers);
        newFreeVariable1 = new VariableImpl(VariableType.WORK,freeZNumber1);//z1
        zUsedNumbers.add(freeZNumber1);

        expansionInstruction = new AssignmentInstruction(newFreeVariable1,this.getLabel(), instructionNumber, this.getVariable(),this);//z1<-V
        instructions.add(expansionInstruction);
        instructionNumber++;

        freeZNumber2 = findFreeZNumber(zUsedNumbers);
        newFreeVariable2 = new VariableImpl(VariableType.WORK,freeZNumber2);//z2
        zUsedNumbers.add(freeZNumber2);

        expansionInstruction = new AssignmentInstruction(newFreeVariable2, instructionNumber, targetVariable,this);//z1<-V'
        instructions.add(expansionInstruction);
        instructionNumber++;

        freeLabelNumber = findFreeLabelNumber(usedLabelsNumbers);
        newFreeLabel2 = new LabelImpl(freeLabelNumber);//L2
        usedLabelsNumbers.add(freeLabelNumber);

        freeLabelNumber = findFreeLabelNumber(usedLabelsNumbers);
        newFreeLabel3  = new LabelImpl(freeLabelNumber);//L3
        usedLabelsNumbers.add(freeLabelNumber);

        expansionInstruction = new JumpZeroInstruction(newFreeVariable1,newFreeLabel2,instructionNumber,newFreeLabel3,this);//L2 IF z1=0 GOTO L3
        instructions.add(expansionInstruction);
        instructionNumber++;

        freeLabelNumber = findFreeLabelNumber(usedLabelsNumbers);
        newFreeLabel1 = new LabelImpl(freeLabelNumber);//L1
        usedLabelsNumbers.add(freeLabelNumber);

        expansionInstruction = new JumpZeroInstruction(newFreeVariable2,instructionNumber,newFreeLabel1,this);//IF z2=0 GOTO L1
        instructions.add(expansionInstruction);
        instructionNumber++;

        expansionInstruction = new DecreaseInstruction(newFreeVariable1,instructionNumber,this);//z1<-z1-1
        instructions.add(expansionInstruction);
        instructionNumber++;

        expansionInstruction = new DecreaseInstruction(newFreeVariable2,instructionNumber,this);//z2<-z2-1
        instructions.add(expansionInstruction);
        instructionNumber++;

        expansionInstruction = new GotoLabelInstruction(null,instructionNumber,newFreeLabel2,this);
        instructions.add(expansionInstruction);
        instructionNumber++;

        expansionInstruction = new JumpZeroInstruction(newFreeVariable2,newFreeLabel3,instructionNumber,this.JEVariableLabel,this);//L3 IF z2=0 GOTO L
        instructions.add(expansionInstruction);
        instructionNumber++;

        expansionInstruction = new NeutralInstruction(Variable.RESULT,newFreeLabel1,instructionNumber,this);//L1 y<-y
        instructions.add(expansionInstruction);
        instructionNumber++;

        return instructions;
    }

    @Override
    public List<Variable> getVariables()
    {
        List<Variable> variables = new ArrayList<>();
        variables.add(getVariable());
        variables.add(targetVariable);
        return variables;
    }

    @Override
    public List<Label> getLabels()
    {
        List<Label> labels = new ArrayList<>();
        labels.add(getLabel());
        labels.add(JEVariableLabel);
        return labels;
    }

    @Override
    public String getInstructionDescription() {

        return ("IF " + getVariable().getRepresentation() + " = " + targetVariable.getRepresentation() + " GOTO " + JEVariableLabel.getLabelName());
    }

    @Override
    public Label getTargetLabel(){
        return JEVariableLabel;
    }
}
