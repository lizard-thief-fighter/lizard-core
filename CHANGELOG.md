# changelog

## 0.44.5
- more rocks need diamond: smooth basalt, gilded blackstone, scoria, scorchia, shimmer stone, dimstone
- pointed dripstone is stone, and needs a pick

## 0.44.4
- new mining tiers
- flint: stone ores, no stone
- copper: stone from y 63 up, stone ores, create's ore stones
- iron, gold and the ritual pick: all stone, every ore but debris, raw ore blocks, obsidian
- diamond, netherite, tnt and nml explosives: everything
- deepslate needs diamond everywhere now

## 0.44.3
- `no_advancements` is gone
- ore tiers are plain `incorrect_for_x_tool` tags now, so drills and other mods see them too. always on, even w/o `early_game`
- fall damage height is the safe fall distance attribute now
- portal compasses use vanilla's portal list, so they also know portals from before the mod was added. only look 256 blocks around you though

## 0.44.2
- `lizardcore:burn_time` is gone, theres `strict_fuels` instead (off by default). only neoforge's own `furnace_fuels` list burns w/ it on, even if a mod hardcodes something

## 0.44.1
- `#lizardcore:not_fuel` is a data map now, `lizardcore:burn_time`. beats fuels that mods hardcode, 0 means it doesnt burn

## 0.44.0
- crushing wheels turn wooden things back into planks (`wood_recycling`), `#lizardcore:not_wood_recyclable` to skip stuff
- fuels are vanilla again, coal and friends included. `#lizardcore:not_fuel` for anything that shouldnt burn
- `waterSourceConversion` is off by default in new worlds

## 0.43.1
- create pipes and hose pulleys are back to normal w/ water, `finite_create_water` is gone

## 0.43.0
- cinnabar moved to vulgate, redstone ore drops redstone again without it

## 0.42.0
- rabbits can actually climb blocks and get to your carrots, ported from litetex's rabbit pathfinding fix
- mobs give up on paths they're stuck on
- no more terracotta bricks and stairs, clayworks does them better. placed ones disappear
- clayworks chiseled bricks are a shape of bricks (clutter no more)
- furnace minecarts are powered minecarts (add the new rules yourself if you already have a config)

## 0.41.4
- asurine, crimsite, ochrum and veridium only need a stone or copper pick now

## 0.41.3
- firestarter lights anything flint and steel does (fires, portals, tnt, creepers), still one use
- firestarter has no description anymore

## 0.41.2
- create pipes and hose pulleys cant pull infinite water out of a tiny pool anymore, even w/ `waterSourceConversion` on. oceans still work for hose pulleys

## 0.41.1
- nml explosives (dynamite) only blow up what an iron pick can mine, so no deepslate below y 20. tnt is diamond tier

## 0.41.0
- redstone ore drops cinnabar now. a pick on the cutting board gets 1 redstone out of it, milling gets 2
- redstone ore is called cinnabar ore (add the new rules yourself if you already have a config)
- copper picks can mine every deepslate ore
- asurine, crimsite, ochrum and veridium need a diamond pick

## 0.40.1
- flowing water washes away glow lichen and pebbles (`lizardcore:washes_away`)

## 0.40.0
- scroll to zoom w/ the spyglass, up to 100x. no crosshair while you look through it, smooth camera is in the config

## 0.39.12
- players have their normal hitbox again
- `lizardcore:hitbox` entries can leave out width or height to keep the vanilla one

## 0.39.11
- pillagers run out too, after eight arrows. both counts are in the config

## 0.39.10
- skeletons chase you into the sun w/ a sword out, no more freezing at the edge of the shade
- skeletons only have five arrows, then they come at you
- skeletons dont pull a sword just cause youre close anymore, only when you hit them or theyre out of arrows
- skeletons use wooden swords, pillagers use copper knives (copper swords w/o farmers delight)

## 0.39.9
- f3+f4 works again

## 0.39.8
- a lot less mixins, should play the same
- supplementaries can unoxidize things again
- arrows dont change speed twice when they go through a portal
- the really old `lizard_core.properties` isnt read anymore

## 0.39.7
- metal recycling always waits for other mods to finish changing recipes

## 0.39.6
- broken shears and flint and steel dont work on hives, pumpkins or tnt anymore
- toolbelt slots stay out of the creative inventory

## 0.39.5
- voiders, shale, slate and virid > azalea aren't default renames anymore, add them in the config if you want them

## 0.39.4
- the mod id is `lizardcore` now. old worlds lose their lizard core items, blocks and toolbelts
- packs that use `lizard_core:` anything need to update. the config moves itself, but config/lizard_core is config/lizardcore now
- shorter config comments

## 0.39.3
- thrown knives and tridents don't dupe off dead mobs anymore

## 0.39.2
- config is sorted into categories, every feature's settings sit right under its switch. your old one gets moved over

## 0.39.1
- only axes n picks jump crit, only swords get the parry crit. both are item tags
- hitting a parried mob with something else doesn't waste the crit

