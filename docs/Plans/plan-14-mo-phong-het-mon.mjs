// Plan 14, mục 11: khi món sắp hết hoặc đã hết, cách nào giữ được nhiều lợi nhuận nhất?
// Chạy: node docs/Plans/plan-14-mo-phong-het-mon.mjs   (khoảng nửa phút, không cần cài thư viện)
// Mọi số trong DEFAULTS và ITEM_DEMAND là GIẢ ĐỊNH. Thay bằng số thật của quán trước khi trích vào đồ án.
import assert from 'node:assert/strict';

const DEFAULTS = {
  margin: 28, // lãi mỗi ly bán được, nghìn đồng
  waste: 12, // tiền mất khi một phần đã chuẩn bị bị bỏ, nghìn đồng
  switchRate: 0.5, // phần khách đổi sang món khác khi món muốn mua đã hết
  dayCv: 0.15, // mức thất thường giữa các ngày
  hot: 1, // từ tuần thứ 5 có một món bán nhanh gấp mấy lần
  sameHours: false, // mọi món cùng khung giờ đông khách
  recall: 1, // phần nhu cầu bị mất mà AI ghi được
  falseRate: 0, // số bản ghi nhầm trên mỗi bản ghi đúng
  delivery: 0.4, // phần khách chọn giao tận nơi
  accept: 0.7, // phần khách giao tận nơi chịu đổi chi nhánh
  noonItems: 1, // phần món pha thêm được buổi trưa
  noonAt: 10, // giờ chỉnh hạn mức, tính theo ô 30 phút từ 8h: 10 là 13h
};
const ITEM_DEMAND = [40, 34, 29, 25, 22, 19, 17, 15, 13, 11, 9, 8]; // ly mỗi ngày thường
const WEEKDAY = [1, 1, 1, 1, 1.1, 1.35, 1.35];
const BRANCHES = 3, WARMUP = 28, DAYS = 84, SEEDS = 24;
const SLOTS = 28; // 8h–22h chia ô 30 phút
const N = ITEM_DEMAND.length;

const POLICIES = {
  'Giữ hạn mức cũ': { est: 'fixed' },
  'Trung bình 4 tuần': { est: 'avg' },
  'Bù theo giờ hết': { est: 'time' },
  'Đếm nhu cầu mất 20%': { est: 'count', heard: 0.2 },
  'Đếm + đổi món 5%': { est: 'full', heard: 0.05 },
  'Đếm + đổi món 20%': { est: 'full', heard: 0.2 },
  'Biết trước nhu cầu': { est: 'truth' },
  'TB + chỉnh trưa': { est: 'avg', noon: true },
  'TB + chi nhánh khác': { est: 'avg', cross: true },
  'TB + cả hai': { est: 'avg', noon: true, cross: true },
  'Đổi món 20% + trưa': { est: 'full', heard: 0.2, noon: true },
};
const BASELINE = 'Trung bình 4 tuần';

const sum = values => values.reduce((a, b) => a + b, 0);
const zeros = () => Array(N).fill(0);

function random(seed) {
  let a = seed >>> 0;
  return () => {
    a = (a + 0x6d2b79f5) | 0;
    let t = Math.imul(a ^ (a >>> 15), 1 | a);
    t = (t + Math.imul(t ^ (t >>> 7), 61 | t)) ^ t;
    return ((t ^ (t >>> 14)) >>> 0) / 4294967296;
  };
}
const gauss = r => Math.sqrt(-2 * Math.log(1 - r())) * Math.cos(2 * Math.PI * r());
function poisson(mean, r) {
  let count = 0;
  for (let t = -Math.log(1 - r()); t < mean; t -= Math.log(1 - r())) count++;
  return count;
}
const zCache = new Map();
function zScore(p) {
  const key = p.toFixed(3);
  if (!zCache.has(key)) {
    let x = -4, area = 0.0000317;
    while (area < p) { area += (Math.exp(-((x + 0.0005) ** 2) / 2) / Math.sqrt(2 * Math.PI)) * 0.001; x += 0.001; }
    zCache.set(key, x);
  }
  return zCache.get(key);
}

