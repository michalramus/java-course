package holesCoversProblem;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Objects;
import java.util.stream.Collectors;

public class HolesCoversProblemSolver {

    public static ArrayList<Hole> readHolesFromFile(Path filePath) throws IOException {

        try (var lines = Files.lines(filePath)) {
            ArrayList<Hole> holesList = lines
                    .map(String::trim)
                    .filter(line -> !line.isEmpty())
                    .map(line -> {
                        String[] parts = line.replaceAll("\\s+", "").split(",");
                        if (parts.length != 2) {
                            return null;
                        }
                        return new Hole(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]));
                    })
                    .filter(Objects::nonNull)
                    .collect(Collectors.toCollection(ArrayList::new));

            return holesList;
        }

    }

    public static ArrayList<Cover> readCoversFromFile(Path filePath) throws IOException {

        try (var lines = Files.lines(filePath)) {
            ArrayList<Cover> coversList = lines
                    .map(String::trim)
                    .filter(line -> !line.isEmpty())
                    .map(line -> {
                        String[] parts = line.replaceAll("\\s+", "").split(",");
                        if (parts.length != 4) {
                            return null;
                        }

                        return new Cover(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]),
                                Integer.parseInt(parts[2]), Integer.parseInt(parts[3]));
                    })
                    .filter(Objects::nonNull)
                    .collect(Collectors.toCollection(ArrayList::new));
            return coversList;
        }

    }


    public static HolesCoversProblemSolution solveHolesCoversProblem(ArrayList<Hole> holes, ArrayList<Cover> covers,
                                                                     boolean maximizeHeight, boolean maximizeCount) {
        ArrayList<HolesCoversProblemSolution.Assignment> assignments = new ArrayList<>();
        ArrayList<Cover> usedCovers = new ArrayList<>();
        int totalHeight = 0;
        int totalCovers = 0;

        for (Hole hole : holes) {
            ArrayList<Cover> bestStack = findBestStackForHole(hole, covers, usedCovers, maximizeHeight, maximizeCount);

            // If no valid stack found for this hole, return empty solution
            if (bestStack.isEmpty()) {
                return new HolesCoversProblemSolution(0, 0, new ArrayList<>());
            }

            assignments.add(new HolesCoversProblemSolution.Assignment(hole, bestStack));

            for (Cover cover : bestStack) {
                totalHeight += cover.height();
                usedCovers.add(cover);
            }
            totalCovers += bestStack.size();
        }

        return new HolesCoversProblemSolution(totalHeight, totalCovers, assignments);
    }

    private static ArrayList<Cover> findBestStackForHole(Hole hole, ArrayList<Cover> availableCovers,
                                                         ArrayList<Cover> usedCovers,
                                                         boolean maximizeHeight, boolean maximizeCount) {
        ArrayList<Cover> bestStack = new ArrayList<>();
        exploreStacks(hole, availableCovers, new ArrayList<>(), bestStack, usedCovers, maximizeHeight, maximizeCount);
        return bestStack;
    }

    private static void exploreStacks(Hole hole, ArrayList<Cover> availableCovers,
                                      ArrayList<Cover> currentStack, ArrayList<Cover> bestStack,
                                      ArrayList<Cover> usedCovers,
                                      boolean maximizeHeight, boolean maximizeCount) {
        // Check if current stack covers the hole
        if (!currentStack.isEmpty()) {
            Cover bottomCover = currentStack.getFirst();
            Cover topCover = currentStack.getLast();

            // Valid solution: bottom covers the hole AND top is a disk (internal radius = 0)
            if (bottomCover.externalRadius() >= hole.radius() && topCover.internalRadius() == 0) {
                if (isBetterStack(currentStack, bestStack, maximizeHeight, maximizeCount)) {
                    bestStack.clear();
                    bestStack.addAll(currentStack);
                }
            }
        }

        // Try adding each available cover
        for (Cover cover : availableCovers) {
            // Skip if cover is already used
            if (usedCovers.contains(cover) || currentStack.contains(cover)) {
                continue;
            }

            boolean canPlace = false;

            if (currentStack.isEmpty()) {
                // First cover - no constraints on placement
                canPlace = true;
            } else {
                // Subsequent covers: outer radius must be < previous cover's inner radius
                Cover topCover = currentStack.getLast();
                canPlace = cover.externalRadius() < topCover.internalRadius();
            }

            if (canPlace) {
                currentStack.add(cover);
                exploreStacks(hole, availableCovers, currentStack, bestStack, usedCovers, maximizeHeight,
                        maximizeCount);
                currentStack.removeLast();
            }
        }
    }

    private static boolean isBetterStack(ArrayList<Cover> candidate, ArrayList<Cover> current,
                                         boolean maximizeHeight, boolean maximizeCount) {
        if (current.isEmpty()) {
            return true;
        }

        int candidateHeight = candidate.stream().mapToInt(Cover::height).sum();
        int currentHeight = current.stream().mapToInt(Cover::height).sum();
        int candidateCount = candidate.size();
        int currentCount = current.size();

        // Primary criterion: height
        if (candidateHeight != currentHeight) {
            return maximizeHeight ? candidateHeight > currentHeight : candidateHeight < currentHeight;
        }

        // Secondary criterion: count (when heights are equal)
        if (candidateCount != currentCount) {
            return maximizeCount ? candidateCount > currentCount : candidateCount < currentCount;
        }

        return false;
    }


}
