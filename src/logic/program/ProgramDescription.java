package logic.program;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

import logic.instruction.Instruction;
import logic.instruction.InstructionLineDto;
import logic.variable.Variable;
import logic.variable.VariableType;
import logic.label.Label;
import logic.label.FixedLabel;
import logic.xmlFile.SInstruction;


public class ProgramDescription {
        private final String programName;
        private final List<String> inputNames = new ArrayList<>();
        private final List<String> labelNames = new ArrayList<>();
        private final List<InstructionLineDto> instructions = new ArrayList<>();

        public ProgramDescription(Program program) {
            this.programName = program.getName();

            List<Label> labels = program.getAllLabels();

            boolean sawExit = false;

            LinkedHashSet<String> labelsSet = new LinkedHashSet<>();
            for (Label l : program.getAllLabels()) {
                if (l == null) continue;
                String name = l.getLabelName();
                if (name == null || name.isBlank()) continue;
                if ("EXIT".equalsIgnoreCase(name)) {
                    sawExit = true;
                } else {
                    labelsSet.add(name);
                }
            }
            this.labelNames.addAll(labelsSet);
            if (sawExit) {
                this.labelNames.add(FixedLabel.EXIT.getLabelName());
            }

            LinkedHashSet<String> inputsSet = new LinkedHashSet<>();
            for (Variable v : program.getAllVariables()) {
                if (v != null && v.getVariableType() == VariableType.INPUT) {
                    inputsSet.add(v.getRepresentation().toLowerCase());
                }
            }
            this.inputNames.addAll(inputsSet);


            List<Instruction> instructions = program.getInstructions();
            for (Instruction instruction : instructions) {
                this.instructions.add(new InstructionLineDto(instruction));
            }

        }


    public  String getProgramName() {
        return programName;
    }
    public List<String> getInputNames() {
        return inputNames;
    }

    public List<String> getLabelNames() {
        return labelNames;
    }

    public List<InstructionLineDto> getInstructions() {
        return instructions;
    }
}
