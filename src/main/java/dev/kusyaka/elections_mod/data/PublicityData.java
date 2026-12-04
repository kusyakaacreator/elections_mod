package dev.kusyaka.elections_mod.data;

import java.util.List;

/** Server-authoritative catalogue of publicity actions and their possible approval effects. */
public final class PublicityData {
    public record Action(String translationKey, int minimumChange, int maximumChange) {
        public int roll(java.util.Random random) {
            return minimumChange + random.nextInt(maximumChange - minimumChange + 1);
        }
    }

    private static final int[][] DAILY_EFFECTS = {
            {-2, 3}, {-3, 1}, {-1, 4}, {-4, 1}, {-1, 3}, {-2, 2}, {-3, 4}, {-1, 2}, {-4, 2}, {-1, 4}
    };
    private static final int[][] CAMPAIGN_EFFECTS = {
            {-3, 4}, {-4, 1}, {-2, 5}, {-5, 1}, {-1, 4}, {-2, 3}, {-3, 5}, {-1, 4}, {-4, 3}, {-1, 5}
    };

    private static final List<Action> DAILY = build("daily", 50, DAILY_EFFECTS);
    private static final List<Action> CAMPAIGN = build("campaign", 30, CAMPAIGN_EFFECTS);

    private static List<Action> build(String category, int count, int[][] effects) {
        java.util.ArrayList<Action> result = new java.util.ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            int[] range = effects[(i * 7 + i / 3) % effects.length];
            result.add(new Action("publicity.elections_mod." + category + "." + i, range[0], range[1]));
        }
        return List.copyOf(result);
    }

    public static int size(boolean campaign) { return campaign ? CAMPAIGN.size() : DAILY.size(); }
    public static Action get(boolean campaign, int index) {
        List<Action> actions = campaign ? CAMPAIGN : DAILY;
        if (index < 0 || index >= actions.size()) throw new IndexOutOfBoundsException("Invalid publicity action: " + index);
        return actions.get(index);
    }

    private PublicityData() {}
}
