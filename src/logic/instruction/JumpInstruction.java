package logic.instruction;

import logic.label.Label;

public interface JumpInstruction {
    Label getTargetLabel();
}