## 0.39.0
- blocking has no timer now, hold it as long as you want. every hit you catch is a parry
- catch it within half a second of raising your weapon to get the crit, or keep the arrow
- blocking barely slows you down, but there's a short wait after a parry or letting go
- hit a skeleton n it drops the bow and comes at you with the sword. they let you get closer too
- pillagers do the same with their knives. lone ones still run, unless you hit them
- drills mine like an iron pick, no more free deepslate
- the depths start at y 20, not sea level
- iron n gold picks mine obsidian, gold is iron tier

## 0.38.0
- no more swimming up waterfalls (or lavafalls), riptide n ladders still work
- fluids from your bucket fall if nothing's under them

## 0.37.1
- falls hurt from over 4 blocks now, was 3

## 0.37.0
- metal stuff melts back down in a blast furnace, you get what it cost
- torches can't be placed anymore, structures use sconces instead
- redstone torches are redstone nodes
- no offhand while you're holding food
- no f3 screen, f3+t n f3+h still work
- fall damage height is a config now
- campfires drop themselves
- bamboo needs an axe (or a sword)
- flint picks can't mine cobble again
- more foods have groups, some moved

## 0.36.2
- andesite alloy works on cogs too

## 0.36.1
- metal cogs can have their own textures, `textures/block/cogwheel/<metal>.png` for the teeth n `<metal>_hub.png` for the middle

## 0.36.0
- metal cogwheels, right click a cog with an ingot (needs bits n bobs)

## 0.35.8
- steps n vertical steps are out of the shape menu again, vertical stairs stay

## 0.35.7
- no more burning dried kelp blocks or cardboard
- blaze rods smelt 18, resin 3

## 0.35.6
- coal smelts 9, charcoal 3, lava 99
- coal blocks don't burn anymore
- lead doesn't melt in cauldrons by default

## 0.35.5
- flint pickaxes can mine cobble n mossy cobble

## 0.35.4
- firestarter takes rope now, still string if you have no rope mod

## 0.35.3
- steps, vertical steps n vertical stairs are in the shape menu now

## 0.35.2
- cauldrons are stone, tree taps are copper
- campfire has a shape now, 2 sticks over 2 logs
- the stones tag is called stones again

## 0.35.1
- pebbles make cobble, not gravel

## 0.35.0
- villagers can work at any block you want, set it in the config

## 0.34.0
- copper knife is its own knife now, diamond knife is back to being diamond

## 0.33.4
- copper knife looks like a copper knife

## 0.33.3
- copper tools n armor use the real minecraft copper textures now, icons too

## 0.33.2
- the kiln looks like a kiln

## 0.33.1
- copper armor looks like copper when you wear it

## 0.33.0
- chainmail is copper armor now, made of copper and smelts back into it

## 0.32.0
- rubber, smelt some resin. belts, funnels, tunnels, spouts and tires take it or dried kelp

## 0.31.2
- any rope works in no man's land recipes and the safety net
- no man's land structures use supplementaries sconces
- crank is redstone crank, hand crank is mechanical crank

## 0.31.1
- adzes take timber frames off, and strip/scrape from dispensers (supplementaries)

## 0.31.0
- compasses work in the nether and the end: nearest nether portal, nearest end gateway

## 0.30.2
- no more placing torches mid fight, offhand does nothing while you hold a sword or axe
- longer cooldown after a good parry

## 0.30.1
- shovels make paths again, adzes don't

## 0.30.0
- hoes are adzes now. they strip, scrape and make paths (sneak for paths), axes and shovels don't
- adzes also mine like an axe, shovel or pickaxe, half as fast

## 0.29.1
- recipe book button is gone too

## 0.29.0
- old copper drops as fresh copper, create's too. waxed stays waxed

## 0.28.2
- settings screen is gone, back to the normal options menu

## 0.28.1
- stony shores, beard moss colors and fallen logs moved to vulgate

## 0.28.0
- terracotta stairs, terracotta bricks and terracotta brick stairs, all 17 colors

## 0.27.5
- fallen trees are logs again, not all bark

## 0.27.4
- beard moss matches the leaves around it

## 0.27.3
- bye bountiful fares

## 0.27.2
- ham and cheese takes 2 bread slices, the porkchop one too

## 0.27.1
- virid wood (subterrous) is azalea wood

## 0.27.0
- smelting metal tools and armor gives the ingots back (most of them anyway)
- tripwire hooks are just hooks, and you get one per craft

## 0.26.3
- new toolbelt recipe
- shears are copper now

## 0.26.2
- parries are a bit louder

## 0.26.1
- firestarter takes a moment to get going now

## 0.26.0
- new early game: mud cob, mud bricks, firestarter, campfire glass, kiln, copper crafting table, blast furnace from bricks, lead smithing table
- ores in stone can be mined with flint now
- kilns wont take iron and theres no furnace recipe for it anymore, thats what the blast furnace is for
- furnace is a kiln, bricks are clay bricks, stone is shale, deepslate is slate

## 0.25.0
- iron tools are made on the smithing table now
- toolbelt: gives you a 3x3 crafting grid in your inventory, for keeps
- smithing table got tidied up a bit

