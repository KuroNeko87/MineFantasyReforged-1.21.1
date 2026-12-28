"""N1 one-time helper: new ResourceLocation(a, b) -> ResourceLocation.fromNamespaceAndPath(a, b), new ResourceLocation(s)
-> ResourceLocation.parse(s) (the constructors are private in 1.21)."""
import sys
from pathlib import Path

NEEDLE = 'new ResourceLocation('
for path in Path(sys.argv[1]).rglob('*.java'):
    text = path.read_text(encoding='utf-8')
    if NEEDLE not in text:
        continue
    out, i = [], 0
    while (j := text.find(NEEDLE, i)) >= 0:
        k = j + len(NEEDLE)
        depth, commas, m = 1, 0, k
        while depth:
            c = text[m]
            if c in '([{':
                depth += 1
            elif c in ')]}':
                depth -= 1
            elif c == ',' and depth == 1:
                commas += 1
            elif c == '"':
                m += 1
                while text[m] != '"':
                    m += 2 if text[m] == '\\' else 1
            m += 1
        out.append(text[i:j] + ('ResourceLocation.fromNamespaceAndPath(' if commas else 'ResourceLocation.parse('))
        i = k
    out.append(text[i:])
    path.write_text(''.join(out), encoding='utf-8')
    print(path)
