package com.tiers.profile.api;

import com.google.gson.JsonObject;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TierProfileNormalizerTest {
    private static final String KRTIERS_EXAMPLE = """
            {
              "uuid":"9e8f378185f545d98ccae7219b5281ce",
              "discord_id":907565029539315700,
              "username":"sntp",
              "sword_tier":"HT1", "axe_tier":"HT2", "pot_tier":"LT1",
              "npot_tier":"HT2", "uhc_tier":"LT1", "smp_tier":"HT1",
              "cpvp_tier":"HT3", "mace_tier":"HT1",
              "peak_sword_tier":"HT1", "peak_axe_tier":"HT2", "peak_pot_tier":"LT1",
              "peak_npot_tier":"HT2", "peak_uhc_tier":"LT1", "peak_smp_tier":"HT1",
              "peak_cpvp_tier":"HT3", "peak_mace_tier":"HT1",
              "retired_sword_tier":null, "retired_axe_tier":null,
              "retired_pot_tier":null, "retired_npot_tier":null,
              "retired_uhc_tier":null, "retired_smp_tier":null,
              "retired_cpvp_tier":null, "retired_mace_tier":null,
              "sword_score":60, "axe_score":30, "pot_score":45,
              "npot_score":30, "uhc_score":45, "smp_score":60,
              "cpvp_score":10, "mace_score":60,
              "sword_rank":1, "axe_rank":4, "pot_rank":2,
              "npot_rank":4, "uhc_rank":3, "smp_rank":1, "cpvp_rank":74, "mace_rank":1,
              "total_points":340, "points":340, "total_score":340,
              "combat_tier":"Legend", "global_rank":1
            }
            """;

    @Test
    void normalizesEightFlatKRTiersModes() {
        JsonObject player = TierProfileNormalizer.normalize(KRTIERS_EXAMPLE);
        assertEquals("sntp", player.get("name").getAsString());
        assertEquals(340, player.get("points").getAsInt());
        assertEquals(1, player.get("overall").getAsInt());
        assertEquals("907565029539315700", player.get("discord_id").getAsString());

        JsonObject rankings = player.getAsJsonObject("rankings");
        assertEquals(8, rankings.size());
        assertFalse(rankings.has("vanilla"));
        assertTier(rankings, "sword", 1, 0);
        assertTier(rankings, "axe", 2, 0);
        assertTier(rankings, "pot", 1, 1);
        assertTier(rankings, "nethop", 2, 0);
        assertTier(rankings, "uhc", 1, 1);
        assertTier(rankings, "smp", 1, 0);
        assertTier(rankings, "crystal", 3, 0);
        assertTier(rankings, "mace", 1, 0);
        assertFalse(rankings.getAsJsonObject("sword").get("retired").getAsBoolean());
        assertEquals(1, rankings.getAsJsonObject("sword").get("peak_tier").getAsInt());
        // sword_rank = 1 is a leaderboard position, not tier pos.
        assertEquals(0, rankings.getAsJsonObject("sword").get("pos").getAsInt());
    }

    @Test
    void missingActiveTiersDoNotCreateFakeRankings() {
        JsonObject result = TierProfileNormalizer.normalize("""
                {"username":"unranked","global_rank":-1,
                 "sword_tier":null,"peak_sword_tier":"HT1","retired_sword_tier":null}
                """);
        assertTrue(result.getAsJsonObject("rankings").isEmpty());
    }

    @Test
    void retiredTierIsUsedOnlyWhenNoCurrentTierExists() {
        JsonObject rankings = TierProfileNormalizer.normalize("""
                {"username":"retiredPlayer","sword_tier":null,
                 "retired_sword_tier":"LT2","peak_sword_tier":"HT1",
                 "axe_tier":"HT3","retired_axe_tier":"HT1"}
                """).getAsJsonObject("rankings");
        assertTier(rankings, "sword", 2, 1);
        assertTrue(rankings.getAsJsonObject("sword").get("retired").getAsBoolean());
        assertTier(rankings, "axe", 3, 0);
        assertFalse(rankings.getAsJsonObject("axe").get("retired").getAsBoolean());
    }

    @Test
    void originalNestedRankingFormatStillWorks() {
        JsonObject rankings = TierProfileNormalizer.normalize("""
                {"name":"sample","points":30,"rankings":{
                 "sword":{"tier":2,"pos":0,"peak_tier":2,"peak_pos":0}
                }}
                """).getAsJsonObject("rankings");
        assertTier(rankings, "sword", 2, 0);
    }

    @Test
    void unrelatedResponseIsNotMistakenForAnUnrankedPlayer() {
        assertThrows(IllegalArgumentException.class,
                () -> TierProfileNormalizer.normalize("{\"message\":\"access denied\"}"));
    }

    private static void assertTier(JsonObject rankings, String name, int expectedTier, int expectedPos) {
        JsonObject entry = rankings.getAsJsonObject(name);
        assertNotNull(entry, "Missing " + name);
        assertEquals(expectedTier, entry.get("tier").getAsInt(), name);
        assertEquals(expectedPos, entry.get("pos").getAsInt(), name);
    }
}