## 0.24.0
- flint tools and copper tools, new textures, names and recipes (wooden pickaxe/axe/hoe/spear are flint, stone tools are copper)
- tool handles: wax, leather and a stick

## 0.23.1
- parries have their own sound now, and a short cooldown after landing one so you dont parry twice by accident
- no mans land doesnt put silt and gravel on stony shores anymore

## 0.23.0
- prospecting kit shows its findings above the hotbar
- under the hood cleanup for broken items, azaleas and smithing tooltips
- dark oak is yew, jungle wood is mahogany, hoary is fig, lapisberries are blueberries, endermen are voiders, ender pearls, chests and eyes too (names only, works on modded wood too)

## 0.22.0
- prospecting kit: right click stone to see what ores and veins the biome has
- tuning fork: resonates differently the closer you are to an amethyst or quartzite geode or a vein, hold something in your offhand to tune it
- enemy projectiles are slower so you can dodge them (same arc, so they still aim right)
- parried mobs still get knocked back
- parrying uses the old sword block pose

## 0.21.0
- right click with a sword or axe to parry
- parried guys get stunned and take extra damage, axes can still jump crit for a double crit
- swords can knock arrows back
- hitboxes are full blocks now

## 0.20.0
- spiders spit webs at you from range
- skeletons have less health but pull out swords up close and keep their distance otherwise
- pillagers go get their friends, pull swords up close and flank you in bigger groups
- a pillager on its own runs off

## 0.19.0
- blocks can need the right tool to break at all
- tools can be weaker underground (below sea level)
- explosions can have mining levels too

## 0.18.0
- sheep dont drop wool, golems dont drop iron, skeletons dont drop arrows or bows, zombies dont drop anything, spiders dont drop eyes
- no nether portals
- arrows fly way flatter
- arrows you shoot into mobs can come back when they die
- no baby zombies
- creepers dont blow up blocks anymore, they leave glow lichen
- bows fire from 0.8s, dead accurate and crit for half a sec after full draw
- bows do 5, 8 on crit, crossbows do 10, no more random damage
- way more lichen
- bow and crossbow arrow speed are configurable

## 0.17.1
- config is config/lizard_core.toml now (old .properties gets carried over)

## 0.17.0
- espresso stuff moved to its own packs, lizard core is just lizard core now
- storage blocks and raw ore blocks stonecut 1 to 4, no more uncrafting them
- raw ore blocks drop themselves again
- gristmill takes nml flowers and stuff, bountiful fares dyes work in create and fd
- bunch of recipe tweaks are always on now
- food groups split per mod
- default options come from config/lizard_core/defaultoptions.txt

## 0.16.0
- world modifiers are gone for now
- quills too
- no more sparks
- base stone is a datapack thing now
- kinesis is out
- villages are normal again

## 0.15.0
- its lizard core now

## 0.14.0
- no more advancements (for now)

## 0.13.2
- oak canopies dont spawn mobs in daytime, shade is back

## 0.13.1
- dark oak is yew now

## 0.13.0
- oak trees let light through

## 0.12.0
- stuff with durability goes broken instead of breaking
- new settings screen
- sparks when your tool is too weak
- torchflowers glow
- azaleas dont bonemeal into trees anymore
- no "applies to" on smithing templates
- sleeping shows tips instead of chat
- recipe book tracking off
- faster /locate and maps
- some memory leak fixes
- jungle wood is mahogany now

## 0.11.6
- more blocks dont float

## 0.11.5
- raw blocks too

## 0.11.4
- veins dont float in caves anymore

## 0.11.3
- less mud

## 0.11.2
- worldgen fixes actually apply now

## 0.11.1
- swamps and oases look less muddy
- buffer tweaks

## 0.11.0
- jungles dont touch deserts anymore
- new biomes in between

## 0.10.2
- less floaty terrain

## 0.10.1
- digesting foods just dont get eaten, no message or hand bob

## 0.10.0
- quills can find biomes too (or any biome / biome tag)
- biome quills from cartographers and the wandering trader

## 0.9.0
- bread slices, cut bread on a cutting board. sandwiches and burgers use 2 now

## 0.8.1
- sandwiches are hearty again, so are stuffed potato and gnocchi

## 0.8.0
- travelers quill, cartographers sell them instead of explorer maps. it finds the structure and turns into a map
- outpost quills at apprentice cartographers

## 0.7.6
- veggie omelet is wholesome

## 0.7.5
- more food group fixes, pasta and rice are invigorating, roasts are hearty

## 0.7.4
- pumpkin pie and pizza are invigorating

## 0.7.3
- dumplings are vegetable dumplings now

## 0.7.2
- raw ore blocks drop 9 raw ore now, cant cut them anymore

## 0.7.1
- food tooltips say what kind of food it is instead of regen speed
- renamed the food group tags

## 0.7.0
- cant stack the same food group while its still digesting (melancholic hunger)
- food group tags

## 0.6.0
- underground stone depends on the biome above now
- terralith stone caves gone, their boulders n roots still show up sometimes
- ores n veins work in the new stones

## 0.2.0
- no more stronghold portal rooms
- tool handle
