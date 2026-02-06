package holesCoversProblem;

import java.util.ArrayList;

public record HolesCoversProblemSolution(int sumHeight, int sumCoversUsed, ArrayList<Assignment> assignments) {
    public record Assignment(Hole hole, ArrayList<Cover> covers) {
    }
}
