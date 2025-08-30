package ui;
import logic.engine.Engine;
import logic.engine.SystemEngine;
import logic.execution.ExecutionRunDto;
import logic.instruction.InstructionLineDto;
import logic.instruction.ParentInstructionDto;
import logic.loading.LoadResult;
import logic.program.ProgramDescription;

import java.nio.file.Path;
import java.util.*;

import static ui.InputHelper.*;
import static ui.Menu.printMenu;


public class ConsoleUI {
    boolean isLoad = false;
    Engine engine = new SystemEngine();

    private static final int COL_RUN = 3;
    private static final int COL_DEG = 4;
    private static final int COL_IN  = 24;
    private static final int COL_Y   = 1;
    private static final int COL_CYC = 6;

    private static final int PER_LINE = 5;

    public void run() {
        int menuChoice;
        boolean running = true;

        while (running) {
            printMenu();
            menuChoice = askMenuChoice();
            switch (menuChoice) {
                case 1:
                    Path path = askXmlPath();
                    LoadResult result;
                    result = engine.loadProgramDetails(path);
                    System.out.println(result.getMessage());
                    if (result.isSuccess()) {
                        isLoad = true;
                        engine.historyDisplay().clear();
                    }
                    break;
                case 2:
                    if(!isLoad) {
                        System.out.println("No program is loaded. Please choose option 1 to load a file.");
                    }
                    else {
                        ProgramDescription programDto;
                        programDto = engine.displayProgram();
                        printProgram(programDto,menuChoice);
                    }
                    break;
                case 3:
                    if(!isLoad) {
                        System.out.println("No program is loaded. Please choose option 1 to load a file.");
                    }
                    else{
                        int degree = askExpansionDegree(engine.getProgram().calculateMaxDegree());
                        ProgramDescription programDto = engine.expand(degree);
                        printProgram(programDto,menuChoice);
                    }
                    break;
                case 4:
                    if(!isLoad) {
                        System.out.println("No program is loaded. Please choose option 1 to load a file.");
                    }
                    else{
                        int degree = askExpansionDegree(engine.getProgram().calculateMaxDegree());
                        ProgramDescription baseDto = new ProgramDescription(engine.getProgram());
                        List<String> xNames = baseDto.getInputNames();
                        printXInOrder(xNames);
                        Long[] arrOfInputs = readCommaSeparatedNonNegativeLongs();
                        ExecutionRunDto executionRunDto = engine.runProgram(degree,arrOfInputs);
                        printProgram(executionRunDto.getProgramInfo(),3);
                        System.out.println("result: y = " +  executionRunDto.getResult());
                        printValues(executionRunDto.getVariables());
                        System.out.println("total cycles: " + executionRunDto.getCycles());
                    }
                    break;
                case 5:
                    if(!isLoad) {
                        System.out.println("No program is loaded. Please choose option 1 to load a file.");
                    }
                    else {
                        List<ExecutionRunDto> history = engine.historyDisplay();
                        printRunHistory(history);
                    }
                    break;
                case 6:
                    running = false;
                    System.out.println("Exiting... bye");
                    break;
            }
        }

    }

    private static String dashes(int n){ return "-".repeat(n); }

    public static void printRunHistory(List<ExecutionRunDto> history) {
        if (history == null || history.isEmpty()) {
            System.out.println("No runs yet.");
            return;
        }

        // כותרת
        System.out.printf("%" + COL_RUN + "s | %" + COL_DEG + "s | %-" + COL_IN + "s | %"
                        + COL_Y + "s | %" + COL_CYC + "s%n",
                "Run", "Deg", "Inputs", "Y", "Cycles");

        final String sep = dashes(COL_RUN) + "-+-" +
                dashes(COL_DEG) + "-+-" +
                dashes(COL_IN)  + "-+-" +
                dashes(COL_Y)   + "-+-" +
                dashes(COL_CYC);
        System.out.println(sep);

        for (int idx = 0; idx < history.size(); idx++) {
            ExecutionRunDto r = history.get(idx);

            Long[] inputs = r.getInputs();
            List<String> chunks = chunkInputs(inputs, PER_LINE, COL_IN);

            System.out.printf("%" + COL_RUN + "d | %" + COL_DEG + "d | %-" + COL_IN + "s | %"
                            + COL_Y + "d | %" + COL_CYC + "d%n",
                    r.getRunNumber(),
                    r.getExpansionDegree(),
                    chunks.get(0),
                    r.getResult(),
                    r.getCycles());

            for (int i = 1; i < chunks.size(); i++) {
                System.out.printf("%" + COL_RUN + "s | %" + COL_DEG + "s | %-" + COL_IN + "s | %"
                                + COL_Y + "s | %" + COL_CYC + "s%n",
                        "", "", chunks.get(i), "", "");
            }

            System.out.println(sep);
        }
    }

    private static List<String> chunkInputs(Long[] inputs, int perLine, int colWidth) {
        List<String> out = new ArrayList<>();
        if (inputs == null || inputs.length == 0) {
            out.add("-");
            return out;
        }

        for (int i = 0; i < inputs.length; i += perLine) {
            int end = Math.min(inputs.length, i + perLine);
            StringBuilder sb = new StringBuilder();
            for (int j = i; j < end; j++) {
                if (sb.length() > 0) sb.append(", ");
                long v = (inputs[j] == null) ? 0L : inputs[j];
                sb.append("x").append(j + 1).append("=").append(v);
            }
            String s = sb.toString();
            if (s.length() > colWidth) s = s.substring(0, colWidth);
            out.add(s);
        }
        return out;
    }

