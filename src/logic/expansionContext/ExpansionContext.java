package logic.expansionContext;

import logic.label.LabelImpl;
import logic.variable.Variable;
import logic.label.Label;
import logic.variable.VariableType;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ExpansionContext {

    public static int findFreeZNumber(Set<Integer> availableNumbers) {

       int zNumber = 1;
       while (availableNumbers.contains(zNumber))
           zNumber++;
       return zNumber;
    }

    public static int findFreeLabelNumber(Set<Integer> availableNumbers) {

        int labelNumber = 1;
        while (availableNumbers.contains(labelNumber))
            labelNumber++;
        return labelNumber;
    }

    public static Set<Integer> getUsedNumbersLabels(List<Label> labels) {

        Set<Integer> usedNumbers = new HashSet<>();
        for (Label label : labels) {
            if(label instanceof LabelImpl labelImpl)
            {
                String labelName = label.getLabelName();
                int usedNumber = Integer.parseInt(labelName.substring(1));
                usedNumbers.add(usedNumber);
            }
        }
        return usedNumbers;
    }

    public static Set<Integer> getUsedNumbersZ(List<Variable> variables) {

        Set<Integer> usedNumbers = new HashSet<>();
        for (Variable variable : variables) {
            if(variable.getVariableType() == VariableType.WORK)
            {
                int usedNumber  = variable.getNumber();
                usedNumbers.add(usedNumber);
            }
        }
        return usedNumbers;
    }
}
