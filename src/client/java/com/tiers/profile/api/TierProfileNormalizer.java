package com.tiers.profile.api;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.Locale;

/**
 * Convert provider-specific player responses to the schema consumed by SuperProfile.
 * Fields not published by a provider are optional. Never invent a tier or ranking.
 */
public final class TierProfileNormalizer {
    // KRTiers publishes one flat set of fields for each of these eight game modes.
    // Their *_rank values are leaderboard positions, NOT high/low tier positions.
    private static final String[] KRTIERS_MODES = {
            "sword", "axe", "pot", "npot", "uhc", "smp", "cpvp", "mace"
    };

    private TierProfileNormalizer() {}

    public static JsonObject normalize(String body) {
        JsonElement root = JsonParser.parseString(body);
        if (!root.isJsonObject()) throw new IllegalArgumentException("Expected player JSON object");
        JsonObject player = root.getAsJsonObject();
        if (player.has("error") && !player.get("error").isJsonNull()) {
            JsonElement error = player.get("error");
            if (error.isJsonObject() || error.isJsonArray()
                    || !error.getAsString().isBlank() && !"false".equalsIgnoreCase(error.getAsString()))
                throw new IllegalArgumentException("Provider returned an error");
        }
        for (String wrapper : new String[]{"data", "player", "profile", "result"}) {
            JsonObject nested = object(player, wrapper);
            if (nested != null && (first(player, "rankings", "tiers", "gamemodes", "gameModes", "modes", "gamemodeProfiles", "profiles") == null
                    || first(nested, "rankings", "tiers", "gamemodes", "gameModes", "modes", "gamemodeProfiles", "profiles") != null))
                player = nested;
        }

        JsonElement rawRankings = first(player, "rankings", "tiers", "gamemodes", "gameModes", "modes", "gamemodeProfiles", "profiles", "allTimeRankings", "all_time_rankings");
        boolean flatKRTiers = rawRankings == null || rawRankings.isJsonNull();
        if (flatKRTiers && !hasFlatKRTiersFields(player))
            throw new IllegalArgumentException("No supported ranking collection in player response");

        JsonObject normalized = new JsonObject();
        normalized.addProperty("name", string(player, "name", "username", "ign", "minecraftName", "playerName", "nickname", "minecraft_username", "uuid"));
        normalized.addProperty("region", stringOrDefault(player, "Unknown", "region", "country", "serverRegion"));
        normalized.addProperty("points", integer(player, 0, "points", "totalPoints", "total_points", "score"));
        normalized.addProperty("overall", integer(player, -1, "overall", "overallRank", "globalRank", "global_rank", "rank", "globalLeaderboardRank"));
        JsonElement discord = first(player, "discord_id", "discordId");
        if (discord != null && !discord.isJsonNull()) normalized.add("discord_id", discord);

        JsonObject rankings = new JsonObject();
        if (flatKRTiers) {
            rankings = flatKRTiersRankings(player);
        } else if (rawRankings.isJsonObject()) {
            for (var entry : rawRankings.getAsJsonObject().entrySet()) {
                JsonObject tier = ranking(entry.getValue());
                if (tier != null) rankings.add(normalizeMode(entry.getKey()), tier);
            }
        } else if (rawRankings.isJsonArray()) {
            for (JsonElement item : rawRankings.getAsJsonArray()) {
                if (!item.isJsonObject()) continue;
                JsonObject record = item.getAsJsonObject();
                JsonElement mode = first(record, "gamemode", "mode", "slug", "kit", "name");
                String modeName = modeName(mode);
                if (modeName == null) continue;
                JsonObject tier = ranking(record);
                if (tier != null) rankings.add(normalizeMode(modeName), tier);
            }
        } else {
            throw new IllegalArgumentException("Unsupported ranking collection type");
        }
        normalized.add("rankings", rankings);
        return normalized;
    }

    /**
     * Recognizes KRTiers' flat response, e.g. sword_tier=HT1,
     * peak_sword_tier=LT1, retired_sword_tier=null.
     * A known field with a null value is valid (unranked player).
     */
    private static boolean hasFlatKRTiersFields(JsonObject player) {
        for (String mode : KRTIERS_MODES) {
            if (player.has(mode + "_tier")
                    || player.has("peak_" + mode + "_tier")
                    || player.has("retired_" + mode + "_tier"))
                return true;
        }
        return false;
    }

    private static JsonObject flatKRTiersRankings(JsonObject player) {
        JsonObject rankings = new JsonObject();
        for (String mode : KRTIERS_MODES) {
            JsonElement current = first(player, mode + "_tier");
            JsonElement retiredTier = first(player, "retired_" + mode + "_tier");
            boolean retired = false;

            // Only use a retired rank if no active rank exists.
            // A peak alone is historical and must not be fabricated as current.
            if (emptyTier(current)) {
                if (emptyTier(retiredTier)) continue;
                current = retiredTier;
                retired = true;
            }

            JsonObject input = new JsonObject();
            input.add("tier", current);
            JsonElement peak = first(player, "peak_" + mode + "_tier");
            if (!emptyTier(peak)) input.add("peak_tier", peak);
            if (retired) input.addProperty("retired", true);

            JsonObject converted = ranking(input);
            if (converted != null) rankings.add(normalizeMode(mode), converted);
        }
        return rankings;
    }

    private static boolean emptyTier(JsonElement value) {
        return value == null || value.isJsonNull()
                || value.isJsonPrimitive() && value.getAsString().isBlank();
    }

