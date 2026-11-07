package com.tiers.profile.types;

import com.tiers.misc.Mode;
import com.tiers.profile.GameMode;

/** Korea TierList provider. Uses UUID lookup with the same normalized profile pipeline. */
public class KRTiersProfile extends SuperProfile {
    public KRTiersProfile(String apiUrl, String uuid, String extra) {
        super();
        addGamemodes();
        buildRequest(apiUrl, uuid, extra);
    }

    public KRTiersProfile(String json) {
        super();
        addGamemodes();
        parseJson(json);
    }

    private void addGamemodes() {
        gameModes.add(new GameMode(Mode.KRTIERS_VANILLA, "vanilla"));
        gameModes.add(new GameMode(Mode.KRTIERS_UHC, "uhc"));
        gameModes.add(new GameMode(Mode.KRTIERS_POT, "pot"));
        gameModes.add(new GameMode(Mode.KRTIERS_NETH_OP, "nethop"));
        gameModes.add(new GameMode(Mode.KRTIERS_SMP, "smp"));
        gameModes.add(new GameMode(Mode.KRTIERS_SWORD, "sword"));
        gameModes.add(new GameMode(Mode.KRTIERS_AXE, "axe"));
        gameModes.add(new GameMode(Mode.KRTIERS_MACE, "mace"));
        gameModes.add(new GameMode(Mode.KRTIERS_CRYSTAL, "crystal"));
    }
}
