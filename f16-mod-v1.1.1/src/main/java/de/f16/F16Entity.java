package de.f16;

import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

public class F16Entity extends Entity {
    // set by the client of the pilot
    public boolean faster, slower, left, right, up, down;
    public float throttle;
    public double speed; // blocks per tick
    public float roll, rollO;
    private long nextShot;
    private boolean leftRail;

    /** Server side: one missile every half second, alternating wingtips. */
    public void fire(Player pilot) {
        if (level().isClientSide() || onGround() || level().getGameTime() < nextShot) return;
        nextShot = level().getGameTime() + 10;
        leftRail = !leftRail;
        Vec3 dir = Vec3.directionFromRotation(getXRot(), getYRot());
        Vec3 off = new Vec3(leftRail ? 4.1 : -4.1, 0, 0).yRot(-getYRot() * Mth.DEG_TO_RAD);
        MissileEntity m = F16Mod.MISSILE.create(level(), EntitySpawnReason.TRIGGERED);
        if (m == null) return;
        m.snapTo(getX() + off.x, getY() + 1.2, getZ() + off.z, getYRot(), getXRot());
        m.launch(pilot, this, dir);
        level().addFreshEntity(m);
        level().playSound(null, getX(), getY(), getZ(), F16Mod.LAUNCH, SoundSource.NEUTRAL, 3, 1);
    }
    private final InterpolationHandler lerp = new InterpolationHandler(this, 3);

    public F16Entity(EntityType<? extends F16Entity> type, Level level) {
        super(type, level);
        blocksBuilding = true;
    }

    @Override public InterpolationHandler getInterpolation() { return lerp; }

    @Override
    public void tick() {
        super.tick();
        rollO = roll;
        float oldYaw = getYRot();
        lerp.interpolate();
        if (isLocalInstanceAuthoritative()) {
            fly();
            move(MoverType.SELF, getDeltaMovement());
            if (horizontalCollision) { speed *= 0.3; throttle *= 0.5f; }
        }
        float turn = Mth.wrapDegrees(getYRot() - oldYaw);
        roll = Mth.lerp(0.15f, roll, onGround() ? 0 : Mth.clamp(turn * 18, -55, 55));
    }

    private void fly() {
        boolean piloted = getControllingPassenger() != null;
        if (!piloted) { faster = left = right = up = down = false; slower = true; }
        if (faster) throttle = Math.min(1, throttle + 0.01f);
        if (slower) throttle = Math.max(0, throttle - 0.02f);

        double target = throttle * (throttle > 0.9f ? 2.6 : 1.8); // afterburner above 90 %
        speed += (target - speed) * (target > speed ? 0.012 : 0.02);

        float turn = onGround() ? (speed > 0.02 ? 2.5f : 0) : 3.0f;
        if (left) setYRot(getYRot() - turn);
        if (right) setYRot(getYRot() + turn);

        float pitch = getXRot();
        if (up && speed > 0.55) pitch -= 2;        // rotate only above take-off speed
        else if (down && !onGround()) pitch += 2;
        else pitch *= 0.97f;
        if (onGround() && pitch > 0) pitch = 0;
        setXRot(Mth.clamp(pitch, -70, 70));

        Vec3 v = Vec3.directionFromRotation(getXRot(), getYRot()).scale(speed);
        double sink = Math.max(0, 0.6 - speed) * 0.6; // stall
        setDeltaMovement(v.x, v.y - sink, v.z);
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (player.isSecondaryUseActive() || isVehicle()) return InteractionResult.PASS;
        if (!level().isClientSide()) player.startRiding(this);
        return InteractionResult.SUCCESS;
    }

    @Override
    public LivingEntity getControllingPassenger() {
        return getFirstPassenger() instanceof Player p ? p : null;
    }

    @Override
    protected void positionRider(Entity rider, Entity.MoveFunction move) {
        // cockpit seat, rotated with the airframe around the fuselage axis (y = 1.4)
        Vec3 o = new Vec3(0, -0.5, 2.2).xRot(-getXRot() * Mth.DEG_TO_RAD).yRot(-getYRot() * Mth.DEG_TO_RAD);
        move.accept(rider, getX() + o.x, getY() + 1.4 + o.y, getZ() + o.z);
    }

    @Override public boolean isPickable() { return !isRemoved(); }
    @Override public boolean canBeCollidedWith(Entity other) { return false; }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (!(source.getEntity() instanceof Player p) || hasPassenger(p)) return false;
        if (!p.getAbilities().instabuild) spawnAtLocation(level, F16Mod.ITEM);
        discard();
        return true;
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder b) {}
    @Override protected void readAdditionalSaveData(ValueInput in) {}
    @Override protected void addAdditionalSaveData(ValueOutput out) {}
}
