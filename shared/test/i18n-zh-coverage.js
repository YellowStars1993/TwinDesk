// TwinDesk — Copyright (C) 2026 inukaasith. GPL-3.0, see LICENSE.
'use strict';
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const vm = require('node:vm');
const root = path.resolve(__dirname, '../..');
const lang = require('../lang/zh-CN.js');
const i18n = require('../i18n.js');
const keys = new Map();

// A direct call can use English as its source key even if it never made it into en.js.
// Check source files, not just catalog-to-catalog parity (which missed entire screens).
for (const folder of ['windows', 'mac', 'linux', 'shared']) {
  for (const relative of fs.readdirSync(path.join(root, folder), { recursive: true })) {
    const file = folder + '/' + relative.split(path.sep).join('/');
    if (!file.endsWith('.js') || /\/(?:test|lang|vendor|assets|node_modules|dist|icon)\//.test(file)) continue;
    if (file === 'shared/deck-model.js') continue; // the local t() constructs a tile, not a translation.
    const source = fs.readFileSync(path.join(root, file), 'utf8');
    const literals = /\b(?:t|tr)\(\s*(['"])((?:\\.|(?!\1)[^\\])*)\1\s*[,)]/g;
    for (const match of source.matchAll(literals)) {
      const key = vm.runInNewContext(match[1] + match[2] + match[1]);
      if (/[A-Za-z]{2}/.test(key) && key.length > 2) keys.set(key, file);
    }
  }
}
const missing = [...keys].filter(([key]) => !Object.hasOwn(lang, key));
assert.deepEqual(missing, [], 'Chinese coverage for desktop translation calls, including descriptions and error text');

const deck = require('../deck-catalog.js');
for (const key of [...deck.GROUPS.map((group) => group.name), ...deck.ENTRIES.flatMap((entry) =>
  ['mac', 'win', 'linux'].flatMap((platform) => [deck.text(entry.name, platform), deck.text(entry.desc, platform)]))]) {
  assert.ok(Object.hasOwn(lang, key), 'Chinese coverage for Deck action labels and descriptions: ' + key);
}
// Release history is built from English title/description arrays rather than direct calls.
const tour = fs.readFileSync(path.join(root, 'shared/ui-tour.js'), 'utf8');
const newsDeclaration = tour.slice(tour.indexOf('const NEWS ='), tour.indexOf('  const load ='));
const news = vm.runInNewContext(newsDeclaration + '\nNEWS');
for (const [title, desc] of news.flatMap((item) => [...item.items, ...item.changes || []])) {
  for (const key of [title, desc]) assert.ok(Object.hasOwn(lang, key), 'Chinese release history: ' + key);
}

const en = i18n.create('en');
const zh = i18n.create('zh-CN');
const desc = 'How to install TwinDesk on your other device, connect it, and what each page does.';
assert.equal(en.t(desc), desc);
assert.match(zh.t(desc), /安装 TwinDesk/);
assert.equal(zh.t('Show apps from {name}', { name: 'PC $& {device}' }), '显示来自 PC $& {device} 的应用');
assert.equal(zh.t('An unknown runtime diagnostic | extended details'), 'An unknown runtime diagnostic | extended details');
console.log(`i18n-zh-coverage: ${keys.size} visible text keys plus dynamic Deck descriptions checked`);
