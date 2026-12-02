#!/usr/bin/env python3
"""Verify a pre-signed APK without signing or changing it."""
import hashlib
import json
import os
from pathlib import Path
import re
import subprocess
import sys
import zipfile

ROOT = Path(__file__).resolve().parent.parent

def run(*args):
    return subprocess.check_output(args, text=True, stderr=subprocess.STDOUT)

def verify(apk):
    policy = json.loads((ROOT / 'release/release.json').read_text())
    certificate = (ROOT / 'release/signing-certificate.sha256').read_text().strip()
    assert re.fullmatch('[0-9a-f]{64}', certificate), 'Invalid certificate policy'
    blob = apk.read_bytes()
    assert hashlib.sha256(blob).hexdigest() == policy['apkSha256'], 'APK hash mismatch'
    assert len(blob) == policy['apkBytes'], 'APK size mismatch'
    build = (ROOT / 'app/build.gradle.kts').read_text()
    for key, value in [('applicationId', policy['package']), ('versionName', policy['version'])]:
        assert re.search(r'\b' + key + r'\s*=\s*"' + re.escape(value) + '"', build), key
    assert re.search(r'\bversionCode\s*=\s*' + str(policy['versionCode']) + r'\b', build)
    for line in (ROOT / 'release/source-files.sha256').read_text().splitlines():
        digest, name = line.split('  ', 1)
        path = (ROOT / name).resolve()
        assert path.is_relative_to(ROOT)
        assert hashlib.sha256(path.read_bytes()).hexdigest() == digest, 'Source hash mismatch: ' + name
    sdk = Path(os.environ['ANDROID_HOME']) / 'build-tools/35.0.0'
    signer = sdk / 'apksigner'
    if signer.exists() and os.access(signer, os.X_OK):
        result = run(str(signer), 'verify', '--verbose', '--print-certs', str(apk))
    else:
        result = run('java', '-jar', str(sdk / 'lib/apksigner.jar'), 'verify', '--verbose', '--print-certs', str(apk))
    fingerprints = re.findall(r'^Signer #\d+ certificate SHA-256 digest: (\w+)$', result, re.M)
    assert fingerprints == [certificate], 'Signing certificate mismatch'
    assert 'Verified using v2 scheme (APK Signature Scheme v2): true' in result
    aapt = str(sdk / 'aapt')
    badging = run(aapt, 'dump', 'badging', str(apk))
    expected = "package: name='%s' versionCode='%s' versionName='%s'" % (policy['package'], policy['versionCode'], policy['version'])
    assert expected in badging, 'APK package/version mismatch'
    assert "sdkVersion:'%s'" % policy['minSdk'] in badging
    assert "targetSdkVersion:'%s'" % policy['targetSdk'] in badging
    permissions = set(re.findall(r"^uses-permission: name='([^']+)'", badging, re.M))
    allowed = {'android.permission.' + x for x in ['SYSTEM_ALERT_WINDOW', 'INTERNET', 'ACCESS_NETWORK_STATE', 'RECEIVE_BOOT_COMPLETED', 'PACKAGE_USAGE_STATS']}
    allowed.add(policy['package'] + '.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION')
    allowed.add('com.android.alarm.permission.SET_ALARM')
    assert permissions == allowed, 'Unexpected permission set'
    manifest = run(aapt, 'dump', 'xmltree', str(apk), 'AndroidManifest.xml')
    assert not re.search(r'BIND_ACCESSIBILITY_SERVICE|android\.accessibilityservice|KeyboardShortcutService|ShortcutDisclosureActivity|android:debuggable.*0xffffffff', manifest, re.I)
    assert re.search(r'android:allowBackup.*0x0\b', manifest)
    assert re.search(r'android:usesCleartextTraffic.*0x0\b', manifest)
    with zipfile.ZipFile(apk) as archive:
        assert archive.testzip() is None
        assert not any(re.search(r'\.(jks|keystore|p12|pfx)$|keystore\.properties|service-account\.json', name, re.I) for name in archive.namelist())
    return {'version': policy['version'], 'versionCode': policy['versionCode'], 'package': policy['package'], 'apkSha256': policy['apkSha256'], 'certificateSha256': certificate, 'bytes': len(blob), 'status': 'PASS'}

if __name__ == '__main__':
    print(json.dumps(verify(Path(sys.argv[1]).resolve()), indent=2))
