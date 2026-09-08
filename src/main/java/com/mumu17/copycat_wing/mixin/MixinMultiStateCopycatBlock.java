package com.mumu17.copycat_wing.mixin;

import com.copycatsplus.copycats.foundation.copycat.multistate.MultiStateCopycatBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static com.mumu17.copycat_wing.Copycat_wing.COPYCAT_WING$LIFT_ENABLED;

@Mixin(MultiStateCopycatBlock.class)
public class MixinMultiStateCopycatBlock {
    @Inject(method = "useItemOn", at = @At("HEAD"))
    private void copycat_wing$toggleLift(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult, CallbackInfoReturnable<ItemInteractionResult> cir) {
        if (player == null) {
            return;
        }

        if (stack.is(Items.HONEYCOMB)) {
            if (state.hasProperty(COPYCAT_WING$LIFT_ENABLED) && state.getValue(COPYCAT_WING$LIFT_ENABLED)) {
                level.setBlock(pos, state.setValue(COPYCAT_WING$LIFT_ENABLED, false), 3);
                if (level instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(ParticleTypes.WAX_ON, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, 8, 0.25D, 0.25D, 0.25D, 0.01D);
                    level.playSound(null, pos, SoundEvents.HONEYCOMB_WAX_ON, SoundSource.BLOCKS, 1.0F, 1.0F);
                }
            }
            return;
        }

        if (stack.is(ItemTags.AXES)) {
            if (state.hasProperty(COPYCAT_WING$LIFT_ENABLED) && !state.getValue(COPYCAT_WING$LIFT_ENABLED)) {
                level.setBlock(pos, state.setValue(COPYCAT_WING$LIFT_ENABLED, true), 3);
                if (level instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(ParticleTypes.SCRAPE, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, 8, 0.25D, 0.25D, 0.25D, 0.01D);
                    level.playSound(null, pos, SoundEvents.AXE_SCRAPE, SoundSource.BLOCKS, 1.0F, 1.0F);
                }
            }
        }
    }
}
