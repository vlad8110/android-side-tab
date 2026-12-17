#!/usr/bin/env python3
"""Run every check on a disposable emulator, with isolated data and real notification fixtures."""
import argparse
import json
import os
from pathlib import Path
import re
import subprocess
import time
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parent.parent
parser = argparse.ArgumentParser(description=__doc__)
parser.add_argument('--serial', required=True, help='Disposable emulator serial (all test app data is cleared)')
parser.add_argument('--only', nargs='*', help='Optional instrumentation class names')
display = parser.add_mutually_exclusive_group()
display.add_argument('--portrait', action='store_true', help='Use an 810 x 1280 phone display at 272 dpi')
display.add_argument('--landscape', action='store_true', help='Use a short 731 x 411 dp display')
args = parser.parse_args()
if not args.serial.startswith('emulator-'):
    parser.error('Only disposable emulator serials are accepted; fixtures replace the MacroDroid package.')
sdk = Path(os.environ.get('ANDROID_SDK_ROOT', os.environ.get('ANDROID_HOME', str(Path.home() / 'Library/Android/sdk'))))
adb = [str(sdk / 'platform-tools/adb'), '-s', args.serial]
if args.landscape:
    suffix, size, density = '-landscape', '1920x1080', '420'
elif args.portrait:
    suffix, size, density = '-portrait', '810x1280', '272'
else:
    suffix, size, density = '', 'reset', 'reset'
output = ROOT / 'checks/build/results' / (args.serial + suffix)
output.mkdir(parents=True, exist_ok=True)

def call(*words, timeout=30, check=True):
    result = subprocess.run(adb + list(words), capture_output=True, text=True, timeout=timeout)
    if check and result.returncode:
        raise RuntimeError(result.stdout + result.stderr)
    return result.stdout + result.stderr

for apk in ['release/SideTab-tablet.apk', 'checks/CardFlowCheck.apk',
            'checks/build/fixtures/notification/fixture.apk', 'checks/build/fixtures/macrodroid/fixture.apk']:
    call('install', '--no-incremental', '-r', str(ROOT / apk))
launcher = call('shell', 'cmd', 'package', 'resolve-activity', '--brief', '-a', 'android.intent.action.MAIN', '-c', 'android.intent.category.LAUNCHER', 'dev.vlad.socialmenu')
if 'TabletSetupActivity' not in launcher:
    raise RuntimeError('Standalone launcher must resolve to setup: ' + launcher)
call('shell', 'wm', 'dismiss-keyguard')
call('shell', 'wm', 'size', size)
call('shell', 'wm', 'density', density)
listener = 'dev.vlad.socialmenu/.NotificationTracker'
live = {'AlertActionCheck', 'CardFlowCheck', 'NotificationSnoozeCheck', 'CustomSnoozeCheck', 'ShowcasePrivacy', 'NotificationCapacityCheck'}
manifest = ET.parse(ROOT / 'checks/AndroidManifest.xml').getroot()
names = [e.get('{http://schemas.android.com/apk/res/android}name') for e in manifest.findall('instrumentation')]
if args.only:
    unknown = set(args.only) - {name.rsplit('.', 1)[-1] for name in names}
    if unknown:
        parser.error('Unknown checks: ' + ', '.join(sorted(unknown)))
    names = [name for name in names if name.rsplit('.', 1)[-1] in args.only]
results = []

def instrument(name, restore=False):
    command = adb + ['shell', 'am', 'instrument', '-w', '-r']
    if restore:
        command += ['-e', 'mode', 'restore']
    command += ['dev.vlad.socialmenu.tests/' + name]
    process = subprocess.Popen(command, stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True)
    try:
        if name.rsplit('.', 1)[-1] in live:
            # Instrumentation restarts the target. Grant/rebind after that restart, not before it.
            time.sleep(1)
            call('shell', 'cmd', 'notification', 'allow_listener', listener)
        return process.communicate(timeout=90)[0]
    except subprocess.TimeoutExpired:
        process.kill()
        return 'TIMEOUT\n' + process.communicate()[0]

try:
    for name in names:
        short = name.rsplit('.', 1)[-1]
        call('shell', 'cmd', 'notification', 'disallow_listener', listener)
        call('shell', 'am', 'force-stop', 'dev.vlad.socialmenu')
        call('shell', 'pm', 'clear', 'dev.vlad.socialmenu')
        for op in ['SYSTEM_ALERT_WINDOW', 'GET_USAGE_STATS']:
            call('shell', 'appops', 'set', 'dev.vlad.socialmenu', op, 'allow')
        call('shell', 'pm', 'grant', 'dev.vlad.socialmenu', 'android.permission.POST_NOTIFICATIONS')
        call('shell', 'pm', 'clear', 'dev.vlad.cardnotificationtest')
        call('shell', 'pm', 'grant', 'dev.vlad.cardnotificationtest', 'android.permission.POST_NOTIFICATIONS')
        # Launch once so explicit fixture broadcasts aren't blocked by package stopped state.
        call('shell', 'am', 'start', '-W', '-n', 'dev.vlad.cardnotificationtest/.MainActivity')
        call('shell', 'input', 'keyevent', 'KEYCODE_HOME')
        call('logcat', '-c', '-b', 'crash')
        text = instrument(name)
        passed = bool(re.search(r'^INSTRUMENTATION_CODE: -1\s*$', text, re.M)) and 'FAILED' not in text
        if short in {'ShowcasePrivacy', 'PhotoPickerFlowCheck'} and passed:
            call('shell', 'cmd', 'notification', 'disallow_listener', listener)
            if short == 'PhotoPickerFlowCheck':
                call('shell', 'am', 'force-stop', 'dev.vlad.socialmenu')
            restored = instrument(name, restore=True)
            text += '\nRESTORE\n' + restored
            passed = 'INSTRUMENTATION_CODE: -1' in restored and 'FAILED' not in restored
        if not passed:
            text += '\nCRASH BUFFER\n' + call('logcat', '-d', '-b', 'crash')
        (output / (short + '.log')).write_text(text)
        results.append({'check': short, 'passed': passed, 'log': str(output / (short + '.log'))})
        print(('PASS ' if passed else 'FAIL ') + short, flush=True)
finally:
    call('shell', 'cmd', 'notification', 'disallow_listener', listener, check=False)
    call('shell', 'am', 'force-stop', 'dev.vlad.socialmenu', check=False)
    call('shell', 'wm', 'size', 'reset', check=False)
    call('shell', 'wm', 'density', 'reset', check=False)
    (output / 'summary.json').write_text(json.dumps(results, indent=2))
print(f'{sum(r["passed"] for r in results)}/{len(names)} passed; logs: {output}', flush=True)
raise SystemExit(0 if len(results) == len(names) and all(r['passed'] for r in results) else 1)
