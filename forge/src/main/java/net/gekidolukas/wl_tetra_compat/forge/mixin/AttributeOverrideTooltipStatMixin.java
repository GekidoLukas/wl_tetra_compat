package net.gekidolukas.wl_tetra_compat.forge.mixin;


import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.weaponleveling.api.LevelingAPI;
import net.weaponleveling.data.levelable_item.LevelableAttribute;
import net.weaponleveling.data.levelable_item.LevelableItem;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import se.mickelus.tetra.gui.stats.getter.IStatGetter;
import se.mickelus.tetra.gui.stats.tooltip.AttributeOverrideTooltipStat;

import javax.annotation.Nullable;

@Mixin(AttributeOverrideTooltipStat.class)
public class AttributeOverrideTooltipStatMixin {

    @Shadow(remap = false)
    @Final
    public Attribute attribute;

    @WrapOperation(
            method = "getLine(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;DLnet/minecraft/world/entity/ai/attributes/AttributeModifier$Operation;)Lnet/minecraft/network/chat/Component;",
            at = @At(value = "INVOKE", target = "Lse/mickelus/tetra/gui/stats/getter/IStatGetter;getValue(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;)D"),remap = false)
    private double injectedCritXP(IStatGetter instance, Player player, ItemStack stack, Operation<Double> original, @Nullable Player playerAlt, ItemStack itemStack, double value, AttributeModifier.Operation operation) {
        if(LevelingAPI.isLevelableItem(stack) && stack.getTag() != null) {
            LevelableItem levelableItem =  LevelingAPI.getLevelableItem(stack);
            var lvlAtts =  levelableItem.getAttributes().stream().filter(lAtt -> lAtt.getAttribute().equals(attribute)).toList();
            int level = stack.getTag().getInt("level");
            double originalAttributeValue = original.call(instance,player,stack);
            if(!lvlAtts.isEmpty() && level > 0) {
                LevelableAttribute levelableAttribute = lvlAtts.get(0);
                return originalAttributeValue + LevelingAPI.calculateModifierAmount(originalAttributeValue,level,levelableAttribute);
            }
        }

        return original.call(instance,player,stack);
    }
}
