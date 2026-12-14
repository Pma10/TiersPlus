package com.tiers.profile.types;

import com.tiers.misc.Mode;
import com.tiers.profile.Status;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MCTiersProfileTest {
    @Test
    void spearRankingIsShown() {
        MCTiersProfile profile = new MCTiersProfile("""
                {"name":"sample","region":"EU","points":5,"overall":55467,"rankings":{
                 "spear":{"tier":5,"pos":0,"peak_tier":5,"peak_pos":0,"attained":1797265356,"retired":false}
                }}
                """);

        assertEquals(Status.READY, profile.getGameMode(Mode.MCTIERS_SPEAR).status);
    }

    @Test
    void missingSpearRankingIsUnranked() {
        MCTiersProfile profile = new MCTiersProfile("""
                {"name":"sample","region":"EU","points":0,"overall":1,"rankings":{}}
                """);

        assertEquals(Status.NOT_EXISTING, profile.getGameMode(Mode.MCTIERS_SPEAR).status);
    }
}
