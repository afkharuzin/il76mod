package br.il76mod;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * IL-76 pilotavel. Fisica simplificada inspirada no Immersive Vehicles:
 * acelerador (W/S), leme/rolagem (A/D), arfagem segue o olhar do piloto,
 * sustentacao acima da velocidade de decolagem.
 */
public class Il76Entity extends Entity {
    public static final float MAX_SPEED = 2.2F;      // blocos/tick
    public static final float TAKEOFF_SPEED = 0.9F;
    public static final int MAX_PASSENGERS = 6;

    public float throttle = 0F;
    public float speed = 0F;
    public float roll = 0F, prevRoll = 0F;

    private int lerpSteps;
    private double lerpX, lerpY, lerpZ, lerpYRot, lerpXRot;

    public Il76Entity(EntityType<? extends Il76Entity> type, Level level) {
        super(type, level);
        this.blocksBuilding = true;
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder builder) {}

    @Override protected void readAdditionalSaveData(CompoundTag tag) { throttle = tag.getFloat("Throttle"); }
    @Override protected void addAdditionalSaveData(CompoundTag tag) { tag.putFloat("Throttle", throttle); }

    @Override public boolean isPickable() { return !isRemoved(); }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (player.isSecondaryUseActive()) return InteractionResult.PASS;
        if (!level().isClientSide && getPassengers().size() < MAX_PASSENGERS) {
            return player.startRiding(this) ? InteractionResult.CONSUME : InteractionResult.PASS;
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (level().isClientSide || isRemoved()) return true;
        if (source.getEntity() instanceof Player p) {
            if (!p.getAbilities().instabuild) spawnAtLocation(Il76Mod.IL76_ITEM.get());
            ejectPassengers();
            discard();
        }
        return true;
    }

    @Override protected boolean canAddPassenger(Entity p) { return getPassengers().size() < MAX_PASSENGERS; }

    @Override
    public LivingEntity getControllingPassenger() {
        return getFirstPassenger() instanceof Player p ? p : null;
    }

    @Override
    protected void positionRider(Entity passenger, Entity.MoveFunction cb) {
        if (!hasPassenger(passenger)) return;
        int i = getPassengers().indexOf(passenger);
        double fz = i == 0 ? 3.4 : 1.5 - (i - 1) * 1.6; // piloto na cabine, resto no compartimento de carga
        Vec3 off = new Vec3(0, 0.6, fz)
                .xRot(-getXRot() * Mth.DEG_TO_RAD)
                .yRot(-getYRot() * Mth.DEG_TO_RAD);
        cb.accept(passenger, getX() + off.x, getY() + off.y, getZ() + off.z);
        passenger.resetFallDistance();
    }

    @Override public boolean causeFallDamage(float d, float m, DamageSource s) { return false; }

    @Override
    public void lerpTo(double x, double y, double z, float yRot, float xRot, int steps) {
        lerpX = x; lerpY = y; lerpZ = z; lerpYRot = yRot; lerpXRot = xRot; lerpSteps = 10;
    }

    private void tickLerp() {
        if (isControlledByLocalInstance()) { lerpSteps = 0; syncPacketPositionCodec(getX(), getY(), getZ()); }
        if (lerpSteps > 0) {
            double nx = getX() + (lerpX - getX()) / lerpSteps;
            double ny = getY() + (lerpY - getY()) / lerpSteps;
            double nz = getZ() + (lerpZ - getZ()) / lerpSteps;
            setYRot(getYRot() + (float) Mth.wrapDegrees(lerpYRot - getYRot()) / lerpSteps);
            setXRot(getXRot() + (float) (lerpXRot - getXRot()) / lerpSteps);
            lerpSteps--;
            setPos(nx, ny, nz);
            setRot(getYRot(), getXRot());
        }
    }

    @Override
    public void tick() {
        super.tick();
        prevRoll = roll;
        tickLerp();

        if (isControlledByLocalInstance()) {
            LivingEntity pilot = getControllingPassenger();
            if (pilot != null) flyControlled(pilot);
            else idlePhysics();
        } else {
            setDeltaMovement(Vec3.ZERO);
        }
        resetFallDistance();
    }

    private void idlePhysics() {
        throttle = 0F;
        speed *= 0.9F;
        roll *= 0.8F;
        setXRot(getXRot() * 0.8F);
        Vec3 v = getDeltaMovement();
        setDeltaMovement(v.x * 0.9, onGround() ? 0 : v.y - 0.08, v.z * 0.9);
        move(MoverType.SELF, getDeltaMovement());
    }

    private void flyControlled(LivingEntity pilot) {
        float forward = pilot.zza;   // W = +1, S = -1
        float strafe = pilot.xxa;    // A = +1, D = -1

        throttle = Mth.clamp(throttle + forward * 0.01F, 0F, 1F);
        float target = throttle * MAX_SPEED;
        speed += (target - speed) * 0.015F;
        if (onGround() && throttle == 0F) speed *= 0.95F; // freio no solo

        boolean airborne = !onGround();
        float turnRate = airborne ? 1.6F : 1.0F;
        setYRot(getYRot() - strafe * turnRate);
        roll += ((airborne ? -strafe * 30F : 0F) - roll) * 0.1F;

        float targetPitch = 0F;
        if (speed > TAKEOFF_SPEED || airborne) {
            targetPitch = Mth.clamp(pilot.getXRot(), -20F, 20F);
            if (onGround() && targetPitch > 0) targetPitch = 0; // nao enfia o nariz no chao
        }
        setXRot(getXRot() + (targetPitch - getXRot()) * 0.08F);

        Vec3 dir = Vec3.directionFromRotation(getXRot(), getYRot()).scale(speed);
        double sink = speed < TAKEOFF_SPEED ? 0.5 * (1.0 - speed / TAKEOFF_SPEED) + 0.04 : 0.0;
        if (onGround() && dir.y < 0) dir = new Vec3(dir.x, 0, dir.z);
        setDeltaMovement(dir.x, dir.y - sink, dir.z);

        move(MoverType.SELF, getDeltaMovement());
        if (horizontalCollision) speed *= 0.3F;
    }
}
