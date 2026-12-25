import java.util.*;

public class CheckDimensions {
    public static void main(String[] args) {
        String[][] rawArrows = {
            {"R 0.75, C 0.25", "I 0.75, A 0.25", "I 0.70, S 0.30", "R 0.70, E 0.30"},
            {"C 0.75, E 0.25", "A 0.75, S 0.25", "C 0.80, R 0.20", "A 0.70, I 0.30"},
            {"E 0.75, C 0.25", "S 0.75, C 0.25", "S 0.75, I 0.25", "E 0.70, A 0.30"},
            {"I 0.70, R 0.30", "A 0.75, S 0.25", "I 0.70, C 0.30", "A 0.75, E 0.25"},
            {"C 0.75, E 0.25", "R 0.75, I 0.25", "R 0.70, E 0.30", "C 0.75, S 0.25"},
            {"S 0.75, A 0.25", "I 0.75, C 0.25", "S 0.70, E 0.30", "I 0.70, A 0.30"},
            {"A 0.75, I 0.25", "E 0.75, S 0.25", "E 0.70, C 0.30", "A 0.70, S 0.30"},
            {"C 0.75, A 0.25", "I 0.75, E 0.25", "C 0.75, R 0.25", "I 0.70, S 0.30"},
            {"E 0.75, C 0.25", "R 0.75, I 0.25", "R 0.70, C 0.30", "E 0.75, S 0.25"},
            {"A 0.75, I 0.25", "S 0.75, I 0.25", "A 0.70, R 0.30", "S 0.70, E 0.30"},
            {"I 0.75, C 0.25", "E 0.75, A 0.25", "I 0.70, A 0.30", "E 0.75, S 0.25"},
            {"S 0.75, E 0.25", "C 0.75, R 0.25", "C 0.70, I 0.30", "S 0.70, A 0.30"}
        };

        Map<String, Integer> primaryCount = new HashMap<>();
        Map<String, Integer> secondaryCount = new HashMap<>();
        Set<String> allDims = new TreeSet<>();

        for (int q = 0; q < rawArrows.length; q++) {
            for (int opt = 0; opt < rawArrows[q].length; opt++) {
                String[] parts = rawArrows[q][opt].split(", ");
                String pDim = parts[0].split(" ")[0];
                String sDim = parts[1].split(" ")[0];
                primaryCount.put(pDim, primaryCount.getOrDefault(pDim, 0) + 1);
                secondaryCount.put(sDim, secondaryCount.getOrDefault(sDim, 0) + 1);
                allDims.add(pDim);
                allDims.add(sDim);
            }
        }

        System.out.println("All dimensions present: " + allDims);
        System.out.println("Primary distribution across 48 options: " + primaryCount);
        System.out.println("Secondary distribution across 48 options: " + secondaryCount);
    }
}
