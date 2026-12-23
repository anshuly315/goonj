"""Puts one finished build on the project's PUBLIC releases page, where the app looks for updates.

Usage: python scripts/publish_update.py 125 notes.txt [folder]

Uploads files only: no commit or branch is pushed, though GitHub adds a tag "build-125".
The release stays a draft until its files are up, so a phone never sees half of one.
Signs in with the GitHub login git already has on this computer; it is never printed.
"""
import json, pathlib, subprocess, sys, urllib.request

REPO = "https://api.github.com/repos/anshuly315/goonj"


def main():
    build, notes = int(sys.argv[1]), pathlib.Path(sys.argv[2]).read_text(encoding="utf-8")
    folder = pathlib.Path(sys.argv[3] if len(sys.argv) > 3 else "build/updates")
    files = [folder / f"Goonj-{build}-{abi}.apk" for abi in ("arm64-v8a", "x86_64")]
    missing = [str(f) for f in files if not f.exists()]
    if missing:
        sys.exit(f"Not built yet: {missing}")
    login = subprocess.run(["git", "credential", "fill"], input="protocol=https\nhost=github.com\n\n",
                           capture_output=True, text=True, check=True).stdout
    token = dict(l.split("=", 1) for l in login.splitlines() if "=" in l)["password"]

    def call(method, url, data=None, kind="application/json"):
        request = urllib.request.Request(url, data=data, method=method, headers={
            "Authorization": f"Bearer {token}", "Accept": "application/vnd.github+json", "Content-Type": kind})
        with urllib.request.urlopen(request, timeout=600) as answer:
            return json.load(answer)

    release = call("POST", f"{REPO}/releases", json.dumps({
        "tag_name": f"build-{build}", "name": f"Goonj build {build}", "body": notes, "draft": True}).encode())
    upload = release["upload_url"].split("{")[0]
    for f in files:
        asset = call("POST", f"{upload}?name={f.name}", f.read_bytes(), "application/vnd.android.package-archive")
        print(asset["name"], asset["size"], asset.get("digest"))
    done = call("PATCH", f"{REPO}/releases/{release['id']}", json.dumps({"draft": False, "make_latest": "true"}).encode())
    print("Published", done["html_url"])


if __name__ == "__main__":
    main()
