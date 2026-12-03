"""Repacks an unsigned APK without ZIP metadata/extra fields for BLA Counter-REA processing."""

import struct
import sys
import zipfile
import zlib


def repack_unsigned_apk(src_apk: str, dst_apk: str) -> None:
    local_chunks: list[bytes] = []
    central_chunks: list[bytes] = []
    offset = 0

    with zipfile.ZipFile(src_apk, "r") as zf:
        entries: list[tuple[str, bytes, int]] = []
        for info in zf.infolist():
            if info.filename.startswith("META-INF/"):
                continue
            data = zf.read(info.filename)
            method = 0 if info.compress_type == zipfile.ZIP_STORED else 8
            entries.append((info.filename, data, method))

    for name, data, method in entries:
        name_bytes = name.encode("ascii")
        uncomp_size = len(data)
        crc = zlib.crc32(data) & 0xFFFFFFFF
        if method == 0:
            comp_data = data
        else:
            comp = zlib.compressobj(zlib.Z_DEFAULT_COMPRESSION, zlib.DEFLATED, -15)
            comp_data = comp.compress(data) + comp.flush()
        comp_size = len(comp_data)

        local_hdr = struct.pack(
            "<IHHHHHIIIHH",
            0x04034B50,
            20,
            0,
            method,
            0,
            0,
            crc,
            comp_size,
            uncomp_size,
            len(name_bytes),
            0,
        )
        local_chunks.extend((local_hdr, name_bytes, comp_data))

        central_hdr = struct.pack(
            "<IHHHHHHIIIHHHHHII",
            0x02014B50,
            20,
            20,
            0,
            method,
            0,
            0,
            crc,
            comp_size,
            uncomp_size,
            len(name_bytes),
            0,
            0,
            0,
            0,
            0,
            offset,
        )
        central_chunks.extend((central_hdr, name_bytes))
        offset += len(local_hdr) + len(name_bytes) + comp_size

    central_data = b"".join(central_chunks)
    eocd = struct.pack(
        "<IHHHHIIH",
        0x06054B50,
        0,
        0,
        len(entries),
        len(entries),
        len(central_data),
        offset,
        0,
    )

    with open(dst_apk, "wb") as out:
        for chunk in local_chunks:
            out.write(chunk)
        out.write(central_data)
        out.write(eocd)


if __name__ == "__main__":
    if len(sys.argv) != 3:
        raise SystemExit("Usage: repack_unsigned_apk.py <src.apk> <dst_unsigned.apk>")
    repack_unsigned_apk(sys.argv[1], sys.argv[2])
