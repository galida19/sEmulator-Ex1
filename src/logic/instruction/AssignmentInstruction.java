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

public class AssignmentInstruction extends AbstractInstruction implements SyntheticInstruction{

    private final Variable target;

    public AssignmentInstruction(Variable variable ,long instructionNumber,Variable target,Instruction parent) {
        super(InstructionData.ASSIGNMENT,variable,instructionNumber,2,InstructionType.SYNTHETIC,parent);
        this.target = target;
    }

    public AssignmentInstruction(Variable variable, Label label, long instructionNumber,Variable target,Instruction parent) {
        super(InstructionData.ASSIGNMENT, variable,label,instructionNumber,2,InstructionType.SYNTHETIC,parent);
        this.target = target;
    }

    @Override
    public Label execute(ExecutionContext context) {
        long assignedValue = context.getVariableValue(target);
        context.updateVariable(getVariable(), assignedValue);
        return FixedLabel.EMPTY;
    }

    @Override
    public List<Variable> getVariables()
    {
        List<Variable> variables = new ArrayList<>();
        variables.add(getVariable());
        variables.add(target);
        return variables;
    }

    @Override
    public String getInstructionDescription(){

        return (getVariable().getRepresentation() + " <- " + target.getRepresentation());
    }

    @Override
    public List<Instruction> expand(Set<Integer> zUsedNumbers, Set<Integer> usedLabelsNumbers,long updateInstructionNumber) {
        List<Instruction> instructions = new ArrayList<>();
        Label newLabel1, newLabel2, newLabel3;
        Variable variable = getVariable();
        Variable newVariableZ;
        Instruction expansionInstruction;
        Label label = getLabel();
        int freeLabelNumber, freeZNumber;

        expansionInstruction = new ZeroVariableInstruction(variable, label, updateInstructionNumber,this);//v<-0
        instructions.add(expansionInstruction);
        updateInstructionNumber++;

        freeLabelNumber = findFreeLabelNumber(usedLabelsNumbers);
        newLabel1 = new LabelImpl(freeLabelNumber);//L1
        usedLabelsNumbers.add(freeLabelNumber);

        expansionInstruction = new JumpNotZeroInstruction(target, updateInstructionNumber, newLabel1,this);//if V'!=0 goto L1
        instructions.add(expansionInstruction);
        updateInstructionNumber++;

        freeLabelNumber = findFreeLabelNumber(usedLabelsNumbers);
        newLabel3 = new LabelImpl(freeLabelNumber);//L3
        usedLabelsNumbers.add(freeLabelNumber);

        expansionInstruction = new GotoLabelInstruction(null, updateInstructionNumber, newLabel3,this);//goto L3
        instructions.add(expansionInstruction);
        updateInstructionNumber++;

        expansionInstruction = new DecreaseInstruction(target, newLabel1, updateInstructionNumber,this);//L1 v'<-v'-1
        instructions.add(expansionInstruction);
        updateInstructionNumber++;

        freeZNumber = findFreeZNumber(zUsedNumbers);
        newVariableZ = new VariableImpl(VariableType.WORK, freeZNumber);//z1
        zUsedNumbers.add(freeZNumber);

        expansionInstruction = new IncreaseInstruction(newVariableZ, updateInstructionNumber,this);//z1<-z1+1
        instructions.add(expansionInstruction);
        updateInstructionNumber++;

        expansionInstruction = new JumpNotZeroInstruction(target, updateInstructionNumber, newLabel1,this);//if v'!=0 goto l1
        instructions.add(expansionInstruction);
        updateInstructionNumber++;

        freeLabelNumber = findFreeLabelNumber(usedLabelsNumbers);
        newLabel2 = new LabelImpl(freeLabelNumber);//L2
        usedLabelsNumbers.add(freeLabelNumber);

        expansionInstruction = new DecreaseInstruction(newVariableZ, newLabel2, updateInstructionNumber,this);//L2 z1<-z1-1
        instructions.add(expansionInstruction);
        updateInstructionNumber++;

        expansionInstruction = new IncreaseInstruction(variable, updateInstructionNumber,this);//v<-v+1
        instructions.add(expansionInstruction);
        updateInstructionNumber++;

        expansionInstruction = new IncreaseInstruction(target, updateInstructionNumber,this);//v'<-v"+1
        instructions.add(expansionInstruction);
        updateInstructionNumber++;

        expansionInstruction = new JumpNotZeroInstruction(newVariableZ, updateInstructionNumber, newLabel2,this);//if z1!=0 goto l2
        instructions.add(expansionInstruction);
        updateInstructionNumber++;

        expansionInstruction = new NeutralInstruction(variable, newLabel3, updateInstructionNumber,this);
        instructions.add(expansionInstruction);
        updateInstructionNumber++;

        return instructions;
    }
}
