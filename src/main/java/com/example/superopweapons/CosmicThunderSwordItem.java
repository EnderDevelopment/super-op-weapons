package com.example.superopweapons;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class CosmicThunderSwordItem extends Item {
    private static final ToolMaterial MATERIAL = new ToolMaterial(BlockTags.INCORRECT_FOR_NETHERITE_TOOL,
            4000, 14.0F, 45.0F, 20,
            TagKey.create(net.minecraft.core.registries.Registries.ITEM,
                    net.minecraft.resources.Identifier.withDefaultNamespace("enchantable/sword")));
    private static final double DASH_STRENGTH = 2.5;
    private static final int DASH_DURATION_TICKS = 200;
    private static final double SHOCKWAVE_RADIUS = 8.0;
    private static final float SHOCKWAVE_DAMAGE = 25.0F;

    public CosmicThunderSwordItem(Properties properties) {
        super(properties);
    }

    public static Item.Properties createProperties() {
        return MATERIAL.applySwordProperties(new Item.Properties(), 0.0F, -3.4F);
    }

    @Override
    public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (attacker.level() instanceof ServerLevel serverLevel) {
            spawnBolt(serverLevel, attacker, target.position(), true);
            target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 200, 0), attacker);
            target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 200, 3), attacker);
        }
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        ServerLevel serverLevel = (ServerLevel) level;
        dash(player);
        player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, DASH_DURATION_TICKS, 0));
        player.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, DASH_DURATION_TICKS, 4));
        shockwave(serverLevel, player);
        serverLevel.playSound(null, player.blockPosition(), SoundEvents.GENERIC_EXPLODE.value(),
                SoundSource.PLAYERS, 1.0F, 1.2F);
        serverLevel.sendParticles(ParticleTypes.EXPLOSION, player.getX(), player.getY() + 0.5, player.getZ(),
                12, 1.5, 0.5, 1.5, 0.1);
        player.getCooldowns().addCooldown(stack, 40);
        player.swing(hand, SwingAnimation.DEFAULT, true);
        return InteractionResult.SUCCESS_SERVER;
    }

    private static void dash(Player player) {
        Vec3 look = player.getLookAngle().normalize();
        player.setDeltaMovement(look.scale(DASH_STRENGTH).add(0.0, 0.35, 0.0));
        player.resetFallDistance();
    }

    private static void shockwave(ServerLevel level, Player player) {
        AABB area = player.getBoundingBox().inflate(SHOCKWAVE_RADIUS);
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, area,
                e -> e != player && e.isAlive());
        for (LivingEntity target : targets) {
            if (target instanceof Monster || target instanceof Player) {
                target.hurt(level.damageSources().playerAttack(player), SHOCKWAVE_DAMAGE);
                Vec3 knock = target.position().subtract(player.position()).normalize().scale(1.2);
                target.push(knock.x, 0.6, knock.z);
                target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 200, 0), player);
            }
        }
    }

    private static void spawnBolt(ServerLevel level, LivingEntity attacker, net.minecraft.world.phys.Vec3 pos,
                                  boolean visualOnly) {
        EntityType<LightningBolt> boltType = (EntityType<LightningBolt>) (EntityType<?>)
                net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE
                        .getValue(net.minecraft.resources.Identifier.withDefaultNamespace("lightning_bolt"));
        LightningBolt bolt = new LightningBolt(boltType, level);
        if (bolt != null) {
            bolt.setPos(pos.x, pos.y, pos.z);
            bolt.setVisualOnly(visualOnly);
            if (attacker instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
                bolt.setCause(serverPlayer);
            }
            level.addFreshEntity(bolt);
        }
    }
}
