# Changelog

Adds custom color gradients to Spell Styles, supporting up to 3 colors.

Adds a config and in-game slider in the settings pagee to lower the spellbook when rendered in first-person

Interacting with a spellbook in hand will no longer trigger spells on successful interactions (no more blowing up
doors!)

Spell Styles has been reworked and now shows a complete list of all configurable glyphs in your slot, rather than hiding
each one behind a menu.

Makes turret touch targeting more consistent for block placing or manipulating glyph. Fixes redstone, rune, place block,
prestidigitation, light, ignite, exchange, grow, mageblock

Standardizes how rotations and positions are handled for turrets and rotating turrets, movement spells and damaging
spells should now knock entities back correctly with respect to the actual turret orientation

Fixes exchange not placing blocks with the correct orientation

Fixes turret hitboxes, rotation turret hitbox is now a full block when holding a dominion wand, projectiles now spawn
closer to the turret

Fixes rotating turret inconsistently targeting entities

Fixes jagged animation on rotating turrets

Fixes place block + sensitive placing blocks in the incorrect direction when the fake player gets rotated

Rotating turrets now cast firework from the correct position on the turret nozzle

Fixes Toss not correctly finding items with multiple adjacent inventories

Fixes nook and lily run animations

Fixes potion diffuser not being disabled with redstone signal (qther)