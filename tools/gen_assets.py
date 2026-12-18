"""Generates Hollow Bend assets: whisper sound, note item models, loot table,
and nine structure templates (gzipped NBT) with their worldgen JSON."""
import gzip
import json
import math
import os
import random
import struct
import subprocess
import wave

ROOT = '/home/claude/hollowbend/src/main/resources'
NS = 'hollowbend'
ASSETS = f'{ROOT}/assets/{NS}'
DATA = f'{ROOT}/data/{NS}'
DATA_VERSION = 4189  # Minecraft 1.21.4


def write_json(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'w', encoding='utf-8') as f:
        json.dump(obj, f, indent=2, ensure_ascii=False)
        f.write('\n')


# ---------- Sound: filtered noise whisper, converted to OGG with ffmpeg ----------
def make_whisper(path_ogg):
    rate, seconds = 22050, 3.0
    n = int(rate * seconds)
    rnd = random.Random(7)
    samples = []
    lp = 0.0
    for i in range(n):
        t = i / rate
        noise = rnd.uniform(-1, 1)
        lp = lp * 0.85 + noise * 0.15  # simple low-pass to make it breathy
        # Slow swelling and breathing envelope, fades at both ends
        env = (math.sin(math.pi * t / seconds) ** 2) * (0.55 + 0.45 * math.sin(2 * math.pi * 0.7 * t))
        samples.append(int(max(-1, min(1, lp * 2.5)) * env * 0.7 * 32767))
    wav_path = '/tmp/whisper.wav'
    with wave.open(wav_path, 'wb') as w:
        w.setnchannels(1)
        w.setsampwidth(2)
        w.setframerate(rate)
        w.writeframes(struct.pack('<%dh' % n, *samples))
    os.makedirs(os.path.dirname(path_ogg), exist_ok=True)
    subprocess.run(['ffmpeg', '-y', '-loglevel', 'error', '-i', wav_path,
                    '-c:a', 'libvorbis', '-q:a', '3', path_ogg], check=True)


# ---------- NBT writer (big-endian, gzipped), enough for structure templates ----------
def w_str(s):
    b = s.encode('utf-8')
    return struct.pack('>H', len(b)) + b


def I(v):
    return (3, v)


def S(v):
    return (8, v)


def L(etag, items):
    return (9, (etag, items))


def C(d):
    return (10, d)


def payload(tag, v):
    if tag == 1:
        return struct.pack('>b', v)
    if tag == 3:
        return struct.pack('>i', v)
    if tag == 8:
        return w_str(v)
    if tag == 9:
        etag, items = v
        return struct.pack('>bi', etag, len(items)) + b''.join(payload(etag, x) for x in items)
    if tag == 10:
        out = b''
        for k, (t, val) in v.items():
            out += bytes([t]) + w_str(k) + payload(t, val)
        return out + b'\x00'
    raise ValueError(tag)


def nbt_bytes(root_dict):
    return gzip.compress(b'\x0a' + w_str('') + payload(10, root_dict))


