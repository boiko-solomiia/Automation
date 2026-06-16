package ua.kma;

public class MarkCalculator {
    public String calculateMark(int a) {
        if (a > 100 || a < 0) throw new IllegalArgumentException("Invalid input. Mark must be between 0 and 100");
        if (a >= 91) return "A";
        if (a >= 81) return "B";
        if (a >= 71) return "C";
        if (a >= 61) return "D";
        return "F";
    }

    public boolean checkPassed(int a) {
        if (a > 100 || a < 0) throw new IllegalArgumentException("Invalid input. Mark must be between 0 and 100");
        return a > 60;
    }

}
