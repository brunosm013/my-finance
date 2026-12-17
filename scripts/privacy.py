"""Inspect every commit reachable from the proposed tip without printing private data."""
import re
import subprocess
import sys
from pathlib import Path

BLOCKED = re.compile(
    r"(^|/)(backups?|captures|\.idea|\.gradle|\.kotlin|build)(/|$)"
    r"|(^|/)(my_finance_database[^/]*|google-services\.json|local\.properties|"
    r"(keystore|signing)\.properties|[^/]*service[-_]?account[^/]*\.json|id_(rsa|ed25519))$"
    r"|(^|/)\.env(?!\.example$)(\.|$)"
    r"|\.(apk|aab|apks|jks|keystore|p12|pfx|pem|key|der|log|hprof|zip|tar|gz|7z|rar|"
    r"bak|backup|dump|sql|csv|ofx|qif|qfx|xls[x]?|ods|pdf|db[0-9]*|sqlite[0-9]*)(-(wal|shm|journal))?$",
    re.I,
)
PERSONAL = re.compile(rb"(?i)/[U]sers/[^/\s]+/|/[h]ome/[^/\s]+/|@[^\s<>]+\.local\b|"
                      rb"\b[0-9]{3}\.[0-9]{3}\.[0-9]{3}-[0-9]{2}\b|"
                      rb"\b[A-Z0-9._%+-]+@(?:gmail|hotmail|outlook|icloud|yahoo)\.com\b")


def git(*args):
    return subprocess.check_output(["git", *args])


def reject(reason):
    raise SystemExit("Privacy Guard: " + reason + ". Revise o histórico local antes de enviar.")


def main(tip):
    if git("rev-parse", "--is-shallow-repository").strip() == b"true":
        reject("histórico incompleto")
    revision = git("rev-parse", "--verify", "--end-of-options", tip + "^{commit}").strip().decode()
    private = Path(git("rev-parse", "--git-path", "privacy-private").decode().strip())
    terms = [s.strip().lower() for s in private.read_bytes().splitlines() if s.strip()] if private.exists() else []

    def inspect(data):
        if PERSONAL.search(data) or any(term in data.lower() for term in terms):
            reject("possível identificador pessoal")

    seen = set()
    for commit in git("rev-list", revision).decode().splitlines():
        inspect(git("show", "-s", "--format=%an %ae %cn %ce %B", commit))
        for row in git("ls-tree", "-rz", commit).split(b"\0"):
            if not row:
                continue
            meta, name = row.split(b"\t", 1)
            inspect(name)
            if BLOCKED.search(name.decode(errors="replace")):
                reject("arquivo restrito no commit " + commit[:8])
            _, kind, oid = meta.split()
            if kind != b"blob" or oid in seen:
                continue
            seen.add(oid)
            data = git("cat-file", "blob", oid.decode())
            if data.startswith(b"SQLite format 3\0"):
                reject("base SQLite")
            if b"\0" not in data[:8192]:
                inspect(data)
    print("Privacy Guard OK")


if __name__ == "__main__":
    main(sys.argv[1] if len(sys.argv) > 1 else "HEAD")
