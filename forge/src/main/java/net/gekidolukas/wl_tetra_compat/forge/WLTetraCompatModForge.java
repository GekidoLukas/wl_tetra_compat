package net.gekidolukas.wl_tetra_compat.forge;

import dev.architectury.platform.forge.EventBuses;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

import net.gekidolukas.wl_tetra_compat.WLTetraCompatMod;
import se.mickelus.tetra.module.ItemUpgradeRegistry;

@Mod(WLTetraCompatMod.MOD_ID)
public final class WLTetraCompatModForge {

    @SuppressWarnings("removal")

    public WLTetraCompatModForge() {
        EventBuses.registerModEventBus(WLTetraCompatMod.MOD_ID, FMLJavaModLoadingContext.get().getModEventBus());

        WLTetraCompatMod.init();

        FMLJavaModLoadingContext.get().getModEventBus().addListener(this::setup);
    }

    private void setup(final FMLCommonSetupEvent event) {
        ItemUpgradeRegistry.instance.registerReplacementHook((ItemStack original, ItemStack replacement) -> {
            if(original.getTag() != null) {
                if(original.getTag().contains("level")) {
                    replacement.getOrCreateTag().putInt("level", original.getTag().getInt("level"));
                }
                if(original.getTag().contains("levelprogress")) {
                    replacement.getOrCreateTag().putLong("levelprogress", original.getTag().getLong("levelprogress"));
                }
                if(original.getTag().contains("levelable")) {
                    replacement.getOrCreateTag().putInt("levelable", original.getTag().getInt("levelable"));
                }
            }


            return replacement;
        });    }
}
