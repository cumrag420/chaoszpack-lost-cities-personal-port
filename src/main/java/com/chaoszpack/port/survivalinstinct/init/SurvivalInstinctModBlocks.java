package com.chaoszpack.port.survivalinstinct.init;

import com.chaoszpack.port.survivalinstinct.block.AluminiumBlockBlock;
import com.chaoszpack.port.survivalinstinct.block.BarricadeBlock;
import com.chaoszpack.port.survivalinstinct.block.BearTrapBlock;
import com.chaoszpack.port.survivalinstinct.block.BearTrapCloseBlock;
import com.chaoszpack.port.survivalinstinct.block.CashRegisterBlock;
import com.chaoszpack.port.survivalinstinct.block.CrateBlock;
import com.chaoszpack.port.survivalinstinct.block.DeepslateSulfurOreBlock;
import com.chaoszpack.port.survivalinstinct.block.ExplosiveBarrelBlock;
import com.chaoszpack.port.survivalinstinct.block.HomemadeMineBlock;
import com.chaoszpack.port.survivalinstinct.block.PropaneBlock;
import com.chaoszpack.port.survivalinstinct.block.RawSteelliumBlockBlock;
import com.chaoszpack.port.survivalinstinct.block.RefrigeratorBlock;
import com.chaoszpack.port.survivalinstinct.block.RopeTrapBlock;
import com.chaoszpack.port.survivalinstinct.block.SteelliumBlockBlock;
import com.chaoszpack.port.survivalinstinct.block.SteelliumOreBlock;
import com.chaoszpack.port.survivalinstinct.block.StopSingBlock;
import com.chaoszpack.port.survivalinstinct.block.SulfurOreBlock;
import com.chaoszpack.port.survivalinstinct.block.TrashCanBlock;
import com.chaoszpack.port.survivalinstinct.block.WireBlock;
import com.chaoszpack.port.survivalinstinct.block.WireTrapBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;

public class SurvivalInstinctModBlocks {
    public static final DeferredRegister<Block> REGISTRY = DeferredRegister.create(Registries.BLOCK, "survival_instinct");
    public static final DeferredHolder<Block, Block> BEAR_TRAP = REGISTRY.register("bear_trap", () -> new BearTrapBlock());
    public static final DeferredHolder<Block, Block> BEAR_TRAP_CLOSE = REGISTRY.register("bear_trap_close", () -> new BearTrapCloseBlock());
    public static final DeferredHolder<Block, Block> STEELLIUM_ORE = REGISTRY.register("steellium_ore", () -> new SteelliumOreBlock());
    public static final DeferredHolder<Block, Block> STEELLIUM_BLOCK = REGISTRY.register("steellium_block", () -> new SteelliumBlockBlock());
    public static final DeferredHolder<Block, Block> RAW_STEELLIUM_BLOCK = REGISTRY.register("raw_steellium_block", () -> new RawSteelliumBlockBlock());
    public static final DeferredHolder<Block, Block> WIRE = REGISTRY.register("wire", () -> new WireBlock());
    public static final DeferredHolder<Block, Block> REFRIGERATOR = REGISTRY.register("refrigerator", () -> new RefrigeratorBlock());
    public static final DeferredHolder<Block, Block> WIRE_TRAP = REGISTRY.register("wire_trap", () -> new WireTrapBlock());
    public static final DeferredHolder<Block, Block> BARRICADE = REGISTRY.register("barricade", () -> new BarricadeBlock());
    public static final DeferredHolder<Block, Block> EXPLOSIVE_BARREL = REGISTRY.register("explosive_barrel", () -> new ExplosiveBarrelBlock());
    public static final DeferredHolder<Block, Block> SULFUR_ORE = REGISTRY.register("sulfur_ore", () -> new SulfurOreBlock());
    public static final DeferredHolder<Block, Block> DEEPSLATE_SULFUR_ORE = REGISTRY.register("deepslate_sulfur_ore", () -> new DeepslateSulfurOreBlock());
    public static final DeferredHolder<Block, Block> CRATE = REGISTRY.register("crate", () -> new CrateBlock());
    public static final DeferredHolder<Block, Block> CASH_REGISTER = REGISTRY.register("cash_register", () -> new CashRegisterBlock());
    public static final DeferredHolder<Block, Block> TRASH_CAN = REGISTRY.register("trash_can", () -> new TrashCanBlock());
    public static final DeferredHolder<Block, Block> ROPE_TRAP = REGISTRY.register("rope_trap", () -> new RopeTrapBlock());
    public static final DeferredHolder<Block, Block> STOP_SING = REGISTRY.register("stop_sing", () -> new StopSingBlock());
    public static final DeferredHolder<Block, Block> HOMEMADE_MINE = REGISTRY.register("homemade_mine", () -> new HomemadeMineBlock());
    public static final DeferredHolder<Block, Block> PROPANE = REGISTRY.register("propane", () -> new PropaneBlock());
    public static final DeferredHolder<Block, Block> ALUMINIUM_BLOCK = REGISTRY.register("aluminium_block", () -> new AluminiumBlockBlock());
}

