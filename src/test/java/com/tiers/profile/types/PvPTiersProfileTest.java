package com.tiers.profile.types;

import com.tiers.misc.Mode;
import com.tiers.profile.Status;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PvPTiersProfileTest {
    @Test
    void netheritePotRankingIsShown() {
        PvPTiersProfile profile = new PvPTiersProfile("""
                {"name":"sample","region":"NA","points":44,"overall":1,"rankings":{
                 "neth_pot":{"tier":1,"pos":1,"peak_tier":1,"peak_pos":1,"attained":1687836740,"retired":false}
                }}
                """);

        assertEquals(Status.READY, profile.getGameMode(Mode.PVPTIERS_NETH_POT).status);
    }
}
