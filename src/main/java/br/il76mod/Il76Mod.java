package br.il76mod;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(Il76Mod.MODID)
public class Il76Mod {
    public static final String MODID = "il76mod";

    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<Il76Entity>> IL76 = ENTITIES.register("il76",
            () -> EntityType.Builder.<Il76Entity>of(Il76Entity::new, MobCategory.MISC)
                    .sized(6.0F, 3.0F).clientTrackingRange(16).updateInterval(1).build("il76"));

    public static final DeferredItem<Item> IL76_ITEM = ITEMS.register("il76",
            () -> new Il76Item(new Item.Properties().stacksTo(1)));

    public Il76Mod(IEventBus modBus, ModContainer container) {
        ENTITIES.register(modBus);
        ITEMS.register(modBus);
        modBus.addListener(this::addToTabs);
    }

    private void addToTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(IL76_ITEM.get());
        }
    }
}
