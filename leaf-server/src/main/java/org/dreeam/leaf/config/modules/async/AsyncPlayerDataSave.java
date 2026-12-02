package org.dreeam.leaf.config.modules.async;

import org.dreeam.leaf.config.ConfigModule;
import org.dreeam.leaf.config.ConfigCategory;
import org.dreeam.leaf.config.LeafConfig;

public class AsyncPlayerDataSave extends ConfigModule {

    public String basePath() {
        return ConfigCategory.ASYNC.basePath() + ".async-playerdata-save";
    }

    public static boolean enabled = false;
    public static volatile boolean prepareJoinData;
    public static volatile boolean dispatchJoinEvent;
    public static volatile int finalJoinsPerTick;

    @Override
    public void onLoaded() {
        globalConfig.addCommentRegionBased(basePath(), """
                Make PlayerData saving asynchronously.""",
            """
                异步保存玩家数据.""");

        enabled = globalConfig.getBoolean(basePath() + ".enabled", enabled);

        if (enabled) {
            org.dreeam.leaf.async.AsyncPlayerDataSaving.init();
        }
        final String join = ConfigCategory.ASYNC.basePath() + ".experimental-player-join";
        globalConfig.addCommentRegionBased(join,
            "Experimental player join options. Enable individually and test with your plugins.",
            "实验性玩家进服选项。请单独启用并测试插件兼容性。");
        prepareJoinData = globalConfig.getBoolean(join + ".prepare-data-async", false);
        dispatchJoinEvent = globalConfig.getBoolean(join + ".dispatch-join-event-async", false);
        finalJoinsPerTick = Math.max(0, globalConfig.getInt(join + ".final-joins-per-tick", 0));
        if (prepareJoinData) {
            LeafConfig.LOGGER.warn("Experimental async preparation of player join data is enabled ({})", join);
        }
        if (dispatchJoinEvent) {
            LeafConfig.LOGGER.warn("Experimental async PlayerJoinEvent is enabled ({}). Bukkit plugins may fail or access unsafe game state from a worker thread.", join);
        }
        if (finalJoinsPerTick > 0) {
            LeafConfig.LOGGER.warn("Experimental final join queue is enabled ({}). Up to {} players may enter the world per tick.", join, finalJoinsPerTick);
        }
    }
}
