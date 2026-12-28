package de.f16;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class MissileEntity extends Entity {
    private Entity owner, jet;
    private Vec3 motion = Vec3.ZERO;
    private final InterpolationHandler lerp = new InterpolationHandler(this, 2);

    public MissileEntity(EntityType<? extends MissileEntity> type, Level level) { super(type, level); }

    void launch(Entity owner, Entity jet, Vec3 dir) {
        this.owner = owner;
        this.jet = jet;
        motion = dir.scale(4);
    }

    @Override public InterpolationHandler getInterpolation() { return lerp; }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            lerp.interpolate();
            for (int i = 0; i < 4; i++) level().addParticle(ParticleTypes.LARGE_SMOKE,
                    getX() + (xo - getX()) * i / 4, getY() + (yo - getY()) * i / 4, getZ() + (zo - getZ()) * i / 4, 0, 0, 0);
            return;
        }
        Vec3 from = position(), to = from.add(motion);
        HitResult block = level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, this));
        boolean hit = block.getType() != HitResult.Type.MISS;
        if (hit) to = block.getLocation();
        boolean entityHit = !level().getEntities(this, getBoundingBox().expandTowards(to.subtract(from)).inflate(0.5),
                e -> e.isPickable() && e != owner && e != jet).isEmpty();
        if (hit || entityHit) {
            level().explode(this, to.x, to.y, to.z, 4, Level.ExplosionInteraction.TNT);
            discard();
        } else if (tickCount > 100) {
            discard();
        } else {
            setPos(to);
        }
    }

    @Override public boolean hurtServer(ServerLevel level, DamageSource source, float amount) { return false; }
    @Override protected void defineSynchedData(SynchedEntityData.Builder b) {}
    @Override protected void readAdditionalSaveData(ValueInput in) {}
    @Override protected void addAdditionalSaveData(ValueOutput out) {}
}