// Phần nhu cầu trong ngày đã tới, tính dồn theo từng ô 30 phút.
function hours(morning, midday, evening) {
  const bump = (hour, center, width) => Math.exp(-((hour - center) ** 2) / (2 * width * width));
  const raw = Array.from({ length: SLOTS }, (_, s) => 8.25 + s / 2)
    .map(h => morning * bump(h, 9, 1) + midday * bump(h, 13, 1.2) + evening * bump(h, 19, 1.6) + 0.05);
  let running = 0;
  return raw.map(x => (running += x / sum(raw)));
}
const STORE = hours(1, 1, 1), MORNING = hours(2.2, 1, 0.4), EVENING = hours(0.3, 0.9, 2);
function arrivedBy(t) {
  const s = Math.min(SLOTS - 1, Math.floor(t)), before = s ? STORE[s - 1] : 0;
  return before + (STORE[s] - before) * Math.min(1, t - s);
}
const trueDemand = (c, day, i) => ITEM_DEMAND[i] * WEEKDAY[day % 7] * (day >= WARMUP && i === 5 ? c.hot : 1);

// Dòng khách sinh sẵn một lần để mọi cách cùng phục vụ đúng những khách đó.
function makeWorld(seed, c) {
  const r = random(seed), days = [];
  for (let day = 0; day < DAYS; day++) {
    const customers = [];
    for (let branch = 0; branch < BRANCHES; branch++) {
      const mood = Math.exp(c.dayCv * gauss(r) - c.dayCv ** 2 / 2);
      for (let item = 0; item < N; item++) {
        const curve = c.sameHours ? STORE : item % 2 ? EVENING : MORNING;
        for (let k = poisson(trueDemand(c, day, item) * mood, r); k > 0; k--) {
          const u = r(), slot = Math.max(0, curve.findIndex(x => u <= x));
          customers.push({ t: slot + r(), branch, item, heard: r(), change: r(), pick: r(), moves: r(), wrong: r() });
        }
      }
    }
    days.push(customers.sort((a, b) => a.t - b.t));
  }
  // Hạn mức ban đầu do quản lý ước lượng, lệch 60–120% so với nhu cầu thật.
  const firstQuota = Array.from({ length: BRANCHES }, () => ITEM_DEMAND.map(m => {
    const guess = 0.6 + 0.6 * r();
    return WEEKDAY.map(w => Math.max(1, Math.round(m * w * guess)));
  }));
  return { days, firstQuota };
}

const quotaFor = (mean, p, cv) => Math.max(1, Math.round(mean + zScore(p) * Math.sqrt(mean + (cv * mean) ** 2)));

