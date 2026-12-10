package justfatlard.wood_floor;

import justfatlard.pandorical.api.BlockRegistration;
import justfatlard.pandorical.api.ItemRegistration;
import justfatlard.pandorical.api.PandoricalApi;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
public class Main implements ModInitializer {
	public static final String MOD_ID = "wood-floor-justfatlard";
	private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	/** Crimson and warped: neither lit by lava nor caught by fire, as vanilla's nether planks and stems are not. */
	private static boolean isNetherWood(String name) {
		return name.startsWith("crimson") || name.startsWith("warped");
	}

	/** The sound of the wood each floor is cut from, as vanilla gives its planks, stems and logs. */
	private static ResourceKey<BlockSoundSet> soundOf(String name) {
		if (name.contains("stem_top")) return BlockSoundSets.STEM;
		if (isNetherWood(name)) return BlockSoundSets.NETHER_WOOD;
		if (name.startsWith("cherry")) return BlockSoundSets.CHERRY_WOOD;
		if (name.startsWith("bamboo")) return BlockSoundSets.BAMBOO_WOOD;
		return BlockSoundSets.WOOD;
	}

	/**
	 * The vanilla block a floor's client stand-in copies: its own wood's planks, or its stem for a
	 * nether stem top. The stand-in's sound is what its own player hears stepping on it and
	 * breaking it, so an oak stand-in for every floor made cherry, bamboo and the nether woods
	 * sound like oak to the one walking on them while everyone else heard the right wood.
	 */
	private static String standIn(String name) {
		if (name.contains("stem_top")) return "minecraft:" + name.replace("_top_floor", "");
		if (name.equals("bamboo_mosaic_floor")) return "minecraft:bamboo_mosaic";
		String wood = name.replace("_log_top_floor", "").replace("_floor", "");
		return "minecraft:" + wood + "_planks";
	}

