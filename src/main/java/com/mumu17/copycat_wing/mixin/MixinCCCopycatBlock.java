package com.mumu17.copycat_wing.mixin;

import com.copycatsplus.copycats.foundation.copycat.CCCopycatBlock;
import net.minecraft.core.BlockPos;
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
import static com.mumu17.copycat_wing.Copycat_wing.LOGGER;

@Mixin(CCCopycatBlock.class)
public abstract class MixinCCCopycatBlock {

    @Inject(method = "useItemOn", at = @At("HEAD"))
    private void copycat_wing$toggleLift(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult, CallbackInfoReturnable<ItemInteractionResult> cir) {
        if (player == null) {
            return;
        }

        if (stack.is(Items.HONEYCOMB)) {
            LOGGER.debug("state.hasProperty(COPYCAT_WING$LIFT_ENABLED): {}", state.hasProperty(COPYCAT_WING$LIFT_ENABLED));
            if (state.hasProperty(COPYCAT_WING$LIFT_ENABLED) && state.getValue(COPYCAT_WING$LIFT_ENABLED)) {
                level.setBlock(pos, state.setValue(COPYCAT_WING$LIFT_ENABLED, false), 3);
                LOGGER.debug("Disabled lift for block at {}", pos);
            }
            return;
        }

        if (stack.is(Items.SHEARS)) {
            if (state.hasProperty(COPYCAT_WING$LIFT_ENABLED) && !state.getValue(COPYCAT_WING$LIFT_ENABLED)) {
                level.setBlock(pos, state.setValue(COPYCAT_WING$LIFT_ENABLED, true), 3);
                LOGGER.debug("Enabled lift for block at {}", pos);
            }
        }
    }
}
