"""Check that 64-bit native libraries in an Android App Bundle support 16 KB pages."""

import struct
import sys
import zipfile


def load_alignments(blob: bytes) -> list[int]:
    if blob[:4] != b"\x7fELF" or blob[4] != 2:
        return []
    endian = "<" if blob[5] == 1 else ">"
    program_offset = struct.unpack_from(endian + "Q", blob, 32)[0]
    entry_size, entry_count = struct.unpack_from(endian + "HH", blob, 54)
    alignments = []
    for index in range(entry_count):
        offset = program_offset + index * entry_size
        if struct.unpack_from(endian + "I", blob, offset)[0] == 1:  # PT_LOAD
            alignments.append(struct.unpack_from(endian + "Q", blob, offset + 48)[0])
    return alignments


def main(path: str) -> int:
    incompatible = []
    with zipfile.ZipFile(path) as bundle:
        for name in bundle.namelist():
            if not name.startswith("base/lib/") or not name.endswith(".so"):
                continue
            alignments = load_alignments(bundle.read(name))
            if alignments and any(value < 16384 for value in alignments):
                incompatible.append((name, alignments))
    if incompatible:
        for name, alignments in incompatible:
            print(f"FAIL {name}: PT_LOAD alignments {alignments}")
        return 1
    print("All 64-bit native libraries have 16 KB PT_LOAD alignment.")
    return 0


if __name__ == "__main__":
    if len(sys.argv) != 2:
        raise SystemExit("Usage: check_aab_elf_alignment.py <app-bundle.aab>")
    raise SystemExit(main(sys.argv[1]))
