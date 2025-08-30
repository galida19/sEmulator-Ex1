package logic.execution;

import logic.instruction.Instruction;
import logic.label.FixedLabel;
import logic.program.Program;
import logic.program.ProgramDescription;
import logic.variable.Variable;
import logic.label.Label;
import logic.variable.VariableImpl;
import logic.variable.VariableType;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ProgramExecutorImpl implements ProgramExecutor{

    private final Program program;
    private int cycles = 0;

    public ProgramExecutorImpl(Program program) {
        this.program = program;
    }

    @Override
    public ExecutionRunDto run(int degreeOfExpansion, long runNumber,Long... input) {

        this.cycles = 0;

        ExecutorImpl context = new ExecutorImpl();

        Map<Integer, Variable> xByIndex = new HashMap<>();
        for (Variable v : program.getAllVariables()) {
            if (v == null) continue;
            context.updateVariable(v, 0L);

            if (v.getVariableType() == VariableType.INPUT) {
                int idx = v.getNumber();
                if (idx > 0) {
                    xByIndex.putIfAbsent(idx, v);
                }
            }
        }

        for (int i = 0; i < input.length; i++) {
            long val = (input[i] == null) ? 0L : input[i];
            int desiredIndex = i + 1;

            Variable target = xByIndex.get(desiredIndex);
            if (target == null) {
                target = new VariableImpl(VariableType.INPUT, desiredIndex);
                xByIndex.put(desiredIndex, target);
            }
            context.updateVariable(target, val);
        }

        int inputIdx = 0;
        List<Instruction> instructions = program.getInstructions();

        while (inputIdx >= 0 && inputIdx < instructions.size()) {
            Instruction instruction = instructions.get(inputIdx);
            Label nextLabel = instruction.execute(context);
            cycles += instruction.cycles();

            if (nextLabel == FixedLabel.EXIT) {
                break;
            } else if (nextLabel == FixedLabel.EMPTY) {
                inputIdx++;
            } else {

                String target = nextLabel.getLabelName();
                inputIdx = getNextLabelIndex(instructions, target);
            }

        }
        long y = context.getVariableValue(Variable.RESULT);
        LinkedHashMap<String, Long> variablesValues = context.getAllVariables();
        ProgramDescription programInfo = new ProgramDescription(program);

        ExecutionRunDto result = new ExecutionRunDto(programInfo,runNumber, degreeOfExpansion, y, input, cycles,variablesValues);
        return result;

    }

    private static int getNextLabelIndex(List<Instruction> instructions,String labelName) {
        int i=0;
        for ( i = 0; i < instructions.size(); i++) {
            Instruction instruction = instructions.get(i);
                    String name = instruction.getLabel().getLabelName();
                    if(labelName.equals(name)) {
                        return i;
                    }

        }
        return i;
    }


    @Override
    public Map<Variable, Long> variableState() {
        return Map.of();
    }
}
