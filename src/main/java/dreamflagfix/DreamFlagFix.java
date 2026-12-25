package dreamflagfix;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

@Mod(DreamFlagFix.MODID)
public class DreamFlagFix {
    public static final String MODID = "dream_flag_fix";
    private static final Logger LOGGER = LogManager.getLogger();

    private static final String VARIABLES_CLASS = "net.mcreator.deepsubconscious.network.DeepSubconsciousModVariables";
    private static final String PLAYER_VARIABLES_CLASS = "net.mcreator.deepsubconscious.network.DeepSubconsciousModVariables$PlayerVariables";
    private static final String CAPABILITY_FIELD = "PLAYER_VARIABLES_CAPABILITY";
    private static final String FLAG_FIELD = "Hasattemptedtodream";
    private static final String SYNC_METHOD = "syncPlayerVariables";

    public DreamFlagFix() {
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        handle(event.getEntity());
    }

    // the mod's 10 min reset timer stays bound to the pre-death player entity
    @SubscribeEvent
    public void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        handle(event.getEntity());
    }

    private static void handle(Player player) {
        if (player.level().isClientSide() || !(player instanceof ServerPlayer)) {
            return;
        }
        resetFlag(player);
    }

    private static void resetFlag(Player player) {
        try {
            Class<?> variablesClass = Class.forName(VARIABLES_CLASS);
            Field capField = variablesClass.getField(CAPABILITY_FIELD);
            Object capability = capField.get(null);
            if (!(capability instanceof Capability<?>)) {
                LOGGER.warn("PLAYER_VARIABLES_CAPABILITY is not a Capability");
                return;
            }

            @SuppressWarnings("unchecked")
            Capability<Object> cap = (Capability<Object>) capability;
            LazyOptional<Object> optional = player.getCapability(cap);
            optional.ifPresent(vars -> {
                try {
                    Class<?> playerVarsClass = Class.forName(PLAYER_VARIABLES_CLASS);
                    Field flagField = playerVarsClass.getField(FLAG_FIELD);
                    if (!flagField.getBoolean(vars)) {
                        return;
                    }
                    flagField.setBoolean(vars, false);
                    Method sync = playerVarsClass.getMethod(SYNC_METHOD, Entity.class);
                    sync.invoke(vars, player);
                    LOGGER.info("Reset Hasattemptedtodream for {}", player.getGameProfile().getName());
                } catch (Exception e) {
                    LOGGER.error("Failed to reset Hasattemptedtodream", e);
                }
            });
        } catch (ClassNotFoundException e) {
            LOGGER.debug("deep_subconscious not present, skipping flag reset");
        } catch (Exception e) {
            LOGGER.error("Failed to access deep_subconscious player variables", e);
        }
    }
}
