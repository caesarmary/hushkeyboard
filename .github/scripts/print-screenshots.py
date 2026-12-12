"""Prints each screenshot into the job log as base64 (half size, JPEG), between markers,
so they can be read back from the log without downloading the artifact zip."""
import base64, io, pathlib, sys
from PIL import Image

folder = pathlib.Path(sys.argv[1])
for png in sorted(folder.glob("*.png")):
    img = Image.open(png).convert("RGB")
    img = img.resize((img.width // 2, img.height // 2))
    buf = io.BytesIO()
    img.save(buf, "JPEG", quality=80)
    data = base64.b64encode(buf.getvalue()).decode()
    print(f"=====SHOT {png.stem}=====")
    for i in range(0, len(data), 120):
        print(data[i:i + 120])
    print("=====END=====")
