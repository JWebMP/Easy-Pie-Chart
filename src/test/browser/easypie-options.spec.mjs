import test from 'node:test';
import assert from 'node:assert/strict';

import { open, assertCleanLoad, closeBrowser } from './support.mjs';

test.after(closeBrowser);

const colourCount = (sel, test) => {
  const c = document.querySelector(sel + ' canvas');
  const d = c.getContext('2d').getImageData(0, 0, c.width, c.height).data;
  let n = 0; for (let i = 0; i < d.length; i += 4) if (d[i + 3] > 200 && test(d[i], d[i + 1], d[i + 2])) n++; return n;
};

test('Java options reach the plugin: size, colours and canvas class change what the browser draws', async () => {
  const f = await open('easypie-options');
  try {
    assertCleanLoad(f);
    const r = await f.page.evaluate((cc) => {
      const fn = new Function('sel', 'test', 'return (' + cc + ')(sel, test)');
      const size = (id) => document.querySelector('#' + id + ' canvas').style.width;
      return {
        styledSize: size('styled'), plainSize: size('plain'),
        styledRed: fn('#styled', (r, g, b) => r > 250 && g < 10 && b < 10),
        styledGreen: fn('#styled', (r, g, b) => g > 250 && r < 10 && b < 10),
        plainDefaultRed: fn('#plain', (r, g, b) => r > 200 && g < 90 && b < 90),
        plainRedAsConfigured: fn('#plain', (r, g, b) => r > 250 && g < 10 && b < 10),
        classedClass: document.querySelector('#classed canvas').className,
        classedCount: document.querySelectorAll('#classed canvas').length,
        opts: window.jQuery('#styled').data('easyPieChart').options,
      };
    }, colourCount.toString());
    assert.equal(r.styledSize, '160px');
    assert.equal(r.plainSize, '110px', 'options of one chart must not leak into another');
    assert.ok(r.styledRed > 0, 'the configured bar colour #ff0000 must be drawn');
    assert.ok(r.styledGreen > 0, 'the configured track colour #00ff00 must be drawn');
    assert.equal(r.plainRedAsConfigured, 0, 'the default chart must not take the styled chart colours');
    assert.ok(r.plainDefaultRed > 0, 'the default chart draws the upstream default bar colour');
    assert.equal(r.classedClass, 'gauge-canvas');
    assert.equal(r.classedCount, 1);
    assert.equal(r.opts.lineWidth, 12);
    assert.equal(r.opts.trackWidth, 12);
    assert.equal(r.opts.size, 160);
  } finally { await f.close(); }
});

test('the animation runs for the configured time and ends exactly where a static chart is drawn', async () => {
  const f = await open('easypie-options', { waitUntil: 'domcontentloaded' });
  try {
    const snap = (id) => f.page.evaluate((i) => document.querySelector('#' + i + ' canvas').toDataURL(), id);
    await f.page.waitForSelector('#animated canvas');
    const early = await snap('animated');
    const target = await snap('static');
    assert.notEqual(early, target, 'immediately after load the animated chart is not yet complete');
    await f.page.waitForFunction((t) => document.querySelector('#animated canvas').toDataURL() === t, target, { timeout: 4000 });
    assert.equal(await snap('animated'), target, 'the animated chart must settle on the static drawing');
    assert.deepEqual(f.pageErrors, []);
  } finally { await f.close(); }
});

test('a named jQuery easing is applied to the progress fraction, not computed as NaN', async () => {
  const f = await open('easypie-options', { waitUntil: 'commit' });
  try {
    await f.page.waitForSelector('#eased canvas', { state: 'attached' });
    const samples = await f.page.evaluate(() => new Promise((resolve) => {
      const out = []; const t0 = performance.now();
      const red = () => { const c = document.querySelector('#eased canvas'); const d = c.getContext('2d').getImageData(0, 0, c.width, c.height).data; let n = 0; for (let i = 0; i < d.length; i += 4) if (d[i] > 200 && d[i + 1] < 90 && d[i + 2] < 90 && d[i + 3] > 200) n++; return n; };
      const tick = () => { out.push(red()); if (performance.now() - t0 < 900) requestAnimationFrame(tick); else resolve(out); };
      tick();
    }));
    const final = samples[samples.length - 1];
    assert.ok(final > 0, 'the chart ends with its bar drawn');
    assert.ok(samples.some((n) => n > 0 && n < final), 'the bar must grow during the animation, it was only ever 0 or complete: ' + JSON.stringify([...new Set(samples)]));
    const r = await f.page.evaluate(() => {
      const $ = window.jQuery;
      const eased = $('#eased').data('easyPieChart').options.easing;
      const dflt = $('#animated').data('easyPieChart').options.easing;
      const samples = [40, 100, 250, 399];
      return {
        exists: typeof $.easing.easeOutBounce,
        eased: samples.map((t) => eased(t, 0, 50, 400)),
        expected: samples.map((t) => 50 * $.easing.easeOutBounce(t / 400)),
        dflt: samples.map((t) => dflt(t, 0, 50, 400)),
      };
    });
    assert.equal(r.exists, 'function', 'the easing plugin script must define easeOutBounce');
    assert.ok(r.eased.every((v) => Number.isFinite(v)), JSON.stringify(r.eased));
    assert.deepEqual(r.eased, r.expected);
    assert.notDeepEqual(r.eased, r.dflt, 'easeOutBounce must differ from the default ease-in-out');
    assert.deepEqual(f.pageErrors, []);
  } finally { await f.close(); }
});

test('without the easing plugin script the named easing fails loudly (regression guard)', async () => {
  const f = await open('easypie-options', {
    extraRoutes: { '/node_modules/jquery.easing/jquery.easing.min.js': (req, res) => { res.writeHead(404); res.end('gone'); return true; } },
  });
  try {
    const bounce = await f.page.evaluate(() => typeof window.jQuery.easing.easeOutBounce);
    assert.equal(bounce, 'undefined');
    assert.ok(f.failedRequests.some((x) => x.includes('jquery.easing.min.js')), 'the missing script must show up as a failed request');
    assert.ok(f.pageErrors.some((e) => /jQuery.easing.easeOutBounce is not a function|is not a function/.test(e)), 'animating with a missing easing must surface as a page error: ' + JSON.stringify(f.pageErrors));
  } finally { await f.close(); }
});
