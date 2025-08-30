package logic.execution;

import logic.variable.Variable;
import java.util.Map;

public interface ProgramExecutor {

    ExecutionRunDto run(int degreeOfExpansion, long runNumber,Long... input);
    Map<Variable, Long> variableState();
}