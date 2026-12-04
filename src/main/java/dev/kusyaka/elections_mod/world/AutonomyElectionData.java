package dev.kusyaka.elections_mod.world;

import dev.kusyaka.elections_mod.data.PoliticalData;

import java.util.Arrays;
import java.util.Optional;

/** Static mapping for the three autonomous regions represented in the 0.6.2 simulation. */
public final class AutonomyElectionData {
    private AutonomyElectionData() {}

    public enum Region {
        CRIMEA("crimea", PoliticalData.Nation.UKRAINE, 5, PoliticalData.Nation.CRIMEA),
        GAGAUZIA("gagauzia", PoliticalData.Nation.MOLDOVA, 4, PoliticalData.Nation.GAGAUZIA),
        VOJVODINA("vojvodina", PoliticalData.Nation.SERBIA, 4, PoliticalData.Nation.VOJVODINA),
        VOJVODINA_YUGOSLAVIA("vojvodina", PoliticalData.Nation.YUGOSLAVIA, 4, PoliticalData.Nation.VOJVODINA);

        private final String id;
        private final PoliticalData.Nation hostNation;
        private final int intervalYears;
        private final PoliticalData.Nation independentNation;

        Region(String id, PoliticalData.Nation hostNation, int intervalYears,
               PoliticalData.Nation independentNation) {
            this.id = id;
            this.hostNation = hostNation;
            this.intervalYears = intervalYears;
            this.independentNation = independentNation;
        }

        public String id() { return id; }
        public PoliticalData.Nation hostNation() { return hostNation; }
        public int intervalYears() { return intervalYears; }
        public PoliticalData.Nation independentNation() { return independentNation; }
    }

    public static Optional<Region> forHostNation(PoliticalData.Nation nation) {
        return Arrays.stream(Region.values()).filter(region -> region.hostNation() == nation).findFirst();
    }

    public static Optional<Region> forId(String id) {
        if (id == null || id.isBlank()) return Optional.empty();
        return Arrays.stream(Region.values()).filter(region -> region.id().equals(id)).findFirst();
    }

    public static Optional<Region> forIndependentNation(PoliticalData.Nation nation) {
        return Arrays.stream(Region.values()).filter(region -> region.independentNation() == nation).findFirst();
    }
}