# ---------- Structure builder ----------
class Grid:
    def __init__(self):
        self.blocks = {}

    def set(self, x, y, z, name, props=None, chest=False):
        self.blocks[(x, y, z)] = (name, props, chest)

    def fill(self, x0, y0, z0, x1, y1, z1, name, props=None):
        for x in range(x0, x1 + 1):
            for y in range(y0, y1 + 1):
                for z in range(z0, z1 + 1):
                    self.set(x, y, z, name, props)

    def house(self, ox, oz, w, d, h, walls, floor, roof, chest=True, torch=True):
        # Floor at y=0, walls y=1..h, roof at y=h+1, doorway on the south side.
        self.fill(ox, 0, oz, ox + w - 1, 0, oz + d - 1, floor)
        for y in range(1, h + 1):
            for x in range(ox, ox + w):
                for z in range(oz, oz + d):
                    if x in (ox, ox + w - 1) or z in (oz, oz + d - 1):
                        self.set(x, y, z, walls)
        self.fill(ox, h + 1, oz, ox + w - 1, h + 1, oz + d - 1, roof)
        door_x = ox + w // 2
        self.set(door_x, 1, oz + d - 1, 'minecraft:air')
        self.set(door_x, 2, oz + d - 1, 'minecraft:air')
        if chest:
            self.set(ox + 2, 1, oz + 2, 'minecraft:chest',
                     {'facing': 'north', 'type': 'single', 'waterlogged': 'false'}, chest=True)
        if torch:
            self.set(ox + w - 2, 1, oz + d - 2, 'minecraft:torch')

    def export(self):
        xs = [k[0] for k in self.blocks]
        ys = [k[1] for k in self.blocks]
        zs = [k[2] for k in self.blocks]
        mx, my, mz = min(xs), min(ys), min(zs)
        size = (max(xs) - mx + 1, max(ys) - my + 1, max(zs) - mz + 1)
        palette, index = [], {}
        blocks = []
        for (x, y, z), (name, props, chest) in sorted(self.blocks.items()):
            key = (name, tuple(sorted(props.items())) if props else None)
            if key not in index:
                entry = {'Name': S(name)}
                if props:
                    entry['Properties'] = C({k: S(v) for k, v in props.items()})
                index[key] = len(palette)
                palette.append(entry)
            entry = {'pos': L(3, [x - mx, y - my, z - mz]), 'state': I(index[key])}
            if chest:
                entry['nbt'] = C({'id': S('minecraft:chest'),
                                  'LootTable': S(f'{NS}:chests/hollow_bend')})
            blocks.append(entry)
        return {
            'DataVersion': I(DATA_VERSION),
            'size': L(3, list(size)),
            'palette': L(10, palette),
            'blocks': L(10, blocks),
            'entities': L(10, []),
        }


def build_structures():
    S_ = {}

    g = Grid()  # abandoned village: two houses with broken walls
    g.house(0, 0, 7, 6, 4, 'minecraft:oak_planks', 'minecraft:cobblestone', 'minecraft:oak_slab')
    g.house(9, 0, 7, 6, 4, 'minecraft:oak_planks', 'minecraft:cobblestone', 'minecraft:oak_slab')
    for x, y, z in [(0, 2, 3), (15, 3, 2), (12, 2, 0)]:
        g.set(x, y, z, 'minecraft:air')
    S_['abandoned_village'] = g

    g = Grid()  # slender house: spruce house with blood on the floor
    g.house(0, 0, 9, 7, 4, 'minecraft:spruce_planks', 'minecraft:spruce_planks', 'minecraft:dark_oak_slab')
    for x, z in [(2, 2), (3, 2), (2, 3), (6, 4), (6, 5)]:
        g.set(x, 0, z, 'minecraft:red_concrete')
    S_['slender_house'] = g

    g = Grid()  # forest cabin: mossy walls with bookshelves
    g.house(0, 0, 7, 7, 3, 'minecraft:mossy_cobblestone', 'minecraft:spruce_planks', 'minecraft:spruce_planks')
    for z in range(1, 6):
        g.set(5, 1, z, 'minecraft:bookshelf')
        g.set(5, 2, z, 'minecraft:bookshelf')
    S_['forest_cabin'] = g

    g = Grid()  # research station: iron walls, concrete floor
    g.house(0, 0, 9, 7, 4, 'minecraft:iron_block', 'minecraft:gray_concrete', 'minecraft:gray_concrete')
    S_['research_station'] = g

    g = Grid()  # bunker: cracked stone bricks, hatch in the roof
    g.house(0, 0, 7, 7, 4, 'minecraft:cracked_stone_bricks', 'minecraft:stone_bricks', 'minecraft:stone_bricks')
    g.set(3, 5, 3, 'minecraft:air')
    S_['bunker'] = g

    g = Grid()  # symbol forest: stripped birch pillars with red marks
    for px, pz in [(1, 1), (5, 1), (3, 3), (1, 5), (5, 5)]:
        for y in range(0, 5):
            g.set(px, y, pz, 'minecraft:stripped_birch_log', {'axis': 'y'})
        g.set(px + 1, 2, pz, 'minecraft:red_wool')
        g.set(px - 1, 3, pz, 'minecraft:red_wool')
    S_['symbol_forest'] = g

    g = Grid()  # mass grave: dirt pit with bone blocks
    g.fill(0, 0, 0, 8, 0, 8, 'minecraft:coarse_dirt')
    for x, z in [(2, 2), (4, 3), (6, 6), (3, 6)]:
        g.set(x, 1, z, 'minecraft:bone_block', {'axis': 'y'})
        g.set(x, 0, z, 'minecraft:soul_sand')
    S_['mass_grave'] = g

    g = Grid()  # secret lab: deepslate tiles
    g.house(0, 0, 7, 7, 4, 'minecraft:deepslate_tiles', 'minecraft:polished_deepslate', 'minecraft:polished_deepslate')
    S_['secret_lab'] = g

    g = Grid()  # last refuge: small cobblestone hut
    g.house(0, 0, 5, 5, 3, 'minecraft:cobblestone', 'minecraft:oak_planks', 'minecraft:oak_planks')
    S_['last_refuge'] = g

    return S_


