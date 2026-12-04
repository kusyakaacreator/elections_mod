package dev.kusyaka.elections_mod.world;

import java.util.Arrays;

/** Proportional parliamentary seat allocation using the largest-remainder method. */
public final class ParliamentMath {
    private ParliamentMath() {}

    public static int[] apportionSeats(double[] shares, int totalSeats) {
        return apportionSeats(shares, totalSeats, dev.kusyaka.elections_mod.data.NationElectionData.Allocation.PROPORTIONAL);
    }

    /**
     * Aggregate seat model. MIXED and MAJORITARIAN_PROXY approximate constituency effects
     * from national vote shares because the game does not yet model local districts.
     */
    public static int[] apportionSeats(double[] shares, int totalSeats,
            dev.kusyaka.elections_mod.data.NationElectionData.Allocation allocation) {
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
        if (allocation != dev.kusyaka.elections_mod.data.NationElectionData.Allocation.PROPORTIONAL) {
            double[] constituencyWeights = new double[shares.length];
            double weightedTotal = 0.0;
            double exponent = allocation == dev.kusyaka.elections_mod.data.NationElectionData.Allocation.MIXED ? 1.65 : 2.15;
            for (int i = 0; i < shares.length; i++) {
                constituencyWeights[i] = Math.pow(shares[i] / total, exponent);
                weightedTotal += constituencyWeights[i];
            }
            if (allocation == dev.kusyaka.elections_mod.data.NationElectionData.Allocation.MAJORITARIAN_PROXY) {
                shares = constituencyWeights;
                total = weightedTotal;
            } else {
                int proportionalSeats = totalSeats / 2;
                int constituencySeats = totalSeats - proportionalSeats;
                int[] proportional = apportionSeats(shares, proportionalSeats,
                        dev.kusyaka.elections_mod.data.NationElectionData.Allocation.PROPORTIONAL);
                int[] constituency = apportionSeats(constituencyWeights, constituencySeats,
                        dev.kusyaka.elections_mod.data.NationElectionData.Allocation.PROPORTIONAL);
                for (int i = 0; i < proportional.length; i++) proportional[i] += constituency[i];
                return proportional;
            }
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
