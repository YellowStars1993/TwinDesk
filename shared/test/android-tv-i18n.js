// TwinDesk — Copyright (C) 2026 inukaasith. GPL-3.0, see LICENSE.
'use strict';
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const p = path.resolve(__dirname, '../../android-tv/app/src/main');
const read = (file) => fs.readFileSync(path.join(p, file), 'utf8');
const cat = JSON.parse(read('assets/i18n-tv/zh-CN.json'));
const kt = (file) => read('java/com/twindesk/tv/' + file + '.kt');
const placeholders = (s) => [...new Set([...s.matchAll(/\{(\w+)\}/g)].map((m) => m[1]))].sort();
const required = [
  'Overview', 'Connection', 'Screen', 'Sound', 'Files', 'General', 'About', 'Language', 'Follow system',
  'Connect to {name}', 'Show {name}’s screen', 'Open Accessibility settings',
  'Play {name}’s sound here', 'Received {count} files in Downloads › TwinDesk',
  'Check that {name} shows the same code:', 'Connected to {name}', 'Stop sharing',
];
for (const f of ['MainActivity', 'ViewerActivity', 'Files', 'TvService']) {
  for (const m of kt(f).matchAll(/(?:\btr|\bnotice|\blocale\.text)\("([^"\n]+)"/g)) required.push(m[1]);
}
for (const key of required) {
  assert.ok(Object.hasOwn(cat, key), 'Missing Chinese translation: ' + key);
  assert.match(cat[key], /[\u4e00-\u9fff]/, 'Expected Chinese: ' + key);
  assert.deepEqual(placeholders(cat[key]), placeholders(key), 'Different placeholders: ' + key);
}
assert.match(kt('Store'), /putString\("language", code\)/);
assert.match(kt('MainActivity'), /rail\.getValue\(id\)\.text = tr\(label\)/);
assert.match(kt('Web'), /@JavascriptInterface fun tr\(text: String, vars: String\)/);
console.log('TwinDesk TV translations: catalog, screen controls and WebView bridge OK');
