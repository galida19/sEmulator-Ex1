package logic.instruction;

import logic.label.FixedLabel;
import logic.label.Label;
import logic.variable.Variable;

import java.util.ArrayList;
import java.util.List;

public abstract class AbstractInstruction implements Instruction {

    private final InstructionData instruction;
    private final Label label;
    private final Variable variable;
    private final long instructionNumber;
    private final int degreeOfExpansion;
    private final InstructionType instructionType;
    private final Instruction parent;


    public AbstractInstruction(InstructionData instruction, Variable variable, long instructionNumber, int degreeOfExpansion, InstructionType instructionType, Instruction parent) {
        this(instruction,variable, FixedLabel.EMPTY,instructionNumber,degreeOfExpansion,instructionType,parent);
    }

    public AbstractInstruction(InstructionData instruction, Variable variable, Label label,long instructionNumber, int degreeOfExpansion, InstructionType instructionType, Instruction parent) {
        this.instruction = instruction;
        this.label = label;
        this.variable = variable;
        this.instructionNumber = instructionNumber;
        this.degreeOfExpansion = degreeOfExpansion;
        this.instructionType = instructionType;
        this.parent = parent;
    }

    @Override
    public InstructionType getInstructionType(){
        return instructionType;
    }

    @Override
    public long getInstructionNumber(){
        return instructionNumber;
    }

    @Override
    public String getName () {
        return instruction.getName();
    }

    @Override
    public int cycles() {
        return instruction.getCycles();
    }

    @Override
    public Label getLabel () {
        return label;
    }

    @Override
    public Variable getVariable() {
        return variable;
    }

    @Override
    public List<Variable> getVariables() {
        List<Variable> vars = new ArrayList<>(1);
        if (variable != null) {          // ← הגנה על null
            vars.add(variable);
        }
        return vars;
    }


    @Override
    public List<Label> getLabels()
    {
        List<Label> labels = new ArrayList<>();
        labels.add(label);
        return labels;
    }

    @Override
    public int getDegreeOfExpansion() {
        return degreeOfExpansion;
    }

    @Override
    public Instruction getParent(){
        return parent;
    }
}
