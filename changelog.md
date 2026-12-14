### Rechiseled 1.3.0
- Added a keybind to open the chisel and a belt slot for it with Curios and Trinkets
- Fixed swapping with number keys in the chisel screen deleting or duplicating items
- Fixed stairs showing up in the Building Blocks creative tab
- Fixed in-world chiseling ignoring claim protection from mods like FTB Chunks
- Fixed chisel all dropping items when only armor or offhand slots were empty
- Fixed machines like clickers not being able to chisel blocks by left-clicking with the chisel
- Fixed being unable to join worlds when another mod prevents chiseling recipes from loading

### Rechiseled 1.2.6b
- Fixed crash with Had Enough Items

### Rechiseled 1.2.6a
- Fixed crash when holding chisel and looking at blocks that returned a different item for `Block#getItem` than what is stored in Minecraft's block to item map

### Rechiseled 1.2.6
- Added Simplified Chinese translations (thanks to Yizhouuu!)
- Added Mexican Spanish translations (thanks to TheLegendofSaram!)
- Updated Ukrainian translations (thanks to Tenwoc!)

### Rechiseled 1.2.5
- Fixed non-connecting blocks also connecting with Fusion 1.3.0
- Fixed texture for Compacted Coal Block

### Rechiseled 1.2.4
- Fixed chisel stack not always updating when shift-clicking items from its slot
- Fixed stack sizes of 128 and greater in the chisel not getting saved correctly

### Rechiseled 1.2.3
- Fixed JEI buttons quick craft button not working
- Fixed texture for Edged Block of Amethyst connecting incorrectly

### Rechiseled 1.2.2
- Fixed being able to obtain oversized item stacks from the chisel
- Fixed crash with Just Enough Items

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
- Fixed crashes when pressing pick block button on some Rechiseled blocks
- Fixed crashes with Hwyla, Jade, and The One Probe

### Rechiseled 1.1.6
- Fixed datagen errors with newer Fusion versions

### Rechiseled 1.1.5b
- Fixed chiseling recipes not getting loaded

### Rechiseled 1.1.5a
- Fixed hardcoded namespace in `ChiseledTextureProvider`

### Rechiseled 1.1.5
- Added Ukrainian translations (thanks to Un roman!)
- Fixed the names of the red nether brick variants

### Rechiseled 1.1.4
- Fixed redstone block chiseling recipe

### Rechiseled 1.1.3
- Added 94 variants for blue ice, bone block, iron block, lapis block, netherite block, and redstone block
- Added some new variants for stone, cobblestone, and cobbled deepslate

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
- Fix connecting variants of blocks taking forever to break

### Rechiseled 1.0.11
- Updated to core library 1.1
- Fixed the chisel item's max stack size being 64