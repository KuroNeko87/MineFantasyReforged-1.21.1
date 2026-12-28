"""N1 one-time helper: RegistryObject<X> -> DeferredHolder<R, X>, with the registry type R taken from X (or the file)."""
import re
import sys
from pathlib import Path

PREFIX = {'EntityType<': 'EntityType<?>', 'BlockEntityType<': 'BlockEntityType<?>', 'MenuType<': 'MenuType<?>',
          'RecipeType<': 'RecipeType<?>', 'RecipeSerializer<': 'RecipeSerializer<?>',
          'PlacementModifierType<': 'PlacementModifierType<?>'}


def registry_of(x, path):
    x = x.strip()
    for p, r in PREFIX.items():
        if x.startswith(p):
            return r
    if x in ('CreativeModeTab', 'SoundEvent'):
        return x
    if x.endswith('Block') or (x == 'T' and path.name == 'MFRBlocks.java'):
        return 'Block'
    return 'Item'


def args_end(text, start):
    depth = 0
    for i in range(start, len(text)):
        c = text[i]
        if c == '<':
            depth += 1
        elif c == '>':
            depth -= 1
            if depth == 0:
                return i
    raise ValueError


for path in Path(sys.argv[1]).rglob('*.java'):
    text = path.read_text(encoding='utf-8')
    if 'RegistryObject<' not in text:
        continue
    out, i = [], 0
    while True:
        j = text.find('RegistryObject<', i)
        if j < 0:
            out.append(text[i:])
            break
        k = args_end(text, j + len('RegistryObject'))
        x = text[j + len('RegistryObject<'):k]
        out.append(text[i:j] + 'DeferredHolder<' + registry_of(x, path) + ', ' + x + '>')
        i = k + 1
    text = ''.join(out)
    if 'import net.neoforged.neoforge.registries.DeferredHolder;' not in text:
        text = re.sub(r'(\npackage [^;]+;\n)', r'\1\nimport net.neoforged.neoforge.registries.DeferredHolder;', text, count=1)
    path.write_text(text, encoding='utf-8')
    print(path)
