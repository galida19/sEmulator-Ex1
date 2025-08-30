package logic.execution;

import logic.program.ProgramDescription;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.LinkedHashMap;

public class ExecutionRunDto {
    private final ProgramDescription programInfo;
    private final long runNumber;
    private final int expansionDegree;
    private final long result;
    private final Long[] inputs;
    private final int cycles;
    private final LinkedHashMap<String, Long> variables;

    ExecutionRunDto(ProgramDescription programInfo,long runNumber, int expansionDegree, long result, Long[] inputs, int cycles, LinkedHashMap<String, Long> variables) {
        this.runNumber = runNumber;
        this.expansionDegree = expansionDegree;
        this.result = result;
        this.inputs = inputs;
        this.cycles = cycles;
        this.variables = sortVarsForDisplay(variables);
        this.programInfo = programInfo;
    }

    private static LinkedHashMap<String, Long> sortVarsForDisplay(Map<String, Long> vars) {
        LinkedHashMap<String, Long> out = new LinkedHashMap<>();

        out.put("y", 0L);

        TreeMap<Integer, Long> xs = new TreeMap<>();
        TreeMap<Integer, Long> zs = new TreeMap<>();

        for (Map.Entry<String, Long> e : vars.entrySet()) {
            String rawKey = e.getKey();
            if (rawKey == null || rawKey.isEmpty()) continue;

            String k = rawKey.toLowerCase();
            long v = (e.getValue() == null) ? 0L : e.getValue();

            if ("y".equals(k)) {
                out.put("y", v);
                continue;
            }

            char c0 = k.charAt(0);
            if ((c0 == 'x' || c0 == 'z') && k.length() > 1) {
                int idx = parseIndexSafeLower(k);
                if (idx >= 0) {
                    if (c0 == 'x') xs.put(idx, v);
                    else           zs.put(idx, v);
                }
            }
        }

        xs.forEach((i, v) -> out.put("x" + i, v));
        zs.forEach((i, v) -> out.put("z" + i, v));

        return out;
    }

    private static int parseIndexSafeLower(String lowerKey) {
        if (lowerKey.length() <= 1) return -1;
        try {
            return Integer.parseInt(lowerKey.substring(1));
        } catch (NumberFormatException ex) {
            return -1;
        }
    }

    public  ProgramDescription getProgramInfo() {
        return programInfo;
    }

    public long getRunNumber() {
        return runNumber;
    }

    public long getResult() {
        return result;
    }

   public LinkedHashMap<String, Long> getVariables() {
        return variables;
   }

   public int getCycles() {
        return cycles;
   }

   public int getExpansionDegree() {
        return expansionDegree;
   }

   public Long[] getInputs() {
        return inputs;
   }

}
