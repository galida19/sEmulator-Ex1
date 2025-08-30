package logic.program;

import logic.expansionContext.ExpansionContext;
import logic.instruction.BasicInstruction;
import logic.instruction.JumpInstruction;
import logic.instruction.SyntheticInstruction;
import logic.instruction.Instruction;

import java.util.*;

import logic.label.FixedLabel;
import logic.variable.Variable;
import logic.label.Label;


public class ProgramImpl implements Program {

    private final String name;
    private final List<Instruction> instructions;
    private final List<Label> labels;
    private final List<Variable> variables;

    public ProgramImpl(String name) {
        this.name = name;
        instructions = new ArrayList<>();
        labels = new ArrayList<>();
        variables = new ArrayList<>();
    }

    public void addInstruction(Instruction instruction) {

        instructions.add(instruction);

        List<Label> allLabels;
        allLabels = instruction.getLabels();
        for (Label label : allLabels) {
            labels.add(label);
        }

        List<Variable> allInputs;
        allInputs = instruction.getVariables();
        for (Variable variable : allInputs) {
            variables.add(variable);
        }
    }

    @Override
    public boolean validate() {
        List<Instruction> instructions = getInstructions();
        if (instructions == null) return false;

        Set<String> seen = new HashSet<>();
        for (int i = 0; i < instructions.size(); i++) {
            Label lbl = instructions.get(i).getLabel();
            String name;
            name = lbl.getLabelName();
            if (!name.isEmpty()) {
                seen.add(name);
            }
        }

        for (Instruction instr : instructions) {
            if (instr instanceof JumpInstruction ji) {
                Label targetLbl = ji.getTargetLabel();
                String target = (targetLbl == null) ? "" : targetLbl.getLabelName();
                if (target.isEmpty()) return false;
                if (!seen.contains(target)&& targetLbl != FixedLabel.EXIT) {
                    return false;
                }
            }
        }
        return true;
    }


    public Program expandProgram(Program programToExpand, int degreeToExpand) {
        if (degreeToExpand == 0) {
            return programToExpand;
        }
        Program next = expandOnce(programToExpand);
        return expandProgram(next, degreeToExpand - 1);
    }

    public Program expandOnce(Program programToExpand) {
        Program nextExpandedProgram = new ProgramImpl(programToExpand.getName());

        Set<Integer> zUsedNumbers = ExpansionContext.getUsedNumbersZ(programToExpand.getAllVariables());
        Set<Integer> usedLabelsNumbers = ExpansionContext.getUsedNumbersLabels(programToExpand.getAllLabels());

        long instructionNumber = 1;

        for (Instruction instruction : programToExpand.getInstructions()) {
            switch (instruction.getInstructionType()) {
                case BASIC: {
                    Instruction copy = ((BasicInstruction) instruction).copyWithNumber(instructionNumber);
                    nextExpandedProgram.addInstruction(copy);
                    instructionNumber++;
                    break;
                }
                case SYNTHETIC: {
                    List<Instruction> expanded =
                            ((SyntheticInstruction) instruction).expand(zUsedNumbers, usedLabelsNumbers, instructionNumber);
                    for (Instruction inst : expanded) {
                        nextExpandedProgram.addInstruction(inst);
                    }
                    instructionNumber += expanded.size();
                    break;
                }
            }
        }
        return nextExpandedProgram;
    }

    @Override
    public String getName() { return name; }

    @Override
    public List<Variable> getAllVariables() { return variables; }

    @Override
    public List<Label> getAllLabels() { return labels; }

    @Override
    public List<Instruction> getInstructions() { return instructions; }


    @Override
    public int calculateMaxDegree() {
        if (instructions == null || instructions.isEmpty()) return 0;
        int max = Integer.MIN_VALUE;
        for (Instruction ins : instructions) {
            int d = ins.getDegreeOfExpansion();
            if (d > max) max = d;
        }
        return max;
    }

}