    private static JsonObject ranking(JsonElement value) {
        if (value == null || value.isJsonNull()) return null;
        JsonObject entry;
        if (value.isJsonObject()) entry = value.getAsJsonObject();
        else { entry = new JsonObject(); entry.add("tier", value); }

        JsonElement current = first(entry, "currentTier", "current_tier", "current", "tier", "code", "placement");
        if (current == null || current.isJsonNull()) return null;
        TierValue tier = parseTier(current, first(entry, "pos", "position", "tierPosition", "tier_position"));
        if (tier == null) return null;

        TierValue peak = parseTier(first(entry, "peakTier", "peak_tier", "peak", "peakCode"),
                first(entry, "peak_pos", "peakPos", "peakPosition"));
        if (peak == null) peak = tier;
        JsonObject result = new JsonObject();
        result.addProperty("tier", tier.number());
        result.addProperty("pos", tier.pos());
        result.addProperty("peak_tier", peak.number());
        result.addProperty("peak_pos", peak.pos());
        JsonObject innerTier = current.isJsonObject() ? current.getAsJsonObject() : null;
        boolean retiredInCode = current.isJsonPrimitive() && current.getAsString().toUpperCase(Locale.ROOT).startsWith("RHT")
                || current.isJsonPrimitive() && current.getAsString().toUpperCase(Locale.ROOT).startsWith("RLT");
        result.addProperty("retired", retiredInCode || bool(entry, "retired", "isRetired")
                || innerTier != null && bool(innerTier, "retired", "isRetired"));
        result.addProperty("attained", unixTimestamp(first(entry, "attained", "attainedAt", "updatedAt", "lastUpdated", "createdAt")));
        return result;
    }

    private static TierValue parseTier(JsonElement tier, JsonElement pos) {
        if (tier == null || tier.isJsonNull()) return null;
        if (tier.isJsonObject()) {
            JsonObject obj = tier.getAsJsonObject();
            JsonElement nested = first(obj, "tierNumber", "number", "tier", "level", "code", "name");
            JsonElement position = first(obj, "tierPosition", "position", "pos", "high", "type");
            return parseTier(nested, position == null ? pos : position);
        }
        if (!tier.isJsonPrimitive()) return null;
        String literal = tier.getAsString().trim().toUpperCase(Locale.ROOT).replace("-", "").replace("_", "");
        literal = literal.replaceFirst("^R(?=[HL]T)", "");
        String number = literal.replaceAll("[^0-9]", "");
        if (number.isEmpty()) return null;
        int tierNum;
        try { tierNum = Integer.parseInt(number); } catch (NumberFormatException ignored) { return null; }
        if (tierNum < 1 || tierNum > 5) return null;
        int position = literal.startsWith("HT") || literal.startsWith("HIGH") ? 0 : literal.startsWith("LT") || literal.startsWith("LOW") ? 1 : position(pos);
        return new TierValue(tierNum, position);
    }

    private static int position(JsonElement value) {
        if (value == null || value.isJsonNull()) return 1;
        String s = value.getAsString().toLowerCase(Locale.ROOT);
        return s.equals("0") || s.equals("high") || s.equals("h") || s.equals("true") ? 0 : 1;
    }

    private static String modeName(JsonElement mode) {
        if (mode == null || mode.isJsonNull()) return null;
        if (mode.isJsonObject()) return string(mode.getAsJsonObject(), "slug", "name", "key", "id");
        return mode.isJsonPrimitive() ? mode.getAsString() : null;
    }

    private static String normalizeMode(String mode) {
        String m = mode.toLowerCase(Locale.ROOT).trim().replace('-', '_').replace(' ', '_');
        return switch (m) {
            case "netherite_pot", "neth_pot", "netheritepot", "nethop", "npot" -> "nethop";
            case "crystal_pvp", "cpvp" -> "crystal";
            case "diamond_vanilla", "diamond_crystal" -> "dia_crystal";
            case "diamond_smp" -> "dia_smp";
            default -> m;
        };
    }

    private static JsonObject object(JsonObject obj, String key) {
        return obj.has(key) && obj.get(key).isJsonObject() ? obj.getAsJsonObject(key) : null;
    }

    private static JsonElement first(JsonObject obj, String... keys) {
        for (String key : keys) if (obj.has(key)) return obj.get(key);
        return null;
    }

    private static String string(JsonObject obj, String... keys) { return stringOrDefault(obj, "Unknown", keys); }

    private static String stringOrDefault(JsonObject obj, String fallback, String... keys) {
        JsonElement element = first(obj, keys);
        return element != null && element.isJsonPrimitive() ? element.getAsString() : fallback;
    }

    private static int integer(JsonObject obj, int fallback, String... keys) {
        JsonElement value = first(obj, keys);
        if (value == null || value.isJsonNull()) return fallback;
        try { return value.getAsInt(); } catch (RuntimeException ignored) { return fallback; }
    }

    private static boolean bool(JsonObject obj, String... keys) {
        JsonElement value = first(obj, keys);
        if (value == null || value.isJsonNull()) return false;
        return "true".equalsIgnoreCase(value.getAsString()) || "1".equals(value.getAsString());
    }

    private static long unixTimestamp(JsonElement value) {
        if (value == null || value.isJsonNull()) return 0L;
        try {
            String raw = value.getAsString();
            if (raw.matches("\\d+")) {
                long parsed = Long.parseLong(raw);
                return parsed > 100_000_000_000L ? parsed / 1000L : parsed;
            }
            return Instant.parse(raw).getEpochSecond();
        } catch (RuntimeException ignored) {
            try { return OffsetDateTime.parse(value.getAsString()).toEpochSecond(); }
            catch (RuntimeException ignoredAgain) { return 0L; }
        }
    }

    private record TierValue(int number, int pos) {}
}
