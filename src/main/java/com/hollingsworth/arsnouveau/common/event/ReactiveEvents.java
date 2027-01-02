package com.hollingsworth.arsnouveau.common.event;

import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.api.spell.SpellContext;
import com.hollingsworth.arsnouveau.api.spell.wrapped_caster.LivingCaster;
import com.hollingsworth.arsnouveau.api.spell.wrapped_caster.PlayerCaster;
import com.hollingsworth.arsnouveau.common.network.Networking;
import com.hollingsworth.arsnouveau.common.network.PacketReactiveSpell;
import com.hollingsworth.arsnouveau.common.util.HolderHelper;
import com.hollingsworth.arsnouveau.setup.registry.DataComponentRegistry;
import com.hollingsworth.arsnouveau.setup.registry.EnchantmentRegistry;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

import javax.annotation.Nullable;

@EventBusSubscriber(modid = ArsNouveau.MODID)
public class ReactiveEvents {

    @SubscribeEvent
    public static void livingHitEvent(LivingDamageEvent.Post e) {
        LivingEntity entity = e.getEntity();
        if (entity.getCommandSenderWorld().isClientSide)
            return;

        for (ItemStack s : entity.getArmorSlots()) {
            castSpell(entity, s, e.getSource());
        }
    }

    public static void castSpell(LivingEntity playerIn, ItemStack stack) {
        castSpell(playerIn, stack, null);
    }

    private static void castSpell(LivingEntity playerIn, ItemStack stack, @Nullable DamageSource source) {
        int level = stack.getEnchantmentLevel(playerIn.level.holderOrThrow(EnchantmentRegistry.REACTIVE_ENCHANTMENT));
        var reactiveCaster = stack.get(DataComponentRegistry.REACTIVE_CASTER);
        if (level * .25 >= Math.random() && reactiveCaster != null && reactiveCaster.getSpell().isValid()) {
            var world = playerIn.getCommandSenderWorld();
            var hand = InteractionHand.MAIN_HAND;
            if (source == null) {
                reactiveCaster.castSpell(world, playerIn, hand, null);
            } else {
                var spell = reactiveCaster.getSpell(world, playerIn, hand, reactiveCaster);
                var wrappedCaster = playerIn instanceof Player player ? new PlayerCaster(player) : new LivingCaster(playerIn);
                var spellContext = new SpellContext(world, spell, playerIn, wrappedCaster, playerIn.getItemInHand(hand))
                        .withTriggeringDamageSource(source);
                reactiveCaster.castSpell(spellContext, hand, null);
            }
        }
    }

    @SubscribeEvent
    public static void leftClickBlock(PlayerInteractEvent.LeftClickBlock e) {
        Player entity = e.getEntity();

        if (entity.getCommandSenderWorld().isClientSide)
            return;
        ItemStack s = e.getItemStack();
        castSpell(entity, s);
    }

    @SubscribeEvent
    public static void playerAttackEntity(AttackEntityEvent e) {
        Player entity = e.getEntity();

        if (entity == null || entity.getCommandSenderWorld().isClientSide)
            return;
        ItemStack s = e.getEntity().getMainHandItem();
        castSpell(entity, s);
    }


    @SubscribeEvent
    public static void leftClickAir(PlayerInteractEvent.LeftClickEmpty e) {
        if (e.getItemStack().getEnchantmentLevel(HolderHelper.unwrap(e.getLevel(), EnchantmentRegistry.REACTIVE_ENCHANTMENT)) > 0)
            Networking.sendToServer(new PacketReactiveSpell());
    }
}