function planDay(c, policy, history, firstQuota, day) {
  if (day < WARMUP || policy.est === 'fixed') return { quota: firstQuota.map(q => q[day % 7]) };
  const sameWeekday = [7, 14, 21, 28].map(k => history[day - k]), n = sameWeekday.length;
  const total = field => ITEM_DEMAND.map((_, i) => sum(sameWeekday.map(h => h[field][i])));
  const sold = total('sold'), open = total('open'), heard = total('heard');
  let mean, shortage = c.margin;
  if (policy.est === 'avg') mean = sold.map(s => s / n);
  if (policy.est === 'time') mean = sold.map((s, i) => s / open[i]);
  if (policy.est === 'truth') {
    mean = ITEM_DEMAND.map((_, i) => trueDemand(c, day, i));
    shortage = c.margin * (1 - c.switchRate);
  }
  if (policy.est === 'count' || policy.est === 'full') {
    // Số khách đếm được chia cho phần ngày quan sát được: lúc còn hàng thấy hết, lúc hết hàng chỉ nghe được một phần.
    const seen = open.map(o => o + policy.heard * c.recall * (n - o));
    mean = sold.map((s, i) => (s + heard[i]) / seen[i]);
    if (policy.est === 'full') {
      const month = history.slice(-28);
      const rate = (sum(month.map(h => h.switched)) + 1) / (sum(month.map(h => sum(h.heard))) + 2);
      const missed = mean.map((m, i) => m * (n - open[i]));
      // Trừ phần bán hộ món khác, rồi hạ thiệt hại khi thiếu vì khách đổi món vẫn đem lại lãi.
      mean = sold.map((s, i) => {
        const borrowed = sum(missed.map((m, v) => (v === i ? 0 : (m * rate * s) / (sum(sold) - sold[v]))));
        return Math.max(0.3 * s, s - borrowed + heard[i]) / seen[i];
      });
      shortage = c.margin * (1 - rate);
    }
  }
  const p = shortage / (shortage + c.waste), quota = mean.map(m => quotaFor(m, p, c.dayCv));
  if (!policy.noon) return { quota };
  // Buổi sáng chỉ chuẩn bị đủ tới 13h, phần còn lại quyết định khi đã thấy nửa ngày bán.
  const month = history.slice(-28);
  const byNoon = ITEM_DEMAND.map((_, i) => (sum(month.map(h => h.byNoon[i])) + 1) / (sum(month.map(h => h.sold[i])) + 2));
  const canAdd = ITEM_DEMAND.map((_, i) => (i * 5) % N < c.noonItems * N);
  return { quota: quota.map((q, i) => (canAdd[i] ? quotaFor(mean[i] * byNoon[i], 0.95, c.dayCv) : q)), mean, p, byNoon, canAdd };
}

function addAtNoon(c, shop) {
  shop.byNoonSold = shop.sold.slice();
  if (!shop.canAdd) return;
  const expected = sum(shop.mean.map((m, i) => m * shop.byNoon[i]));
  const trust = c.dayCv ** 2 / (c.dayCv ** 2 + 1 / expected);
  const pace = 1 + trust * (sum(shop.sold) / expected - 1);
  shop.mean.forEach((m, i) => {
    if (shop.canAdd[i]) shop.left[i] = Math.max(shop.left[i], quotaFor(m * (1 - shop.byNoon[i]) * pace, shop.p, c.dayCv / 2));
  });
}

function run(world, c, policy) {
  const history = Array.from({ length: BRANCHES }, () => []), out = { profit: 0, lost: 0, left: 0 };
  for (let day = 0; day < DAYS; day++) {
    const shops = history.map((h, b) => {
      const plan = planDay(c, policy, h, world.firstQuota[b], day);
      return { ...plan, left: plan.quota.slice(), sold: zeros(), heard: zeros(), endedAt: Array(N).fill(null), switched: 0, byNoonSold: null };
    });
    let bought = 0, lost = 0;
    for (const x of world.days[day]) {
      if (x.t >= c.noonAt && !shops[0].byNoonSold) shops.forEach(s => addAtNoon(c, s));
      const shop = shops[x.branch];
      let from = shop, item = x.item;
      if (shop.left[item] <= 0) {
        const other = policy.cross && x.moves < c.delivery * c.accept
          ? shops.filter(s => s.left[item] > 0).sort((a, b) => b.left[item] - a.left[item])[0] : null;
        if (other) from = other;
        else {
          const heard = x.heard < (policy.heard ?? 0) * c.recall;
          if (heard) shop.heard[item]++;
          if (heard && x.wrong < c.falseRate) shop.heard[Math.floor((x.wrong / c.falseRate) * N)]++;
          item = -1;
          if (x.change < c.switchRate) {
            let pick = x.pick * sum(ITEM_DEMAND.filter((_, i) => shop.left[i] > 0));
            for (let i = 0; i < N && item < 0; i++) if (shop.left[i] > 0 && (pick -= ITEM_DEMAND[i]) <= 0) item = i;
          }
          if (item < 0) { lost++; continue; }
          if (heard) shop.switched++;
        }
      }
      bought++;
      shop.sold[item]++; // ghi nhu cầu về chi nhánh khách chọn ban đầu, kể cả khi chi nhánh khác giao
      if (--from.left[item] === 0) from.endedAt[item] = x.t;
    }
    if (!shops[0].byNoonSold) shops.forEach(s => addAtNoon(c, s));
    assert.equal(bought + lost, world.days[day].length, 'mỗi khách phải mua được hoặc bỏ đi');
    assert.ok(shops.every(s => s.left.every(l => l >= 0)), 'không được bán quá hạn mức');
    shops.forEach((s, b) => history[b].push({
      sold: s.sold, heard: s.heard, switched: s.switched, byNoon: s.byNoonSold,
      open: s.left.map((l, i) => (l > 0 || s.endedAt[i] === null ? 1 : Math.max(0.05, arrivedBy(s.endedAt[i])))),
    }));
    if (day < WARMUP) continue;
    const left = sum(shops.map(s => sum(s.left)));
    out.profit += bought * c.margin - left * c.waste; out.lost += lost; out.left += left;
  }
  const k = (DAYS - WARMUP) * BRANCHES;
  return { profit: out.profit / k, lost: out.lost / k, left: out.left / k };
}

