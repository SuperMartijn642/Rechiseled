### Rechiseled 1.3.0.1
- Fixed crash on startup or when loading a world

### Rechiseled 1.3.0
- Chiseled blocks now weigh the same as their source block in Valkyrien Skies
- Added a keybind to open the chisel and a belt slot for it with Curios and Trinkets
- Added exposed, weathered, oxidized and waxed versions of all copper blocks
- Chiseled blocks now keep functions of their source block like beacon bases and portal frames
- Fixed in-world chiseling ignoring claim protection from mods like FTB Chunks
- Fixed vanilla dark prismarine stairs and slabs not being chiselable
- Fixed chisel all dropping items when only armor or offhand slots were empty
- Fixed machines like clickers not being able to chisel blocks by left-clicking with the chisel
- Fixed being unable to join worlds when another mod prevents chiseling recipes from loading

### Rechiseled 1.2.6
- Added Simplified Chinese translations (thanks to Yizhouuu!)
- Added Mexican Spanish translations (thanks to TheLegendofSaram!)
- Updated Ukrainian translations (thanks to Tenwoc!)

### Rechiseled 1.2.5
- Fixed non-connecting blocks also connecting with Fusion 1.3.0
- Fixed texture for Compacted Coal Block

### Rechiseled 1.2.4a
- Fixed blocks not having mining tags

### Rechiseled 1.2.4
- Fixed chisel stack not always updating when shift-clicking items from its slot
- Fixed stack sizes of 128 and greater in the chisel not getting saved correctly

### Rechiseled 1.2.3
- Fixed texture for Edged Block of Amethyst connecting incorrectly

### Rechiseled 1.2.2
- Fixed being able to obtain oversized item stacks from the chisel

### Rechiseled 1.2.1
- Fixed in-world chiseling not working when on a server

### Rechiseled 1.2.0
- Added stairs and slabs for all Rechiseled's decorative blocks
- Overhauled the chiseling screen with a scrollbar, search field, filters, and stairs and slabs
- Blocks can now be chiseled by left-clicking on them with a chisel
- Rechiseled's textures now take up 76% less atlas space
- Chiseling recipes can now have stairs and slabs
- Improved integration with JEI and REI
- Flowers and other vegetation can now be placed on dirt blocks from Rechiseled
- Added stairs and slabs for vanilla chiseling recipe entries
- Chiseling screen now displays more entries at once
- Chiseling screen now shows an indicator for chiselable blocks in your inventory
- Mods can now register plugins to add or modify chiseling recipes
- Added tags for the blocks, stairs, and slabs of each block type in Rechiseled
- Improved lighting of the chiseling screen preview
- Fixed transparent blocks showing internal faces in chiseling screen preview
- Fixed connecting blocks like glass panes not being connected in chiseling screen preview
- Fixed a couple incorrectly aligned textures
- Fixed crashes with the mod Quad

### Rechiseled 1.1.6
- Fixed `RechiseledBlockBuilder#miningTagsFrom` only copying entries from the vanilla data pack
- Fixed datagen errors with newer Fusion versions

### Rechiseled 1.1.5b
- Fix the regular netherite block missing from the netherite chiseling recipe

### Rechiseled 1.1.5a
- Removed cut copper from the copper block chiseling recipe

### Rechiseled 1.1.5
- Added Ukrainian translations (thanks to Un roman!)
- Fixed the names of the red nether brick variants

### Rechiseled 1.1.4a
- Fixed copper blocks not being mineable

### Rechiseled 1.1.4
- Fixed redstone block and blue ice chiseling recipes

### Rechiseled 1.1.3
- Added 94 variants for blue ice, bone block, iron block, lapis block, netherite block, and redstone block
- Added some new variants for stone, cobblestone, and cobbled deepslate

### Rechiseled 1.1.2a
- Added workaround for opening chiseling screen when Ledger is installed

### Rechiseled 1.1.2
- Added an option to ignore missing palette colors in `ChiseledTextureProvider`

### Rechiseled 1.1.1b
- Fusion is now only a client-side dependency

### Rechiseled 1.1.1a
- Fixed `TextureMapping#getSuffixes` not working when mod source is a jar file

### Rechiseled 1.1.1
- Chiseling recipes now work in a similar manner to tags
- Chiseling recipes with overlapping entries will now be merged automatically
- Marked the 'parent' system for chiseling recipes as deprecated

### Rechiseled 1.1.0b
- Fixed missing translations for some blocks

### Rechiseled 1.1.0a
- Fixed crash with Create

### Rechiseled 1.1.0
- Moved model stuff to Fusion
- Added a new block registration API for addons
- Chisel item will now display its held block
- Added 121 new variants for existing blocks
- Added variants for 9 new blocks
- Deprecated model API
- Fixed random missing models

### Rechiseled 1.0.13
- Added a button to toggle whether the preview rotates

### Rechiseled 1.0.12
- Initial release of Rechiseled for Fabric
