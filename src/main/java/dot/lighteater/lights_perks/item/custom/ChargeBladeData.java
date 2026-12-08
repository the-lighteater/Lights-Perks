package dot.lighteater.lights_perks.item.custom;

import dot.lighteater.lights_perks.LightsPerks;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;

public class ChargeBladeData {

    private ChargeBladeData() {}

    public static final int vials = 5;
    public static final float chargePerVial = 20f;

    private static final String ROOT = "ChargeBlade";

    private static final String AXE_MODE = "AxeMode";

    private static final String CHARGE = "Charge";
    private static final String VIALS = "Vials";
    private static final String VIAL_STATE = "VialState";

    private static final String STORED_VIALS = "StoredVials";

    private static final String SHIELD_EXPIRES_AT = "ShieldExpiresAt";
    private static final String SHIELD_CHARGE_PENDING = "ShieldChargePending";
    private static final String SHIELD_CHARGE_FINISH_AT = "ShieldChargeFinishAt";

    public static final int shieldChargeWindupTicks = 20;
    public static final int shieldChargeTicksPerChargedVial = 100;
    public static final int shieldChargeTicksPerOverchargedVial = 150;

    public static final int perfectGuardWindowTicks = 5;
    public static final float normalGuardDamageReduction = 0.6f;
    public static final float normalGuardKnockbackReduction = 0.3f;
    public static final float chargedGuardDamageReduction = 0.8f;
    public static final float chargedGuardKnockbackReduction = 0.7f;
    public static final float perfectGuardChargeReward = 7.5f;

    public enum VialState {
        EMPTY,
        CHARGED,
        OVERCHARGED
    }

    private static CompoundTag getData(ItemStack stack) {
        return stack.getOrCreateTagElement(ROOT);
    }

    public static float getCharge(ItemStack stack) {
        return getData(stack).getFloat(CHARGE);
    }

    public static boolean isAxeMode(ItemStack stack) {
        return getData(stack).getBoolean(AXE_MODE);
    }

    public static void setAxeMode(ItemStack stack, boolean mode) {
        getData(stack).putBoolean(AXE_MODE, mode);
    }

    public static boolean toggleAxeMode(ItemStack stack) {
        boolean enabled = !isAxeMode(stack);
        setAxeMode(stack, enabled);
        return enabled;
    }

    public static int getVialCount(ItemStack stack) {
        return Math.min(
                getData(stack).getInt(STORED_VIALS),
                vials
        );
    }

    public static void addCharge(float amount, ItemStack stack) {
        if (amount <= 0) return;

        CompoundTag data = getData(stack);
        float current = data.getFloat(CHARGE);
        float maximum = vials * chargePerVial;

        data.putFloat(CHARGE, Math.min(current + amount, maximum));
    }

    public static boolean consumeVial(ItemStack stack) {
        int storedVials = getVialCount(stack);

        if (storedVials <= 0) return false;

        setVialState(stack, storedVials - 1, VialState.EMPTY);

        getData(stack).putInt(STORED_VIALS, storedVials - 1);

        return true;
    }

    public static VialState getVialState(ItemStack stack, int index) {
        checkIndex(index);

        CompoundTag data = getData(stack);
        ListTag vials = data.getList(VIALS, Tag.TAG_COMPOUND);

        if (index >= vials.size()) {
            return VialState.EMPTY;
        }

        CompoundTag vial = vials.getCompound(index);
        int ordinal = vial.getInt(VIAL_STATE);

        if (ordinal < 0 || ordinal >= VialState.values().length) {
            return VialState.EMPTY;
        }

        return VialState.values()[ordinal];
    }

    public static void setVialState(ItemStack stack, int index, VialState state) {
        checkIndex(index);

        CompoundTag data = getData(stack);
        ListTag vials = data.getList(VIALS, Tag.TAG_COMPOUND);

        while (vials.size() <= index) {
            vials.add(new CompoundTag());
        }

        CompoundTag vial = vials.getCompound(index);
        vial.putInt(VIAL_STATE, state.ordinal());

        data.put(VIALS, vials);
    }


    public static void loadVials(ItemStack stack) {
        CompoundTag data = getData(stack);

        int chargeUnits = (int) (
                getCharge(stack) / chargePerVial
        );

        data.putFloat(CHARGE, 0);

        if (chargeUnits <= 0) {
            return;
        }

        int storedVials = getVialCount(stack);

        for (int i = 0; i < vials && chargeUnits > 0; i++) {
            if (getVialState(stack, i) == VialState.EMPTY) {
                setVialState(stack, i, VialState.CHARGED);
                chargeUnits--;
                storedVials++;
            }
        }

        for (int i = 0; i < vials && chargeUnits > 0; i++) {
            if (getVialState(stack, i) == VialState.CHARGED) {
                setVialState(stack, i, VialState.OVERCHARGED);
                chargeUnits--;
            }
        }

        data.putInt(STORED_VIALS, storedVials);
    }


