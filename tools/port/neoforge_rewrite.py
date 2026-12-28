"""N1 one-time helper: mechanical Forge 1.20.1 -> NeoForge 1.21.1 renames in Java sources (packages, a few types).
Everything that changes behaviour or API shape is ported by hand; this only does what is a pure rename.
Usage: python tools/port/neoforge_rewrite.py src"""
import re
import sys
from pathlib import Path

PACKAGES = [  # most specific first
    ('net.minecraftforge.eventbus.api.', 'net.neoforged.bus.api.'),
    ('net.minecraftforge.fml.', 'net.neoforged.fml.'),
    ('net.minecraftforge.api.distmarker.', 'net.neoforged.api.distmarker.'),
    ('net.minecraftforge.forgespi.', 'net.neoforged.neoforgespi.'),
    ('net.minecraftforge.common.crafting.conditions.', 'net.neoforged.neoforge.common.conditions.'),
    ('net.minecraftforge.common.extensions.IForgeMenuType', 'net.neoforged.neoforge.common.extensions.IMenuTypeExtension'),
    ('net.minecraftforge.common.ForgeConfigSpec', 'net.neoforged.neoforge.common.ModConfigSpec'),
    ('net.minecraftforge.common.MinecraftForge', 'net.neoforged.neoforge.common.NeoForge'),
    ('net.minecraftforge.common.ForgeMod', 'net.neoforged.neoforge.common.NeoForgeMod'),
    ('net.minecraftforge.common.ForgeHooks', 'net.neoforged.neoforge.common.CommonHooks'),
    ('net.minecraftforge.common.ToolActions', 'net.neoforged.neoforge.common.ItemAbilities'),
    ('net.minecraftforge.common.ToolAction', 'net.neoforged.neoforge.common.ItemAbility'),
    ('net.minecraftforge.event.ForgeEventFactory', 'net.neoforged.neoforge.event.EventHooks'),
    ('net.minecraftforge.registries.ForgeRegistries', 'net.minecraft.core.registries.BuiltInRegistries'),
    ('net.minecraftforge.registries.RegistryObject', 'net.neoforged.neoforge.registries.DeferredHolder'),
    ('net.minecraftforge.', 'net.neoforged.neoforge.'),
]
TOKENS = [
    (r'\bForgeConfigSpec\b', 'ModConfigSpec'),
    (r'\bMinecraftForge\.EVENT_BUS\b', 'NeoForge.EVENT_BUS'),
    (r'\bIForgeMenuType\b', 'IMenuTypeExtension'),
    (r'\bForgeHooks\b', 'CommonHooks'),
    (r'\bForgeEventFactory\b', 'EventHooks'),
    (r'\bToolActions\b', 'ItemAbilities'),
    (r'\bToolAction\b', 'ItemAbility'),
    (r'\bForgeMod\b', 'NeoForgeMod'),
    (r'@Mod\.EventBusSubscriber\b', '@EventBusSubscriber'),
    (r'\bMod\.EventBusSubscriber\.Bus\b', 'EventBusSubscriber.Bus'),
    (r'This file is part of MineFantasy Reforged \(1\.20\.1 port\)', 'This file is part of MineFantasy Reforged (1.21.1 port)'),
]
REGISTRIES = {'ITEMS': 'ITEM', 'BLOCKS': 'BLOCK', 'ENTITY_TYPES': 'ENTITY_TYPE', 'BLOCK_ENTITY_TYPES': 'BLOCK_ENTITY_TYPE',
              'MENU_TYPES': 'MENU', 'RECIPE_SERIALIZERS': 'RECIPE_SERIALIZER', 'RECIPE_TYPES': 'RECIPE_TYPE',
              'SOUND_EVENTS': 'SOUND_EVENT', 'MOB_EFFECTS': 'MOB_EFFECT', 'ATTRIBUTES': 'ATTRIBUTE', 'FLUIDS': 'FLUID',
              'POTIONS': 'POTION', 'PARTICLE_TYPES': 'PARTICLE_TYPE', 'FEATURES': 'FEATURE', 'PAINTING_VARIANTS': 'PAINTING_VARIANT'}


def rewrite(text):
    for a, b in PACKAGES:
        text = text.replace(a, b)
    for a, b in TOKENS:
        text = re.sub(a, b, text)
    for a, b in REGISTRIES.items():
        text = re.sub(r'\bForgeRegistries\.' + a + r'\b', 'BuiltInRegistries.' + b, text)
    if '@EventBusSubscriber' in text and 'import net.neoforged.fml.common.EventBusSubscriber;' not in text:
        text = text.replace('import net.neoforged.fml.common.Mod;', 'import net.neoforged.fml.common.EventBusSubscriber;\nimport net.neoforged.fml.common.Mod;', 1)
    return text


changed = 0
for path in Path(sys.argv[1]).rglob('*.java'):
    old = path.read_text(encoding='utf-8')
    new = rewrite(old)
    if new != old:
        path.write_text(new, encoding='utf-8')
        changed += 1
print(f'{changed} files rewritten')