	// Helper to create block settings with registry key
	private static BlockBehaviour.Properties createSettings(String name) {
		ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(MOD_ID, name));
		BlockBehaviour.Properties properties = BlockBehaviour.Properties.of()
			.setId(key)
			// Solid because it is: a board nailed to the floor. Said outright because the game
			// works it out from the size of the collision box otherwise, and a floor two pixels
			// thick misses the cut by one. The rule is an average of the three sides against
			// 0.72917: a floor comes to 0.70833, a three pixel board would pass at exactly the
			// threshold, and a slab passes easily at 0.83333.
			//
			// What it costs to be under it is everything that asks the game whether a block is
			// solid before it will lean on it - an item frame or a painting will not hang on a
			// floor, and flowing water washes it away rather than soaking into it, both of which
			// are wrong for something you have laid down and nailed.
			.forceSolidOn()
			.strength(2.0f, 3.0f)
			.sound(soundOf(name));
		// Lava lights wood that burns, as it does the overworld planks; the nether woods it does not.
		return isNetherWood(name) ? properties : properties.ignitedByLava();
	}

	// Original woods
	public static final WoodFloor ACACIA_FLOOR = new WoodFloor(createSettings("acacia_floor"));
	public static final WoodFloor BIRCH_FLOOR = new WoodFloor(createSettings("birch_floor"));
	public static final WoodFloor DARK_OAK_FLOOR = new WoodFloor(createSettings("dark_oak_floor"));
	public static final WoodFloor JUNGLE_FLOOR = new WoodFloor(createSettings("jungle_floor"));
	public static final WoodFloor OAK_FLOOR = new WoodFloor(createSettings("oak_floor"));
	public static final WoodFloor SPRUCE_FLOOR = new WoodFloor(createSettings("spruce_floor"));

	// Nether woods
	public static final WoodFloor CRIMSON_FLOOR = new WoodFloor(createSettings("crimson_floor"));
	public static final WoodFloor WARPED_FLOOR = new WoodFloor(createSettings("warped_floor"));

	// Mangrove
	public static final WoodFloor MANGROVE_FLOOR = new WoodFloor(createSettings("mangrove_floor"));

	// Cherry & Bamboo
	public static final WoodFloor CHERRY_FLOOR = new WoodFloor(createSettings("cherry_floor"));
	public static final WoodFloor BAMBOO_FLOOR = new WoodFloor(createSettings("bamboo_floor"));
	public static final WoodFloor BAMBOO_MOSAIC_FLOOR = new WoodFloor(createSettings("bamboo_mosaic_floor"));

	// Pale Oak
	public static final WoodFloor PALE_OAK_FLOOR = new WoodFloor(createSettings("pale_oak_floor"));

	// Poplar
	public static final WoodFloor POPLAR_FLOOR = new WoodFloor(createSettings("poplar_floor"));

	// Log top floors - Overworld
	public static final WoodFloor OAK_LOG_TOP_FLOOR = new WoodFloor(createSettings("oak_log_top_floor"));
	public static final WoodFloor SPRUCE_LOG_TOP_FLOOR = new WoodFloor(createSettings("spruce_log_top_floor"));
	public static final WoodFloor BIRCH_LOG_TOP_FLOOR = new WoodFloor(createSettings("birch_log_top_floor"));
	public static final WoodFloor JUNGLE_LOG_TOP_FLOOR = new WoodFloor(createSettings("jungle_log_top_floor"));
	public static final WoodFloor ACACIA_LOG_TOP_FLOOR = new WoodFloor(createSettings("acacia_log_top_floor"));
	public static final WoodFloor DARK_OAK_LOG_TOP_FLOOR = new WoodFloor(createSettings("dark_oak_log_top_floor"));
	public static final WoodFloor MANGROVE_LOG_TOP_FLOOR = new WoodFloor(createSettings("mangrove_log_top_floor"));
	public static final WoodFloor CHERRY_LOG_TOP_FLOOR = new WoodFloor(createSettings("cherry_log_top_floor"));
	public static final WoodFloor PALE_OAK_LOG_TOP_FLOOR = new WoodFloor(createSettings("pale_oak_log_top_floor"));
	public static final WoodFloor POPLAR_LOG_TOP_FLOOR = new WoodFloor(createSettings("poplar_log_top_floor"));

	// Log top floors - Nether (stems)
	public static final WoodFloor CRIMSON_STEM_TOP_FLOOR = new WoodFloor(createSettings("crimson_stem_top_floor"));
	public static final WoodFloor WARPED_STEM_TOP_FLOOR = new WoodFloor(createSettings("warped_stem_top_floor"));

	private static Item floor(String name) {
		return BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath(MOD_ID, name));
	}

	private static Item vanilla(String name) {
		return BuiltInRegistries.ITEM.getValue(Identifier.withDefaultNamespace(name));
	}

	private static void register(String name, Block block){
		Identifier id = Identifier.fromNamespaceAndPath(MOD_ID, name);

		Registry.register(BuiltInRegistries.BLOCK, id, block);
		// Burns like the planks it is cut from; the nether woods do not burn at all.
		if (!isNetherWood(name)) {
			net.fabricmc.fabric.api.registry.FlammableBlockRegistry.getDefaultInstance().add(block, 5, 20);
		}

		ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, id);
		Registry.register(BuiltInRegistries.ITEM, id, new WoodFloorItem(block, new Item.Properties().setId(itemKey)));
	}

	@Override
	public void onInitialize(){
		// Register with Pandorical if available
		if (PandoricalApi.isAvailable()) {
			PandoricalApi.content().registerModAssets(MOD_ID);
		}

		// Original woods
		register("acacia_floor", ACACIA_FLOOR);
		register("birch_floor", BIRCH_FLOOR);
		register("dark_oak_floor", DARK_OAK_FLOOR);
		register("jungle_floor", JUNGLE_FLOOR);
		register("oak_floor", OAK_FLOOR);
		register("spruce_floor", SPRUCE_FLOOR);

		// Nether woods
		register("crimson_floor", CRIMSON_FLOOR);
		register("warped_floor", WARPED_FLOOR);

		// Mangrove
		register("mangrove_floor", MANGROVE_FLOOR);

		// Cherry & Bamboo
		register("cherry_floor", CHERRY_FLOOR);
		register("bamboo_floor", BAMBOO_FLOOR);
		register("bamboo_mosaic_floor", BAMBOO_MOSAIC_FLOOR);

		// Pale Oak
		register("pale_oak_floor", PALE_OAK_FLOOR);

		// Poplar
		register("poplar_floor", POPLAR_FLOOR);

		// Log top floors - Overworld
		register("oak_log_top_floor", OAK_LOG_TOP_FLOOR);
		register("spruce_log_top_floor", SPRUCE_LOG_TOP_FLOOR);
		register("birch_log_top_floor", BIRCH_LOG_TOP_FLOOR);
		register("jungle_log_top_floor", JUNGLE_LOG_TOP_FLOOR);
		register("acacia_log_top_floor", ACACIA_LOG_TOP_FLOOR);
		register("dark_oak_log_top_floor", DARK_OAK_LOG_TOP_FLOOR);
		register("mangrove_log_top_floor", MANGROVE_LOG_TOP_FLOOR);
		register("cherry_log_top_floor", CHERRY_LOG_TOP_FLOOR);
		register("pale_oak_log_top_floor", PALE_OAK_LOG_TOP_FLOOR);
		register("poplar_log_top_floor", POPLAR_LOG_TOP_FLOOR);

		// Log top floors - Nether (stems)
		register("crimson_stem_top_floor", CRIMSON_STEM_TOP_FLOOR);
		register("warped_stem_top_floor", WARPED_STEM_TOP_FLOOR);

		// Register Pandorical block/item models
		if (PandoricalApi.isAvailable()) {
			String[] allFloors = {
				"acacia_floor", "birch_floor", "dark_oak_floor", "jungle_floor", "oak_floor", "spruce_floor",
				"crimson_floor", "warped_floor", "mangrove_floor", "cherry_floor", "bamboo_floor", "bamboo_mosaic_floor",
				"pale_oak_floor", "poplar_floor",
				"oak_log_top_floor", "spruce_log_top_floor", "birch_log_top_floor", "jungle_log_top_floor",
				"acacia_log_top_floor", "dark_oak_log_top_floor", "mangrove_log_top_floor", "cherry_log_top_floor",
				"pale_oak_log_top_floor", "poplar_log_top_floor", "crimson_stem_top_floor", "warped_stem_top_floor"
			};
			for (String name : allFloors) {
				// Planks, because that is what these are: 2.0/3.0 and the wood's own sound, matching
				// createSettings above (see standIn). Without a base block the client's stand-in is
				// built from bare Properties.of() - hardness zero - so it predicts an instant break
				// the server then refuses, and every wooden floor took the server's full two seconds
				// while the crack overlay and block-tip's bar disagreed about how far along it was.
				PandoricalApi.content().registerBlock(MOD_ID + ":" + name, new BlockRegistration()
					.baseBlock(standIn(name))
					.model(MOD_ID + ":block/" + name));
				PandoricalApi.content().registerItem(MOD_ID + ":" + name, new ItemRegistration()
					.model(MOD_ID + ":item/" + name));
			}
		}

		// Each floor beside its own wood in Building Blocks: a plank floor after the slabs it is
		// cut from, a log top floor after the wood's log blocks.
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.BUILDING_BLOCKS).register(output -> {
			for (String wood : new String[] {"oak", "spruce", "birch", "jungle", "acacia", "dark_oak", "mangrove", "cherry", "pale_oak", "poplar"}) {
				output.insertAfter(vanilla("stripped_" + wood + "_wood"), floor(wood + "_log_top_floor"));
				output.insertAfter(vanilla(wood + "_slab"), floor(wood + "_floor"));
			}
			output.insertAfter(Items.BAMBOO_MOSAIC_SLAB, floor("bamboo_floor"), floor("bamboo_mosaic_floor"));
			for (String stem : new String[] {"crimson", "warped"}) {
				output.insertAfter(vanilla("stripped_" + stem + "_hyphae"), floor(stem + "_stem_top_floor"));
				output.insertAfter(vanilla(stem + "_slab"), floor(stem + "_floor"));
			}
		});

		LOGGER.info("Loaded wood-floor (server-side with Pandorical)");
	}
}
