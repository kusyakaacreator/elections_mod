package dev.kusyaka.elections_mod.world;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class UsElectionRulesTest {
    @Test void ideologyMapsToExactlyOneOfTheTwoPartyCamps() {
        assertEquals(UsElectionRules.Camp.DEMOCRAT, UsElectionRules.camp("democrat_moderate"));
        assertEquals(UsElectionRules.Camp.DEMOCRAT, UsElectionRules.camp("democrat_progressive"));
        assertEquals(UsElectionRules.Camp.REPUBLICAN, UsElectionRules.camp("republican_conservative"));
        assertEquals(UsElectionRules.Camp.REPUBLICAN, UsElectionRules.camp("republican_libertarian"));
        assertEquals(UsElectionRules.Camp.NONE, UsElectionRules.camp("liberalism"));
    }
    @Test void fallbackIdeologiesAreOneDemocratAndOneRepublican() {
        assertEquals("democrat_moderate", UsElectionRules.defaultIdeology(UsElectionRules.Camp.DEMOCRAT));
        assertEquals("republican_conservative", UsElectionRules.defaultIdeology(UsElectionRules.Camp.REPUBLICAN));
    }
}