STRUCTURE_NAMES = ['abandoned_village', 'slender_house', 'forest_cabin', 'research_station', 'bunker',
                   'symbol_forest', 'mass_grave', 'secret_lab', 'last_refuge']


def write_structures():
    grids = build_structures()
    assert set(grids) == set(STRUCTURE_NAMES), 'structure list mismatch'
    for name in STRUCTURE_NAMES:
        g = grids[name]
        path = f'{DATA}/structure/{name}.nbt'
        os.makedirs(os.path.dirname(path), exist_ok=True)
        with open(path, 'wb') as f:
            f.write(nbt_bytes(g.export()))

        write_json(f'{DATA}/worldgen/structure/{name}.json', {
            'type': 'minecraft:jigsaw',
            'biomes': '#minecraft:is_overworld',
            'step': 'surface_structures',
            'spawn_overrides': {},
            'start_pool': f'{NS}:{name}',
            'size': 1,
            'max_distance_from_center': 40,
            'start_height': {'absolute': 0},
            'project_start_to_heightmap': 'WORLD_SURFACE_WG',
            'terrain_adaptation': 'beard_thin',
        })
        write_json(f'{DATA}/worldgen/template_pool/{name}.json', {
            'fallback': 'minecraft:empty',
            'elements': [{
                'weight': 1,
                'element': {
                    'element_type': 'minecraft:single_pool_element',
                    'location': f'{NS}:{name}',
                    'projection': 'rigid',
                    'processors': 'minecraft:empty',
                },
            }],
        })

    # One structure set for all nine, so they keep their spacing from each other.
    write_json(f'{DATA}/worldgen/structure_set/hollow_bend.json', {
        'structures': [{'structure': f'{NS}:{n}', 'weight': 1} for n in STRUCTURE_NAMES],
        'placement': {
            'type': 'minecraft:random_spread',
            'spacing': 40,
            'separation': 16,
            'salt': 918273,
            'spread_type': 'linear',
        },
    })


def write_loot_and_items():
    write_json(f'{DATA}/loot_table/chests/hollow_bend.json', {
        'type': 'minecraft:chest',
        'pools': [{
            'rolls': 1,
            'entries': [{'type': 'minecraft:item', 'name': f'{NS}:field_note_{i}', 'weight': 2}
                        for i in range(1, 7)] + [
                {'type': 'minecraft:item', 'name': 'minecraft:bread', 'weight': 3},
            ],
        }],
    })
    for i in range(1, 7):
        write_json(f'{ASSETS}/models/item/field_note_{i}.json', {
            'parent': 'minecraft:item/generated',
            'textures': {'layer0': 'minecraft:item/paper'},
        })


if __name__ == '__main__':
    make_whisper(f'{ASSETS}/sounds/whisper.ogg')
    write_json(f'{ASSETS}/sounds.json', {
        'whisper': {'subtitle': f'{NS}.subtitle.whisper', 'sounds': [f'{NS}:whisper']},
    })
    write_loot_and_items()
    write_structures()
    print('generated')
