#!/usr/bin/env python3
"""Package tracked source and verified original dependency source archives."""
import concurrent.futures
import hashlib
import json
from pathlib import Path
import subprocess
import sys
import urllib.request
import zipfile

root = Path(__file__).resolve().parent.parent
output = Path(sys.argv[1]).resolve()
files = subprocess.check_output(['git', '-C', str(root), 'ls-files', '-z']).decode().split('\0')
files = [x for x in files if x and not x.startswith('distribution/')]
assert files and 'LICENSE' in files and 'app/build.gradle.kts' in files
manifest = json.loads((root / 'third_party/sources.json').read_text())
dependencies = [f for entry in manifest for f in entry['files']]

def fetch(entry):
    url = entry['url']
    assert url.startswith(('https://dl.google.com/dl/android/maven2/', 'https://repo.maven.apache.org/maven2/'))
    data = urllib.request.urlopen(url, timeout=60).read()
    assert hashlib.sha256(data).hexdigest() == entry['sha256'], 'Dependency checksum mismatch'
    assert Path(entry['file']).name == entry['file']
    return entry['file'], data

with concurrent.futures.ThreadPoolExecutor(max_workers=8) as pool:
    downloaded = list(pool.map(fetch, dependencies))
output.parent.mkdir(parents=True, exist_ok=True)
with zipfile.ZipFile(output, 'w', zipfile.ZIP_DEFLATED) as archive:
    for name in sorted(files):
        assert not name.startswith(('.git/', 'private/'))
        archive.write(root / name, 'QuickLaunch-source/' + name)
    for name, data in sorted(downloaded):
        archive.writestr('QuickLaunch-source/third_party/sources/' + name, data)
print('Complete source archive: %s (%d dependency files)' % (output.name, len(downloaded)))
