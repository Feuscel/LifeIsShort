#!/usr/bin/env bash
# Verify the unsigned input before handing it to the registered upload signer.
set -euo pipefail
bundle=${1:?Pass the unsigned AAB}
bash scripts/check-version.sh internal
tool=${BUNDLETOOL_JAR:?Point BUNDLETOOL_JAR at the official bundletool JAR}
java -jar "$tool" validate --bundle="$bundle" >/dev/null
manifest=$(java -jar "$tool" dump manifest --bundle="$bundle")
python3 - "$bundle" "${APP_VERSION_NAME:?}" "${APP_VERSION_CODE:?}" "$manifest" <<'PY'
from pathlib import Path
import sys
import xml.etree.ElementTree as ET
import zipfile

bundle, version, code, xml = sys.argv[1:]
android = '{http://schemas.android.com/apk/res/android}'
root = ET.fromstring(xml)
package = 'dev.feuscel.lifeisshort'

def require(condition, message):
    if not condition:
        raise SystemExit(message)

require(root.get('package') == package, 'Wrong application ID')
require(root.get(android+'versionName') == version and root.get(android+'versionCode') == code,
        'Unexpected bundle version')
require(root.find('application').get(android+'debuggable', 'false') == 'false', 'Debuggable bundle')
permissions = {p.get(android+'name') for p in root if p.tag.startswith('uses-permission')}
require(permissions <= {package+'.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION'}, 'Review permissions')
require(any(s.get(android+'name') == package+'.ScrollBlockerService' and
            s.get(android+'permission') == 'android.permission.BIND_ACCESSIBILITY_SERVICE'
            for s in root.findall('application/service')), 'Missing accessibility service binding')
with zipfile.ZipFile(bundle) as archive:
    require(not any(n.upper().startswith('META-INF/') and n.upper().endswith(('.SF','.RSA','.DSA','.EC'))
                    for n in archive.namelist()), 'Expected an unsigned bundle')
    for locale in ('raw', 'raw-fr'):
        path = f'res/{locale}/privacy.txt'
        require(archive.read('base/'+path) == (Path('app/src/main')/path).read_bytes(),
                'Privacy policy mismatch for '+locale)
print(f'Validated unsigned {package} {version} ({code})')
PY
