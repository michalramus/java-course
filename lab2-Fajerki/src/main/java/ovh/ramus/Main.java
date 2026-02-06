package ovh.ramus;

import holesCoversProblem.Cover;
import holesCoversProblem.Hole;
import holesCoversProblem.HolesCoversProblemSolver;
import utils.dataGenerator.CoversConfig;
import utils.dataGenerator.DataGenerator;
import utils.dataGenerator.HolesConfig;

import java.nio.file.Paths;
import java.util.ArrayList;

public class Main {
    public static void main(String[] args) {
        if (args.length == 0) {
            printUsage();
            return;
        }

        String command = args[0];

        try {
            switch (command) {
                case "generate":
                    handleGenerate(args);
                    break;
                case "solve":
                    handleSolve(args);
                    break;
                default:
                    System.out.println("Unknown command: " + command);
                    printUsage();
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void handleGenerate(String[] args) throws Exception {
        if (args.length != 14) {
            System.out.println("Invalid number of arguments for generate command");
            printUsage();
            return;
        }

        int coversCount = Integer.parseInt(args[1]);
        int minHeight = Integer.parseInt(args[2]);
        int maxHeight = Integer.parseInt(args[3]);
        int minInternalRadius = Integer.parseInt(args[4]);
        int maxInternalRadius = Integer.parseInt(args[5]);
        int minExternalRadius = Integer.parseInt(args[6]);
        int maxExternalRadius = Integer.parseInt(args[7]);
        int minZeroInternalRadiusCoversCount = Integer.parseInt(args[8]);
        String coversPath = args[9];

        int holesCount = Integer.parseInt(args[10]);
        int minHoleRadius = Integer.parseInt(args[11]);
        int maxHoleRadius = Integer.parseInt(args[12]);
        String holesPath = args[13];

        CoversConfig coversConfig = new CoversConfig(coversCount, minHeight, maxHeight,
                minInternalRadius, maxInternalRadius, minExternalRadius, maxExternalRadius,
                minZeroInternalRadiusCoversCount,
                Paths.get(coversPath));

        HolesConfig holesConfig = new HolesConfig(holesCount, minHoleRadius, maxHoleRadius,
                Paths.get(holesPath));

        DataGenerator.generateData(coversConfig, holesConfig);
        System.out.println("Data generated successfully!");
        System.out.println("Covers saved to: " + coversPath);
        System.out.println("Holes saved to: " + holesPath);
    }

    private static void handleSolve(String[] args) throws Exception {
        if (args.length != 5) {
            System.out.println("Invalid number of arguments for solve command");
            printUsage();
            return;
        }

        String holesPath = args[1];
        String coversPath = args[2];
        boolean maximizeHeight = Boolean.parseBoolean(args[3]);
        boolean maximizeWidth = Boolean.parseBoolean(args[4]);

        ArrayList<Hole> holes = HolesCoversProblemSolver.readHolesFromFile(Paths.get(holesPath));
        ArrayList<Cover> covers = HolesCoversProblemSolver.readCoversFromFile(Paths.get(coversPath));

        var solution = HolesCoversProblemSolver.solveHolesCoversProblem(holes, covers,
                maximizeHeight, maximizeWidth);

        if (solution.assignments().isEmpty()) {
            System.out.println("No solution found - not all holes can be covered with available covers.");
            return;
        }

        System.out.println("=== Solution ===");
        System.out.println("Total height: " + solution.sumHeight());
        System.out.println("Total covers used: " + solution.sumCoversUsed());
        System.out.println("\nAssignments:");
        for (var assignment : solution.assignments()) {
            System.out.print("Hole " + assignment.hole().id() + " (radius " + assignment.hole().radius() +
                    ") covered by covers: ");
            for (var cover : assignment.covers()) {
                System.out.print(cover.id() + " ");
            }
            System.out.println();
        }
    }

    private static void printUsage() {
        System.out.println("Usage:");
        System.out.println("\nGenerate data:");
        System.out.println("  java Main generate <coversCount> <minHeight> <maxHeight> " +
                "<minInternalRadius> <maxInternalRadius> <minExternalRadius> <maxExternalRadius> <minZeroInternalRadiusCoversCount>" +
                "<coversPath> <holesCount> <minHoleRadius> <maxHoleRadius> <holesPath>");
        System.out.println("\nExample:");
        System.out.println("  java Main generate 9 3 8 0 2 3 6 4covers.txt 3 2 5 holes.txt");
        System.out.println("\nSolve problem:");
        System.out.println("  java Main solve <holesPath> <coversPath> <maximizeHeight> <maximizeCount>");
        System.out.println("\nExample:");
        System.out.println("  java Main solve holes.txt covers.txt true true");
        System.out.println("\nOptimization options:");
        System.out.println("  maximizeHeight=true, maximizeCount=true   -> (max H, max C)");
        System.out.println("  maximizeHeight=true, maximizeCount=false  -> (max H, min C)");
        System.out.println("  maximizeHeight=false, maximizeCount=true  -> (min H, max C)");
        System.out.println("  maximizeHeight=false, maximizeCount=false -> (min H, min C)");
    }
}


//generate 40 3 8 0 10 3 17 10 covers.txt 10 4 12 holes.txt
//solve holes.txt covers.txt false false