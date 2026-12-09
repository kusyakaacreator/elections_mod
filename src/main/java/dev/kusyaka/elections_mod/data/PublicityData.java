package dev.kusyaka.elections_mod.data;

import java.util.List;

/** Server-authoritative catalogue of daily, civic-promise, initiative and election publicity. */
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
    private static final int[][] PROMISE_EFFECTS = {
            {-2, 5}, {-3, 4}, {-1, 6}, {-3, 2}, {-2, 5}, {-4, 3}
    };
    private static final int[][] INITIATIVE_EFFECTS = {
            {-2, 6}, {-3, 5}, {-1, 7}, {-4, 3}, {-2, 6}, {-3, 4}
    };

    private static final List<Action> DAILY = build("daily", 50, DAILY_EFFECTS);
    private static final List<Action> PROMISES = build("promises", 12, PROMISE_EFFECTS);
    private static final List<Action> INITIATIVES = build("initiatives", 12, INITIATIVE_EFFECTS);
    private static final List<Action> CAMPAIGN = build("campaign", 30, CAMPAIGN_EFFECTS);

    private static List<Action> build(String category, int count, int[][] effects) {
        java.util.ArrayList<Action> result = new java.util.ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            int[] range = effects[(i * 7 + i / 3) % effects.length];
            result.add(new Action("publicity.elections_mod." + category + "." + i, range[0], range[1]));
        }
        return List.copyOf(result);
    }

    /** false = the daily-PR catalog (daily, promises and initiatives); true = election campaign. */
    public static int size(boolean campaign) { return campaign ? CAMPAIGN.size() : DAILY.size() + PROMISES.size() + INITIATIVES.size(); }

    public static Action get(boolean campaign, int index) {
        if (campaign) return getFrom(CAMPAIGN, index);
        if (index < DAILY.size()) return getFrom(DAILY, index);
        index -= DAILY.size();
        if (index < PROMISES.size()) return getFrom(PROMISES, index);
        index -= PROMISES.size();
        return getFrom(INITIATIVES, index);
    }

    private static Action getFrom(List<Action> list, int index) {
        if (index < 0 || index >= list.size()) throw new IndexOutOfBoundsException("Invalid publicity action: " + index);
        return list.get(index);
    }

    public static String category(boolean campaign, int index) {
        if (campaign) { getFrom(CAMPAIGN, index); return "campaign"; }
        if (index < DAILY.size() && index >= 0) return "daily";
        if (index < DAILY.size() + PROMISES.size() && index >= DAILY.size()) return "promises";
        if (index >= DAILY.size() + PROMISES.size() && index < size(false)) return "initiatives";
        throw new IndexOutOfBoundsException("Invalid publicity action: " + index);
    }

    private PublicityData() {}
}