    private static void printValues(LinkedHashMap<String, Long> values) {
        if (values == null || values.isEmpty()) {
            System.out.println("(no values)");
            return;
        }

        List<Map.Entry<String, Long>> y  = new ArrayList<>();
        List<Map.Entry<String, Long>> xs = new ArrayList<>();
        List<Map.Entry<String, Long>> zs = new ArrayList<>();

        for (Map.Entry<String, Long> e : values.entrySet()) {
            String k = (e.getKey() == null) ? "" : e.getKey().trim().toLowerCase();
            if ("y".equals(k)) {
                y.add(e);
            } else if (k.startsWith("x")) {
                xs.add(e);
            } else if (k.startsWith("z")) {
                zs.add(e);
            }
        }

        Comparator<Map.Entry<String, Long>> byIndex =
                Comparator.comparingInt(e -> numericSuffix((e.getKey() == null) ? "" : e.getKey().trim().toLowerCase()));

        xs.sort(byIndex);
        zs.sort(byIndex);

        System.out.println("values: ");
        for (Map.Entry<String, Long> e : y)     printLine(e);
        for (Map.Entry<String, Long> e : xs)    printLine(e);
        for (Map.Entry<String, Long> e : zs)    printLine(e);
    }

    private static void printLine(Map.Entry<String, Long> e) {
        String k = (e.getKey() == null) ? "" : e.getKey().trim().toLowerCase();
        long v = (e.getValue() == null) ? 0L : e.getValue();
        System.out.println(k + " = " + v);
    }

    private static int numericSuffix(String keyLower) {
        int i = 0;
        while (i < keyLower.length() && !Character.isDigit(keyLower.charAt(i))) i++;
        if (i == keyLower.length()) return Integer.MAX_VALUE;
        try {
            return Integer.parseInt(keyLower.substring(i));
        } catch (NumberFormatException ex) {
            return Integer.MAX_VALUE;
        }
    }



    private static void printXInOrder(List<String> xNames) {
        System.out.println(xNames == null || xNames.isEmpty()
                ? "Inputs (in order): (none)"
                : "Inputs (in order): " + String.join(", ", xNames));
    }

    private static int numFrom(String s) {
        if (s == null) return Integer.MAX_VALUE;
        String t = s.trim();
        int i = 0;
        while (i < t.length() && !Character.isDigit(t.charAt(i))) i++;
        if (i == t.length()) return Integer.MAX_VALUE;
        return Integer.parseInt(t.substring(i));
    }

    public static void sortVariableNamesInPlace(List<String> vars) {
        if (vars == null) return;
        vars.sort(Comparator.comparingInt(n -> numFrom(n)));
    }

    public static void sortLabelNamesInPlace(List<String> labels) {
        if (labels == null) return;
        labels.sort(Comparator.comparingInt(s ->
                "EXIT".equalsIgnoreCase(s) ? Integer.MAX_VALUE : numFrom(s)));
    }


    public static void printProgram(ProgramDescription dtoProgram, int choice) {
        System.out.println("Program name: " + dtoProgram.getProgramName());

        sortVariableNamesInPlace(dtoProgram.getInputNames());
        System.out.println("Inputs (in order): " +
                ( dtoProgram.getInputNames().isEmpty() ? "(none)" : String.join(", ",  dtoProgram.getInputNames())));

        sortLabelNamesInPlace(dtoProgram.getLabelNames());
        System.out.println("Labels (in order): " +
                ( dtoProgram.getLabelNames().isEmpty() ? "(none)" : String.join(", ",  dtoProgram.getLabelNames())));

        System.out.println("Instructions:");
        for (InstructionLineDto line : dtoProgram.getInstructions()) {
            if(choice == 2) {
                formatInstructionLine(line);
            }
            if(choice == 3) {
                formatWithParent(line);
            }
            System.out.println();
        }
    }

    private static String safe(String s) {
        return (s == null ? "" : s);
    }

    private static void formatInstructionLine(InstructionLineDto line) {
        System.out.printf(
                "#%d (%c) [%-5s] %s (%d)",
                line.getLineNumber(),
                line.getType(),
                center(line.getLabel(),5),
                safe(line.getInstructionDescription()),
                line.getCycles()
        );
    }

    private static void formatInstructionParentLine(ParentInstructionDto line) {
        System.out.printf(
                "#%d (%c) [%-5s] %s (%d)",
                line.getInstructionNumber(),
                line.getType(),
                center(line.getLabel(),5),
                safe(line.getDescription()),
                line.getCycles()
        );
    }

    private static String center(String s, int width) {
        s = safe(s);
        if (s.length() >= width) {
            return s.substring(0, width);
        }
        int left = (width - s.length()) / 2;
        int right = width - s.length() - left;
        return " ".repeat(left) + s + " ".repeat(right);
    }

    private static void formatWithParent(InstructionLineDto ins) {
        formatInstructionLine(ins);
        List<ParentInstructionDto> listParent = ins.getParentListInstruction();

        if (listParent == null || listParent .isEmpty()) return;
        for (ParentInstructionDto p : listParent ) {
            System.out.print(" >>> ");
            formatInstructionParentLine(p);
        }

    }


}