    private static void checkIndex(int index) {
        if (index < 0 || index >= vials) {
            throw new IndexOutOfBoundsException(
                    "Vial index must be between 0 and " + (vials - 1)
            );
        }
    }

    public static Map<VialState, Integer> getVialStates(ItemStack stack) {
        Map<VialState, Integer> vialStates = new HashMap<>();

        vialStates.put(VialState.EMPTY, 0);
        vialStates.put(VialState.CHARGED, 0);
        vialStates.put(VialState.OVERCHARGED, 0);

        for (int i = 0; i < vials; i++) {
            switch (getVialState(stack, i)) {
                case CHARGED -> {
                    int old = vialStates.get(VialState.CHARGED);
                    vialStates.replace(VialState.CHARGED, old + 1);
                }
                case OVERCHARGED -> {
                    int old = vialStates.get(VialState.OVERCHARGED);
                    vialStates.replace(VialState.OVERCHARGED, old + 1);
                }
                default -> {
                    int old = vialStates.get(VialState.EMPTY);
                    vialStates.replace(VialState.EMPTY, old + 1);
                }
            }
        }

        return vialStates;
    }

    // SHIELD CHARGING AND USAGE

    public static boolean isShieldCharged(ItemStack stack, long gameTime) {
        long expiresAt = getData(stack).getLong(SHIELD_EXPIRES_AT);
        boolean charged = expiresAt > gameTime;

        return charged;
    }

    public static int getShieldChargeTicksRemaining(ItemStack stack, long gameTime) {
        long expiresAt = getData(stack).getLong(SHIELD_EXPIRES_AT);
        long remaining = expiresAt - gameTime;

        return (int) Math.max(
                0L,
                Math.min(Integer.MAX_VALUE, remaining)
        );
    }

    public static boolean isShieldChargePending(ItemStack stack) {
        return getData(stack).getBoolean(SHIELD_CHARGE_PENDING);
    }

    public static boolean beginShieldCharge(ItemStack stack, long gameTime) {
        int storedVials = getVialCount(stack);
        boolean pending = isShieldChargePending(stack);
        boolean alreadyCharged = isShieldCharged(stack, gameTime);

        if (storedVials <= 0 || pending || alreadyCharged) {
            return false;
        }

        CompoundTag data = getData(stack);
        long finishAt = gameTime + shieldChargeWindupTicks;

        data.putBoolean(SHIELD_CHARGE_PENDING, true);
        data.putLong(SHIELD_CHARGE_FINISH_AT, finishAt);

        return true;
    }

    public static boolean finishShieldCharge(ItemStack stack, long gameTime) {
        CompoundTag data = getData(stack);
        boolean pending = data.getBoolean(SHIELD_CHARGE_PENDING);
        long finishAt = data.getLong(SHIELD_CHARGE_FINISH_AT);

        if (!pending) return false;

        if (gameTime < finishAt) return false;

        int storedVials = getVialCount(stack);

        if (storedVials <= 0) {
            data.putBoolean(SHIELD_CHARGE_PENDING, false);
            data.remove(SHIELD_CHARGE_FINISH_AT);

            return false;
        }

        int totalDuration = 0;

        for (int i = 0; i < vials; i++) {
            VialState state = getVialState(stack, i);
            int durationAdded = 0;

            switch (state) {
                case CHARGED -> {
                    durationAdded = shieldChargeTicksPerChargedVial;
                    totalDuration += durationAdded;
                }
                case OVERCHARGED -> {
                    durationAdded = shieldChargeTicksPerOverchargedVial;
                    totalDuration += durationAdded;
                }
            }

            setVialState(stack, i, VialState.EMPTY);
        }

        data.putInt(STORED_VIALS, 0);
        data.putBoolean(SHIELD_CHARGE_PENDING, false);
        data.remove(SHIELD_CHARGE_FINISH_AT);

        long expiresAt = gameTime + totalDuration;
        data.putLong(SHIELD_EXPIRES_AT, expiresAt);

        return true;
    }

    public static void cancelShieldCharge(ItemStack stack) {
        CompoundTag data = getData(stack);

        data.putBoolean(SHIELD_CHARGE_PENDING, false);
        data.remove(SHIELD_CHARGE_FINISH_AT);
    }
}
