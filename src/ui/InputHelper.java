package ui;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public final class InputHelper {

    public static int askMenuChoice() {
        Scanner firstChoice = new Scanner(System.in);

        while (true) {
            System.out.print("Please choose one of the options (1-6) and type the number: ");
            String token = firstChoice.nextLine().trim();

            int n;
            try {
                n = Integer.parseInt(token);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input: please enter a number.");
                continue;
            }

            if (n < 1 || n > 6) {
                System.out.println("Invalid choice: please enter a number between 1 and 6.");
                continue;
            }
            return n;
        }
    }

    public static Path askXmlPath() {
        System.out.print("Enter XML file path: ");
        Scanner sc = new Scanner(System.in);
        String raw = sc.nextLine().trim();
        if (raw.length() >= 2 && raw.startsWith("\"") && raw.endsWith("\"")) {
            raw = raw.substring(1, raw.length() - 1);
        }
        return Path.of(raw);
    }

    public static int askExpansionDegree(int max) {
        java.util.Scanner sc = new java.util.Scanner(System.in); // אל תסגרי אותו כאן
        while (true) {
            if(max == 0)
            {
                System.out.println("The maximum expansion degree is 0. Please type 0 to continue");
            }
            else {
                System.out.printf("Please choose the expansion degree for the program (0-%d) and type the number: ", max);
            }
            String s = sc.nextLine().trim();

            int n;
            try {
                n = Integer.parseInt(s);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input: please enter a number.");
                continue;
            }

            if (n < 0 || n > max) {
                System.out.printf("Invalid choice: please enter a number between 0 and %d.%n", max);
                continue;
            }

            return n;
        }
    }



    public static Long[] readCommaSeparatedNonNegativeLongs() {
            Scanner inputs = new Scanner(System.in);
            while (true) {
                System.out.print("Enter comma-separated non-negative integers : ");
                String line = inputs.nextLine().trim();

                if (line.isEmpty()) {
                    return new Long[0];
                }

                String[] parts = line.split(",");
                List<Long> values = new ArrayList<>();
                boolean allOk = true;

                for (int i = 0; i < parts.length; i++) {
                    String token = parts[i].trim();
                    if (token.isEmpty()) {
                        System.out.println("Invalid input: empty value at position " + (i + 1) + ". Use numbers separated by commas.");
                        allOk = false; break;
                    }
                    try {
                        long v = Long.parseLong(token);
                        if (v < 0) {
                            System.out.println("Invalid number: '" + token + "' at position " + (i + 1) + " is negative. Please enter non-negative integers only.");
                            allOk = false; break;
                        }
                        values.add(v);
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid number: '" + token + "' at position " + (i + 1) + ". Please enter integers only.");
                        allOk = false; break;
                    }
                }

                if (allOk) {
                    return values.toArray(new Long[0]);
                }
            }
        }
    }