const SCENARIOS = {
  'Gốc': {},
  'Bỏ một ly mất 28k': { waste: 28 },
  'Bỏ một ly mất 4k': { waste: 4 },
  'Chỉ 20% khách đổi món': { switchRate: 0.2 },
  'Một món tăng 2,5 lần': { hot: 2.5 },
  'Món nào cũng đông cùng giờ': { sameHours: true },
  'Ngày nào cũng đều': { dayCv: 0.05 },
  'Ngày rất thất thường': { dayCv: 0.3 },
  'AI sót 30%, nhầm 30%': { recall: 0.7, falseRate: 0.3 },
  'Đơn giao 20%, nửa số chịu đổi': { delivery: 0.2, accept: 0.5 },
  'Chỉ nửa số món pha thêm được': { noonItems: 0.5 },
  'Chỉnh muộn, lúc 15h': { noonAt: 14 },
};

const names = Object.keys(POLICIES);
console.log(`Chênh lệch lợi nhuận so với "${BASELINE}", % (± khoảng tin cậy 95%)\n`);
console.log(['Kịch bản', ...names.filter(n => n !== BASELINE)].join(' | '));
for (const [title, change] of Object.entries(SCENARIOS)) {
  const c = { ...DEFAULTS, ...change };
  const results = Object.fromEntries(names.map(n => [n, []]));
  for (let s = 0; s < SEEDS; s++) {
    const world = makeWorld(100 + s, c);
    for (const n of names) results[n].push(run(world, c, POLICIES[n]));
  }
  const cells = names.filter(n => n !== BASELINE).map(n => {
    const gains = results[n].map((x, i) => (x.profit / results[BASELINE][i].profit - 1) * 100), mean = sum(gains) / SEEDS;
    const ci = 1.96 * Math.sqrt(sum(gains.map(g => (g - mean) ** 2)) / (SEEDS - 1) / SEEDS);
    return `${mean >= 0 ? '+' : ''}${mean.toFixed(1)} ±${ci.toFixed(1)}`;
  });
  console.log([title, ...cells].join(' | '));
  if (title !== 'Gốc') continue;
  const mean = (n, f) => sum(results[n].map(x => x[f])) / SEEDS;
  console.log('\nRiêng kịch bản gốc, mỗi chi nhánh mỗi ngày:');
  for (const n of names) console.log(`  ${n.padEnd(22)} lãi ${mean(n, 'profit').toFixed(0)}k, khách bỏ đi ${mean(n, 'lost').toFixed(1)}, ly thừa ${mean(n, 'left').toFixed(1)}`);
  console.log('');
}
