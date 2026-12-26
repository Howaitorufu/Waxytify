"""Generate locally, validate locally or validate the exact public release asset."""
import hashlib, json, os, re, subprocess, sys, urllib.request
from pathlib import Path

cert = "76ff54586fa275de511399ed4605f503918b1e800dfc55e4b89b524869032e03"
sdk = Path(os.environ["ANDROID_HOME"]) / "build-tools" / "36.0.0"
feed = Path("stable/latest.json")

def check(condition, message):
    if not condition:
        raise ValueError(message)

def tool(name, *args):
    suffix = (".bat" if name == "apksigner" else ".exe") if os.name == "nt" else ""
    return subprocess.check_output([str(sdk / (name+suffix)), *args]).decode(errors="replace")

def url(version):
    return f"https://github.com/Howaitorufu/Waxytify/releases/download/v{version}/WaxyTify.v{version}.apk"

def validate(data, apk):
    v = data["versionName"]
    check(re.fullmatch(r"\d+\.\d+\.\d+",v) and data["url"] == url(v), "version/url")
    check(type(data["versionCode"]) is int and data["versionCode"] > 0, "code")
    check(type(data["mandatory"]) is bool and isinstance(data["changelog"], str) and data["changelog"].strip(), "notes")
    check(type(data["size"]) is int and 0 < data["size"] <= 250000000, "size")
    if apk is None:
        apk = Path("download.apk")
        with urllib.request.urlopen(data["url"], timeout=60) as stream:
            apk.write_bytes(stream.read(data["size"]+1))
    check(apk.stat().st_size == data["size"], "size")
    check(hashlib.sha256(apk.read_bytes()).hexdigest() == data["sha256"], "SHA-256")
    signed = tool("apksigner", "verify", "--verbose", "--print-certs", str(apk))
    check(re.findall(r"Signer #\d+ certificate SHA-256 digest: (\w+)",signed) == [cert], "certificate")
    package = tool("aapt", "dump", "badging", str(apk)).splitlines()[0]
    check(package.startswith(f"package: name='fr.waxy.waxytify' versionCode='{data['versionCode']}' versionName='{v}'"), package)
    print(package, signed, data["sha256"], sep="\n")

if __name__ == "__main__":
    if sys.argv[1] == "generate":
        _, _, path, version, code, notes = sys.argv
        file = Path(path)
        fields = dict(versionName=version, versionCode=int(code), url=url(version),
                      size=file.stat().st_size, sha256=hashlib.sha256(file.read_bytes()).hexdigest(),
                      changelog=notes, mandatory=False)
        validate(fields, file)
        feed.parent.mkdir(exist_ok=True)
        feed.write_text(json.dumps(fields, ensure_ascii=False, indent=2)+"\n", encoding="utf-8")
    elif sys.argv[1] == "verify":
        validate(json.loads(feed.read_text(encoding="utf-8")), Path(sys.argv[2]) if len(sys.argv)>2 else None)
    else:
        sys.exit("generate | verify")
