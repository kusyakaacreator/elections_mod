package dev.kusyaka.elections_mod.world;

public final class ParliamentMathTest {
    public static void main(String[] args) {
        verify(new double[]{0.42, 0.36, 0.22}, 180);
        verify(new double[]{0.55, 0.25, 0.12, 0.08}, 350);
        verify(new double[]{0.0, 0.0, 0.0}, 120);
    }
    private static void verify(double[] shares, int seats) {
        int[] result = ParliamentMath.apportionSeats(shares, seats);
        int total = 0;
        for (int value : result) {
            if (value < 0) throw new AssertionError("Negative seats");
            total += value;
        }
        if (total != seats) throw new AssertionError("Expected " + seats + " seats, got " + total);
    }
}
