package logic.mapping;

import logic.expansionContext.ExpansionContext;
import logic.instruction.Instruction;
import logic.program.Program;
import logic.variable.Variable;
import logic.variable.VariableImpl;
import logic.xmlFile.*;
import logic.program.ProgramImpl;
import logic.variable.VariableType;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import logic.label.Label;
import logic.label.FixedLabel;
import logic.label.LabelImpl;
import logic.instruction.*;


public class ProgramMapper {
    private static final Pattern LABEL_PATTERN = Pattern.compile("^[lL](\\d+)$");
    private static String nt(String s) { return (s == null) ? "" : s.trim(); }

    public static ProgramImpl toProgramImpl(SProgram sProgram) {
        String name = nt(sProgram.getName());
        ProgramImpl program = new ProgramImpl(name);

        SInstructions sIns = sProgram.getSInstructions();
        List<SInstruction> list = (sIns == null || sIns.getSInstruction() == null)
                ? List.of()
                : sIns.getSInstruction();

        int line = 1;
        for (SInstruction si : list) {
            Instruction ins = mapInstruction(si, line);
            program.addInstruction(ins);
            line++;
        }
        return program;
    }

    private static Instruction mapInstruction(SInstruction si, int instructionNumber) {
        String cmd       = nt(si.getName()).toUpperCase();
        Label  lineLabel = toLabel(si.getSLabel());
        Variable mainVar = toVariable(si.getSVariable());

        SInstructionArguments args = si.getSInstructionArguments();
        List<SInstructionArgument> argList =
                (args == null || args.getSInstructionArgument() == null)
                        ? List.of()
                        : args.getSInstructionArgument();

        switch (cmd) {
            case "INCREASE" -> {
                requireVar(cmd, mainVar, instructionNumber);
                return new IncreaseInstruction(mainVar, lineLabel, instructionNumber, null);
            }
            case "DECREASE" -> {
                requireVar(cmd, mainVar, instructionNumber);
                return new DecreaseInstruction(mainVar, lineLabel, instructionNumber, null);
            }
            case "NEUTRAL" -> {
                return new NeutralInstruction(mainVar, lineLabel, instructionNumber, null);
            }
            case "ZERO_VARIABLE" -> {
                requireVar(cmd, mainVar, instructionNumber);
                return new ZeroVariableInstruction(mainVar, lineLabel, instructionNumber, null);
            }
            case "GOTO_LABEL" -> {
                Label gotoLabel = toLabel(argValue(argList, "gotoLabel"));
                return new GotoLabelInstruction(mainVar, lineLabel, instructionNumber, gotoLabel, null);
            }
            case "JUMP_NOT_ZERO" -> {
                requireVar(cmd, mainVar, instructionNumber);
                Label jnz = toLabel(argValue(argList, "JNZLabel"));
                return new JumpNotZeroInstruction(mainVar, lineLabel, instructionNumber, jnz, null);
            }
            case "JUMP_ZERO" -> {
                requireVar(cmd, mainVar, instructionNumber);
                Label jz = toLabel(argValue(argList, "JZLabel"));
                return new JumpZeroInstruction(mainVar, lineLabel, instructionNumber, jz, null);
            }
            case "ASSIGNMENT" -> {
                requireVar(cmd, mainVar, instructionNumber);
                Variable target = toVariable(argValue(argList, "assignedVariable"));
                return new AssignmentInstruction(mainVar, lineLabel, instructionNumber, target, null);
            }
            case "CONSTANT_ASSIGNMENT" -> {
                requireVar(cmd, mainVar, instructionNumber);
                long c = parseLongRequired(argValue(argList, "constantValue"), "constantValue", instructionNumber);
                return new ConstantAssignmentInstruction(mainVar, lineLabel, instructionNumber, c, null);
            }
            case "JUMP_EQUAL_CONSTANT" -> {
                requireVar(cmd, mainVar, instructionNumber);
                long c = parseLongRequired(argValue(argList, "constantValue"), "constantValue", instructionNumber);
                Label lbl = toLabel(argValue(argList, "JEConstantLabel"));
                return new JumpEqualConstantInstruction(mainVar, lineLabel, instructionNumber, c, lbl, null);
            }
            case "JUMP_EQUAL_VARIABLE" -> {
                requireVar(cmd, mainVar, instructionNumber);
                Variable v2 = toVariable(argValue(argList, "variableName"));
                Label lbl = toLabel(argValue(argList, "JEVariableLabel"));
                return new JumpEqualVariableInstruction(mainVar, lineLabel, instructionNumber, lbl, v2, null);
            }
            default -> throw new IllegalArgumentException(
                    "Unknown instruction '" + cmd + "' at #" + instructionNumber);
        }
    }

    private static void requireVar(String cmd, Variable v, int line) {
        if (v == null)
            throw new IllegalArgumentException(cmd + " at #" + line + " requires a variable.");
    }

    private static String argValue(List<SInstructionArgument> args, String name) {
        for (SInstructionArgument a : args) {
            if (nt(a.getName()).equalsIgnoreCase(name)) {
                return nt(a.getValue());
            }
        }
        return "";
    }

    private static long parseLongRequired(String s, String what, int line) {
        String t = nt(s);
        if (t.isEmpty())
            throw new IllegalArgumentException("Missing " + what + " at instruction #" + line);
        try {
            return Long.parseLong(t);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Bad " + what + " '" + t + "' at instruction #" + line);
        }
    }

    private static Variable toVariable(String sVar) {
        String v = nt(sVar);
        if (v.isEmpty()) return null;
        char kind = Character.toLowerCase(v.charAt(0));
        int number = (v.length() > 1) ? Integer.parseInt(v.substring(1)) : 0;
        return switch (kind) {
            case 'x' -> new VariableImpl(VariableType.INPUT, number);
            case 'y' -> Variable.RESULT;
            case 'z' -> new VariableImpl(VariableType.WORK, number);
            default  -> throw new IllegalArgumentException("Unknown variable '" + v + "'");
        };
    }

    private static Label toLabel(String sLabel) {
        String label = nt(sLabel);
        if (label.isEmpty())             return FixedLabel.EMPTY;
        if ("EXIT".equalsIgnoreCase(label)) return FixedLabel.EXIT;
        int idx = parseLabelNumber(label);
        return new LabelImpl(idx);
    }


    private static int parseLabelNumber(String raw) {
        String s = nt(raw);
        Matcher m = LABEL_PATTERN.matcher(s);
        if (!m.matches()) {
            throw new IllegalArgumentException("Bad label '" + raw + "'. Expected format L<digits> (e.g., L34).");
        }
        try {
            return Integer.parseInt(m.group(1));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Label number too large: " + m.group(1));
        }
    }
}



