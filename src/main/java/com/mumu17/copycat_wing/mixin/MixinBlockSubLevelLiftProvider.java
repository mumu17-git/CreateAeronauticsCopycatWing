package com.mumu17.copycat_wing.mixin;

import dev.ryanhcode.sable.api.block.BlockSubLevelLiftProvider;
import dev.ryanhcode.sable.companion.math.Pose3d;
import dev.ryanhcode.sable.physics.config.dimension_physics.DimensionPhysicsData;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3d;
import org.joml.Vector3dc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

import static com.mumu17.copycat_wing.Copycat_wing.copycat_wing$isLiftEnabled;

@Mixin(BlockSubLevelLiftProvider.class)
public interface MixinBlockSubLevelLiftProvider extends BlockSubLevelLiftProvider {
    /**
     * @author mumu17
     * @reason Overwrite the default lift and drag contribution logic for custom behavior
     */
    @Overwrite
    default void sable$contributeLiftAndDrag(LiftProviderContext ctx, ServerSubLevel subLevel, @NotNull Pose3d localPose, double timeStep, Vector3dc linearVelocity, Vector3dc angularVelocity, Vector3d linearImpulse, Vector3d angularImpulse, @Nullable LiftProviderGroup group) {
        if (!copycat_wing$isLiftEnabled(ctx.state())) {
            return;
        }
        BlockSubLevelLiftProvider.resetVectors();
        LIFT_NORMAL.set(ctx.dir().x(), ctx.dir().y(), ctx.dir().z());
        LIFT_POS.set((double)ctx.pos().getX() + (double)0.5F, (double)ctx.pos().getY() + (double)0.5F, (double)ctx.pos().getZ() + (double)0.5F);
        if (localPose != null) {
            localPose.transformNormal(LIFT_NORMAL);
            localPose.transformPosition(LIFT_POS);
        }

        Pose3d pose = subLevel.logicalPose();
        double pressure = DimensionPhysicsData.getAirPressure(subLevel.getLevel(), pose.transformPosition(LIFT_POS, TEMP));
        pose.transformPosition(LIFT_POS, TEMP).sub(pose.position());
        LIFT_VELO.set(linearVelocity).add(angularVelocity.cross(TEMP, TEMP));
        pose.transformNormalInverse(LIFT_VELO);
        LIFT_FORCE.zero();
        if (this.sable$getParallelDragScalar() > 0.0F) {
            double dragStrength = LIFT_NORMAL.dot(LIFT_VELO) * (double)this.sable$getParallelDragScalar() * pressure * timeStep;
            Vector3d parallelDrag = LIFT_NORMAL.mul(dragStrength, DRAG);
            LIFT_FORCE.add(parallelDrag);
            if (group != null) {
                group.totalDrag().sub(parallelDrag);
                group.dragCenter().fma(Math.abs(dragStrength), LIFT_POS);
                group.totalDragStrength += Math.abs(dragStrength);
            }
        }

        if (this.sable$getDirectionlessDragScalar() > 0.0F) {
            double dragStrength = (double)this.sable$getDirectionlessDragScalar() * pressure * timeStep;
            Vector3d directionlessDrag = LIFT_VELO.mul(dragStrength, TEMP);
            LIFT_FORCE.add(directionlessDrag);
            if (group != null) {
                group.totalDrag().sub(directionlessDrag);
                group.dragCenter().fma(directionlessDrag.length(), LIFT_POS);
                group.totalDragStrength += directionlessDrag.length();
            }
        }

        if (this.sable$getLiftScalar() > 0.0F) {
            double liftStrength = LIFT_VELO.sub(DRAG, TEMP).length() * (double)this.sable$getLiftScalar() * pressure * timeStep;
            Vector3d lift = LIFT_NORMAL.mul(liftStrength, TEMP);
            LIFT_FORCE.add(lift);
            if (group != null) {
                group.totalLift().sub(lift);
                group.liftCenter().fma(Math.abs(liftStrength), LIFT_POS);
                group.totalLiftStrength += liftStrength;
            }
        }

        linearImpulse.sub(LIFT_FORCE);
        LIFT_POS.sub(subLevel.getMassTracker().getCenterOfMass(), TEMP);
        angularImpulse.sub(TEMP.cross(LIFT_FORCE));
        BlockSubLevelLiftProvider.resetVectors();
    }
}
