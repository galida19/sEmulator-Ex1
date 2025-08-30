package logic.instruction;

import logic.label.Label;

import java.util.ArrayList;
import java.util.List;

public class InstructionLineDto {

    private final long lineNumber;
    private final char type;
    private final String label;
    private final int cycles;
    private final String instructionDescription;
    private final List<ParentInstructionDto> parentInstruction;

    public InstructionLineDto(Instruction ins) {
        lineNumber = ins.getInstructionNumber();
        type = ins.getInstructionType().getType();
        cycles = ins.cycles();
        label = ins.getLabel().getLabelName();
        instructionDescription = ins.getInstructionDescription();
        parentInstruction = buildLineage(ins);
    }

    private static List<ParentInstructionDto> buildLineage(Instruction ins) {
        List<ParentInstructionDto> list = new ArrayList<>();
        Instruction p = ins.getParent();
        while (p != null) {
            list.add(new ParentInstructionDto(p));
            p = p.getParent();
        }
        return list;
    }

    public String getInstructionDescription() { return instructionDescription; }
    public long getLineNumber() { return lineNumber; }
    public char getType() { return type; }
    public int getCycles() { return cycles; }
    public String getLabel() { return label; }
    public List<ParentInstructionDto> getParentListInstruction() { return parentInstruction; }
}

