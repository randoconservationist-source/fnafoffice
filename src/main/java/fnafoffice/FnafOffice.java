package fnafoffice;

import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(FnafOffice.ID)
public class FnafOffice {
    public static final String ID = "fnafoffice";
    static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ID);
    static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ID);

    public static final DeferredBlock<OfficeSpotBlock> SPOT = BLOCKS.registerBlock("office_spot",
            OfficeSpotBlock::new, BlockBehaviour.Properties.of().noCollission().strength(0.5f));
    public static final DeferredItem<OfficeWand> WAND = ITEMS.registerItem("office_wand",
            OfficeWand::new, new Item.Properties().stacksTo(1));

    public FnafOffice(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        bus.addListener((BuildCreativeModeTabContentsEvent e) -> {
            if (e.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) e.accept(WAND.get());
        });
    }
}
