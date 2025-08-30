package logic.instruction;

import logic.label.Label;

import java.util.List;
import java.util.Set;

public interface SyntheticInstruction {
    List<Instruction> expand(Set<Integer> zUsedNumbers, Set<Integer> usedLabelsNumbers, long instructionNumber);
}
