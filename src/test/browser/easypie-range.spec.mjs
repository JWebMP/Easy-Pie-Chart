import test from 'node:test';
import assert from 'node:assert/strict';

import { open, assertCleanLoad, closeBrowser } from './support.mjs';

test.after(closeBrowser);

/** Counts the pixels of an easy pie chart canvas that have the default bar colour (#ef1e25). */
const BAR_PIXELS = () => {
  const count = (sel) => {
    const c = document.querySelector(sel + ' canvas');
    const d = c.getContext('2d').getImageData(0, 0, c.width, c.height).data;
    let n = 0;
    for (let i = 0; i < d.length; i += 4) if (d[i] > 200 && d[i + 1] < 90 && d[i + 2] < 90 && d[i + 3] > 200) n++;
    return n;
  };
  return Object.fromEntries([...document.querySelectorAll('.chart')].map((e) => ['#' + e.id, count('#' + e.id)]));
};

test('every chart initialises once, cleanly, with exactly one canvas', async () => {
  const f = await open('easypie-range');
  try {
    assertCleanLoad(f);
    const info = await f.page.evaluate(() => [...document.querySelectorAll('.chart')].map((e) => ({
      id: e.id, canvases: e.querySelectorAll('canvas').length, cls: e.querySelector('canvas')?.className, w: e.querySelector('canvas')?.style.width,
      hasInstance: !!window.jQuery(e).data('easyPieChart'),
    })));
    assert.equal(info.length, 8);
    for (const c of info) {
      assert.equal(c.canvases, 1, c.id + ' must have one canvas');
      assert.equal(c.cls, 'easy-pie-chart-canvas', c.id);
      assert.equal(c.w, '110px', c.id + ' upstream default size');
      assert.ok(c.hasInstance, c.id + ' must hold an easyPieChart instance');
    }
  } finally { await f.close(); }
});

test('percentages at and beyond the boundaries draw what the value means', async () => {
  const f = await open('easypie-range');
  try {
    assertCleanLoad(f);
    const values = await f.page.evaluate(() => Object.fromEntries([...document.querySelectorAll('.chart')].map((e) => ['#' + e.id, window.jQuery(e).data('easyPieChart').value])));
    assert.deepEqual(values, { '#zero': 0, '#half': 50, '#full': 100, '#negative': -25, '#over': 250, '#fraction': 65.5, '#notanumber': 0, '#scaled': 250 });
    const px = await f.page.evaluate(BAR_PIXELS);
    assert.equal(px['#zero'], 0, 'an empty chart draws no bar');
    assert.equal(px['#notanumber'], 0, 'a data-percent of NaN is ignored by upstream: no bar and no error');
    assert.ok(px['#half'] > 0 && px['#full'] > px['#half'] && px['#fraction'] > px['#half'] && px['#fraction'] < px['#full'], JSON.stringify(px));
    assert.ok(Math.abs(px['#full'] / px['#half'] - 2) < 0.15, 'a full ring is about twice a half ring: ' + JSON.stringify(px));
    assert.ok(px['#negative'] > 0 && Math.abs(px['#negative'] / px['#half'] - 0.5) < 0.15, 'a negative value draws a quarter ring the other way: ' + JSON.stringify(px));
    assert.equal(px['#over'], px['#full'], 'a value beyond max is clamped to a full ring');
    assert.equal(px['#scaled'], px['#half'], 'max=500 rescales 250 to a half ring');
    assert.deepEqual(f.pageErrors, []);
  } finally { await f.close(); }
});

test('updating, re-initialising and destroying a chart behave and leave no residue', async () => {
  const f = await open('easypie-range');
  try {
    assertCleanLoad(f);
    const r = await f.page.evaluate(() => {
      const $ = window.jQuery, out = {};
      const chart = (id) => $('#' + id).data('easyPieChart');
      const bars = (id) => {
        const c = document.querySelector('#' + id + ' canvas');
        const d = c.getContext('2d').getImageData(0, 0, c.width, c.height).data;
        let n = 0; for (let i = 0; i < d.length; i += 4) if (d[i] > 200 && d[i + 1] < 90 && d[i + 2] < 90 && d[i + 3] > 200) n++; return n;
      };
      const fullBars = bars('full');
      // update with animation disabled draws at once
      chart('half').update(100);
      out.updated = { value: chart('half').value, bars: bars('half'), fullBars };
      // malformed updates are ignored
      for (const bad of ['abc', null, undefined, NaN, {}]) chart('half').update(bad);
      out.afterBad = { value: chart('half').value, bars: bars('half') };
      // initialising the same element again keeps the instance and the single canvas
      const before = chart('fraction');
      $('#fraction').easyPieChart();
      out.reinit = { same: chart('fraction') === before, canvases: document.querySelectorAll('#fraction canvas').length };
      // initialising again with options reconfigures in place and keeps the value
      $('#fraction').easyPieChart({ size: 150 });
      out.reconfigured = { same: chart('fraction') === before, canvases: document.querySelectorAll('#fraction canvas').length, w: document.querySelector('#fraction canvas').style.width, value: chart('fraction').value, bars: bars('fraction') > 0 };
      // destroy removes the canvas and the instance
      const gone = chart('zero');
      $('#zero').easyPieChart('destroy');
      gone.update(90);
      out.destroyed = { canvases: document.querySelectorAll('#zero canvas').length, instance: !!chart('zero'), staleValue: gone.value };
      // and it can be initialised afresh
      $('#zero').easyPieChart({ animate: { enabled: false } });
      out.fresh = { canvases: document.querySelectorAll('#zero canvas').length, instance: !!chart('zero'), value: chart('zero').value };
      return out;
    });
    assert.equal(r.updated.value, 100);
    assert.equal(r.updated.bars, r.updated.fullBars, 'update(100) must draw what a full chart draws');
    assert.deepEqual(r.afterBad, { value: 100, bars: r.updated.bars }, 'malformed updates must change nothing');
    assert.deepEqual(r.reinit, { same: true, canvases: 1 });
    assert.deepEqual(r.reconfigured, { same: true, canvases: 1, w: '150px', value: 65.5, bars: true });
    assert.deepEqual(r.destroyed, { canvases: 0, instance: false, staleValue: 0 }, 'destroy removes the canvas, the data and ignores later updates');
    assert.deepEqual(r.fresh, { canvases: 1, instance: true, value: 0 });
    assert.deepEqual(f.pageErrors, [], 'none of this may throw');
    assert.deepEqual(f.consoleErrors, []);
  } finally { await f.close(); }
});

test('without the easy-pie-chart script the charts fail loudly and draw nothing (regression guard)', async () => {
  const f = await open('easypie-range', {
    extraRoutes: { '/node_modules/easy-pie-chart/dist/jquery.easypiechart.min.js': (req, res) => { res.writeHead(404); res.end('gone'); return true; } },
  });
  try {
    assert.ok(f.pageErrors.some((e) => /easyPieChart is not a function/.test(e)), 'a missing plugin must surface as a page error: ' + JSON.stringify(f.pageErrors));
    assert.equal(await f.page.locator('canvas').count(), 0);
  } finally { await f.close(); }
});

test('without jQuery the page fails loudly instead of rendering a blank chart (regression guard)', async () => {
  const f = await open('easypie-range', {
    extraRoutes: { '/node_modules/jquery/dist/jquery.js': (req, res) => { res.writeHead(404); res.end('gone'); return true; } },
  });
  try {
    assert.ok(f.pageErrors.length > 0, 'a missing jQuery must surface as a page error');
    assert.equal(await f.page.locator('canvas').count(), 0);
  } finally { await f.close(); }
});
