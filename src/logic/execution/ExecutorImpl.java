package logic.execution;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import logic.variable.Variable;

public class ExecutorImpl implements ExecutionContext{

    private final LinkedHashMap<String, Long> variableValues = new  LinkedHashMap<>();

    @Override
    public long getVariableValue(Variable v) {
        return variableValues.getOrDefault(v.getRepresentation(), 0L);
    }

    @Override
    public void updateVariable(Variable v, long value) {
        variableValues.put(v.getRepresentation(), value);
    }

    public  LinkedHashMap<String, Long> getAllVariables() {
        return variableValues;
    }
}
