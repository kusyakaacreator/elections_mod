package dev.kusyaka.elections_mod.world;

import java.util.Arrays;

/** Proportional parliamentary seat allocation using the largest-remainder method. */
public final class ParliamentMath {
    private ParliamentMath() {}

    public static int[] apportionSeats(double[] shares, int totalSeats) {
        if (shares == null || shares.length == 0) return new int[0];
        if (totalSeats < 1) throw new IllegalArgumentException("totalSeats must be positive");
        double total = 0.0;
        for (double share : shares) {
            if (!Double.isFinite(share) || share < 0.0) throw new IllegalArgumentException("Shares must be finite and non-negative");
            total += share;
        }
        if (total <= 0.0) {
            int[] equal = new int[shares.length];
            for (int i = 0; i < totalSeats; i++) equal[i % equal.length]++;
            return equal;
        }
        int[] seats = new int[shares.length];
        double[] remainders = new double[shares.length];
        int assigned = 0;
        for (int i = 0; i < shares.length; i++) {
            double exact = shares[i] / total * totalSeats;
            seats[i] = (int)Math.floor(exact);
            remainders[i] = exact - seats[i];
            assigned += seats[i];
        }
        Integer[] order = new Integer[shares.length];
        for (int i = 0; i < order.length; i++) order[i] = i;
        Arrays.sort(order, (a, b) -> {
            int byRemainder = Double.compare(remainders[b], remainders[a]);
            return byRemainder != 0 ? byRemainder : Integer.compare(a, b);
        });
        for (int i = 0; i < totalSeats - assigned; i++) seats[order[i % order.length]]++;
        return seats;
    }
}
