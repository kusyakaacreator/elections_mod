package dev.kusyaka.elections_mod.world;

import dev.kusyaka.elections_mod.data.PoliticalData;

import java.time.LocalDate;
import java.util.List;

/** Historical scenario calendar for optional 1% independence referendums. */
public final class ReferendumEventData {
    private ReferendumEventData() {}

    public record Event(PoliticalData.Nation hostNation, String regionId, LocalDate date, boolean mandatory) {
        public Event(PoliticalData.Nation hostNation, String regionId, LocalDate date) {
            this(hostNation, regionId, date, false);
        }
        public Event {
            if (hostNation == null || regionId == null || regionId.isBlank() || date == null) {
                throw new IllegalArgumentException("Referendum event fields must be present");
            }
        }
    }

    private static final List<Event> EVENTS = List.of(
            new Event(PoliticalData.Nation.YUGOSLAVIA, "montenegro", LocalDate.of(2006, 5, 21), true),
            new Event(PoliticalData.Nation.RUSSIA, "dagestan", LocalDate.of(2007, 4, 1)),
            new Event(PoliticalData.Nation.RUSSIA, "yakutia", LocalDate.of(2008, 4, 1)),
            new Event(PoliticalData.Nation.RUSSIA, "bashkortostan", LocalDate.of(2011, 4, 1)),
            new Event(PoliticalData.Nation.PAPUA_NEW_GUINEA, "bougainville", LocalDate.of(2009, 6, 1)),
            new Event(PoliticalData.Nation.ISRAEL, "palestine", LocalDate.of(2012, 6, 1)),
            new Event(PoliticalData.Nation.UNITED_KINGDOM, "wales", LocalDate.of(2014, 3, 1)),
            new Event(PoliticalData.Nation.UNITED_KINGDOM, "scotland", LocalDate.of(2014, 7, 1)),
            new Event(PoliticalData.Nation.UNITED_KINGDOM, "northern_ireland", LocalDate.of(2014, 11, 1)),
            new Event(PoliticalData.Nation.USA, "texas", LocalDate.of(2014, 6, 1)),
            new Event(PoliticalData.Nation.CANADA, "quebec", LocalDate.of(2016, 10, 1)),
            new Event(PoliticalData.Nation.UKRAINE, "ruthenia", LocalDate.of(2008, 6, 1))
    );

    public static List<Event> forNation(PoliticalData.Nation nation) {
        return EVENTS.stream().filter(event -> event.hostNation() == nation).toList();
    }

    public static List<Event> all() { return EVENTS; }

    /** User-specified 1% roll, exposed for deterministic testing. */
    public static boolean roll(RandomSource random) {
        return random.nextInt(100) == 0;
    }

    @FunctionalInterface
    public interface RandomSource { int nextInt(int bound); }
}
