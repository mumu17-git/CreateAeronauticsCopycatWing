package com.mumu17.copycat_wing.mixin;

import com.copycatsplus.copycats.foundation.copycat.multistate.MultiStateCopycatBlock;
import com.copycatsplus.copycats.foundation.copycat.multistate.WaterloggedMultiStateCopycatBlock;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static com.mumu17.copycat_wing.Copycat_wing.COPYCAT_WING$LIFT_ENABLED;

@Mixin(WaterloggedMultiStateCopycatBlock.class)
public class MixinWaterloggedMultiStateCopycatBlock {

    @Inject(method = "createBlockStateDefinition", at = @At("TAIL"))
    private void copycat_wing$addState(StateDefinition.Builder<Block, BlockState> builder, CallbackInfo ci) {
        builder.add(COPYCAT_WING$LIFT_ENABLED);
    }

    @Inject(method = "getStateForPlacement", at = @At("TAIL"), cancellable = true)
    private void copycat_wing$defaultLift(BlockPlaceContext context, CallbackInfoReturnable<BlockState> cir) {
        BlockState state = cir.getReturnValue();
        if (state != null && state.hasProperty(COPYCAT_WING$LIFT_ENABLED) && !state.getValue(COPYCAT_WING$LIFT_ENABLED)) {
            cir.setReturnValue(state.setValue(COPYCAT_WING$LIFT_ENABLED, true));
        }
    }
}
