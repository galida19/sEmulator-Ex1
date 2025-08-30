package logic.program;

import logic.instruction.Instruction;
import logic.variable.Variable;
import  java.util.List;
import logic.label.Label;


public interface Program {

    String getName();
    List<Variable> getAllVariables();
    List<Label> getAllLabels();
    List<Instruction> getInstructions();
    void addInstruction(Instruction instruction);
    Program expandProgram(Program programToExpand, int degreeToExpand);
    int calculateMaxDegree();
    boolean validate();

}
