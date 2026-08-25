package com.solarbiscuit.reputation;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.INBTSerializable;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class PlayerReputationProvider implements ICapabilityProvider, INBTSerializable<CompoundTag> {
    private final PlayerReputation reputation = new PlayerReputation();
    private final LazyOptional<PlayerReputation> optional = LazyOptional.of(() -> reputation);

    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        return ModCapabilities.REPUTATION.orEmpty(cap, optional);
    }

    public void invalidate() {
        optional.invalidate();
    }

    @Override
    public CompoundTag serializeNBT() {
        return reputation.save();
    }

    @Override
    public void deserializeNBT(CompoundTag nbt) {
        reputation.load(nbt);
    }
}
