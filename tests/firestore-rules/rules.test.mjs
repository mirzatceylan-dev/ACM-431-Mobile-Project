// 7Stars Firestore güvenlik kuralı testleri (görev 33, Kişi 1).
// Çalıştırma: bu klasörde `npm install` (bir kez), sonra `npm test`.
// Testler yerel Firebase emülatöründe çalışır; gerçek veritabanına dokunmaz.
//
// Yazma testleri uygulamanın FirestoreReviewRepository'de gönderdiği batch'lerin birebir
// aynısını gönderir. Kotlin tarafında batch değişirse buradaki yardımcılar da güncellenmeli.

import { readFileSync } from 'node:fs';
import { after, before, beforeEach, describe, it } from 'mocha';
import {
  assertFails,
  assertSucceeds,
  initializeTestEnvironment,
} from '@firebase/rules-unit-testing';
import {
  collection,
  deleteDoc,
  doc,
  getDoc,
  getDocs,
  increment,
  query,
  serverTimestamp,
  setDoc,
  Timestamp,
  updateDoc,
  where,
  writeBatch,
} from 'firebase/firestore';
import assert from 'node:assert/strict';

const RULES = readFileSync(new URL('../../firestore.rules', import.meta.url), 'utf8');

const CRITERIA = ['SATISFACTION', 'DIFFICULTY', 'WORKLOAD', 'TEACHING', 'GRADING'];
const TAGS = ['PROJECT', 'MIDTERM', 'FINAL', 'ATTENDANCE_REQUIRED', 'QUIZ'];

const COURSE = 'cse-344';
const OTHER_COURSE = 'cse-101';
const TEACHER = 'ayse-yilmaz';
const OFFERING = `${COURSE}__${TEACHER}`;
const OTHER_OFFERING = `${OTHER_COURSE}__${TEACHER}`;

let env;

// --- Kullanıcılar -----------------------------------------------------------

const student = (uid, email = `${uid}@std.yeditepe.edu.tr`, verified = true) =>
  env.authenticatedContext(uid, { email, email_verified: verified }).firestore();

const alice = () => student('alice');
const bob = () => student('bob');
const guest = () => env.unauthenticatedContext().firestore();

// --- Başlangıç verisi (Kişi 2'nin aktarma scripti gibi, kurallar devre dışı) -------

async function seed({ aliceLastReviewAt } = {}) {
  await env.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await setDoc(doc(db, 'departments', 'cse'), { name: 'Bilgisayar Mühendisliği' });
    await setDoc(doc(db, 'courses', COURSE), { code: 'CSE 344', name: 'Software Engineering' });
    await setDoc(doc(db, 'courses', OTHER_COURSE), { code: 'CSE 101', name: 'Intro to CS' });
    await setDoc(doc(db, 'instructors', TEACHER), { name: 'Ayşe Yılmaz' });
    await setDoc(doc(db, 'offerings', OFFERING), { courseId: COURSE, instructorId: TEACHER });
    await setDoc(doc(db, 'offerings', OTHER_OFFERING), { courseId: OTHER_COURSE, instructorId: TEACHER });
    const aliceDoc = { displayName: 'Alice', email: 'alice@std.yeditepe.edu.tr', createdAt: Timestamp.now() };
    if (aliceLastReviewAt) aliceDoc.lastReviewAt = aliceLastReviewAt;
    await setDoc(doc(db, 'users', 'alice'), aliceDoc);
    await setDoc(doc(db, 'users', 'bob'), {
      displayName: 'Bob', email: 'bob@std.yeditepe.edu.tr', createdAt: Timestamp.now(),
    });
  });
}

async function adminGet(path) {
  let data;
  await env.withSecurityRulesDisabled(async (ctx) => {
    data = (await getDoc(doc(ctx.firestore(), path))).data();
  });
  return data;
}

async function adminSet(path, data) {
  await env.withSecurityRulesDisabled(async (ctx) => {
    await setDoc(doc(ctx.firestore(), path), data);
  });
}

// --- Uygulamanın batch'lerinin aynısı ---------------------------------------------

const draft = (overrides = {}) => ({
  courseId: COURSE,
  instructorId: TEACHER,
  term: '2025 Güz',
  scores: { SATISFACTION: 6, DIFFICULTY: 4, WORKLOAD: 3, TEACHING: 7, GRADING: 5 },
  tags: ['MIDTERM', 'PROJECT'],
  comment: 'Proje odaklı, keyifli bir ders.',
  ...overrides,
});

// updateSummaries(): ders, hoca ve ders–hoca özetleri.
function updateSummaries(batch, db, { reviewId, courseId, instructorId, countDelta, scoreDelta, tagDelta }) {
  const rating = {
    'rating.count': increment(countDelta),
    lastReviewId: reviewId,
    updatedAt: serverTimestamp(),
  };
  for (const c of CRITERIA) rating[`rating.sums.${c}`] = increment(scoreDelta[c] ?? 0);
  const courseFields = { ...rating };
  for (const t of TAGS) courseFields[`tagCounts.${t}`] = increment(tagDelta[t] ?? 0);
  batch.update(doc(db, 'courses', courseId), courseFields);
  batch.update(doc(db, 'instructors', instructorId), rating);
  batch.update(doc(db, 'offerings', `${courseId}__${instructorId}`), rating);
}

// submitReview(). `tamper` ile batch'e bir kural ihlali eklenir.
function submitBatch(db, uid, d = draft(), { reviewId = 'r1', tamper } = {}) {
  const batch = writeBatch(db);
  const review = {
    courseId: d.courseId,
    instructorId: d.instructorId,
    term: d.term,
    scores: d.scores,
    tags: [...d.tags].sort(),
    comment: d.comment ?? null,
    helpfulCount: 0,
    reportCount: 0,
    status: 'PUBLISHED',
    createdAt: serverTimestamp(),
  };
  const summary = {
    reviewId,
    courseId: d.courseId,
    instructorId: d.instructorId,
    countDelta: 1,
    scoreDelta: { ...d.scores },
    tagDelta: Object.fromEntries(d.tags.map((t) => [t, 1])),
  };
  tamper?.({ review, summary });
  batch.set(doc(db, 'reviews', reviewId), review);
  batch.set(doc(db, 'users', uid, 'myReviews', `${d.courseId}__${d.instructorId}`), {
    reviewId,
    createdAt: serverTimestamp(),
  });
  batch.update(doc(db, 'users', uid), { lastReviewAt: serverTimestamp() });
  if (!summary.skip) updateSummaries(batch, db, summary);
  return batch.commit();
}

// updateReview()
function editBatch(db, reviewId, old, d) {
  const batch = writeBatch(db);
  batch.update(doc(db, 'reviews', reviewId), {
    term: d.term,
    scores: d.scores,
    tags: [...d.tags].sort(),
    comment: d.comment ?? null,
    updatedAt: serverTimestamp(),
  });
  updateSummaries(batch, db, {
    reviewId,
    courseId: old.courseId,
    instructorId: old.instructorId,
    countDelta: 0,
    scoreDelta: Object.fromEntries(CRITERIA.map((c) => [c, d.scores[c] - old.scores[c]])),
    tagDelta: Object.fromEntries(TAGS.map((t) => [t, (d.tags.includes(t) ? 1 : 0) - (old.tags.includes(t) ? 1 : 0)])),
  });
  return batch.commit();
}

// deleteReview()
function deleteBatch(db, uid, reviewId, old) {
  const batch = writeBatch(db);
  batch.delete(doc(db, 'reviews', reviewId));
  batch.delete(doc(db, 'users', uid, 'myReviews', `${old.courseId}__${old.instructorId}`));
  updateSummaries(batch, db, {
    reviewId,
    courseId: old.courseId,
    instructorId: old.instructorId,
    countDelta: -1,
    scoreDelta: Object.fromEntries(CRITERIA.map((c) => [c, -old.scores[c]])),
    tagDelta: Object.fromEntries(old.tags.map((t) => [t, -1])),
  });
  return batch.commit();
}

// toggleHelpful()
function voteBatch(db, uid, reviewId, add) {
  const batch = writeBatch(db);
  const vote = doc(db, 'reviews', reviewId, 'helpfulVotes', uid);
  if (add) batch.set(vote, { createdAt: serverTimestamp() });
  else batch.delete(vote);
  batch.update(doc(db, 'reviews', reviewId), { helpfulCount: increment(add ? 1 : -1) });
  return batch.commit();
}

// reportReview()
function reportBatch(db, uid, reviewId, { reason = 'SPAM', note = null } = {}) {
  const batch = writeBatch(db);
  batch.set(doc(db, 'reports', `${reviewId}__${uid}`), {
    reviewId, reason, note, createdAt: serverTimestamp(),
  });
  batch.update(doc(db, 'reviews', reviewId), { reportCount: increment(1) });
  return batch.commit();
}

// ---------------------------------------------------------------------------------

before(async () => {
  env = await initializeTestEnvironment({
    projectId: 'demo-7stars',
    firestore: { rules: RULES },
  });
});

after(async () => {
  await env?.cleanup();
});

beforeEach(async () => {
  await env.clearFirestore();
  await seed();
});

describe('Kimlik: yalnızca doğrulanmış Yeditepe öğrencisi', () => {
  it('giriş yapmamış kullanıcı ders okuyamaz', async () => {
    await assertFails(getDoc(doc(guest(), 'courses', COURSE)));
  });

  it('maili doğrulanmamış öğrenci ders okuyamaz', async () => {
    const db = student('u1', 'u1@std.yeditepe.edu.tr', false);
    await assertFails(getDoc(doc(db, 'courses', COURSE)));
  });

  it('öğrenci olmayan mail (personel, gmail, sahte alan adı) ders okuyamaz', async () => {
    await assertFails(getDoc(doc(student('u2', 'u2@yeditepe.edu.tr'), 'courses', COURSE)));
    await assertFails(getDoc(doc(student('u3', 'u3@gmail.com'), 'courses', COURSE)));
    await assertFails(getDoc(doc(student('u4', 'u4@std.yeditepe.edu.tr.evil.com'), 'courses', COURSE)));
  });

  it('doğrulanmış öğrenci ders, hoca ve bölüm okur (büyük harfli mail dahil)', async () => {
    await assertSucceeds(getDoc(doc(alice(), 'courses', COURSE)));
    await assertSucceeds(getDoc(doc(alice(), 'instructors', TEACHER)));
    await assertSucceeds(getDoc(doc(alice(), 'departments', 'cse')));
    await assertSucceeds(getDoc(doc(student('u5', 'U5@STD.YEDITEPE.EDU.TR'), 'courses', COURSE)));
  });

  it('öğrenci katalog verisini değiştiremez', async () => {
    await assertFails(updateDoc(doc(alice(), 'courses', COURSE), { name: 'Değiştirildi' }));
    await assertFails(setDoc(doc(alice(), 'courses', 'yeni-ders'), { name: 'Sahte ders' }));
    await assertFails(deleteDoc(doc(alice(), 'instructors', TEACHER)));
  });
});

describe('Kullanıcı profili', () => {
  it('öğrenci kendi profilini oluşturur (ensureProfile)', async () => {
    const db = student('carol');
    await assertSucceeds(setDoc(doc(db, 'users', 'carol'), {
      displayName: 'Carol', email: 'carol@std.yeditepe.edu.tr', createdAt: serverTimestamp(),
    }));
  });

  it('profil başka birinin mailiyle ya da fazladan alanla oluşturulamaz', async () => {
    const db = student('carol');
    await assertFails(setDoc(doc(db, 'users', 'carol'), {
      displayName: 'Carol', email: 'alice@std.yeditepe.edu.tr', createdAt: serverTimestamp(),
    }));
    await assertFails(setDoc(doc(db, 'users', 'carol'), {
      displayName: 'Carol', email: 'carol@std.yeditepe.edu.tr', createdAt: serverTimestamp(), isAdmin: true,
    }));
  });

  it('başkasının profili okunamaz ve değiştirilemez', async () => {
    await assertFails(getDoc(doc(bob(), 'users', 'alice')));
    await assertFails(updateDoc(doc(bob(), 'users', 'alice'), { displayName: 'Hack' }));
    await assertSucceeds(getDoc(doc(alice(), 'users', 'alice')));
  });

  it('bekleme süresi geçmiş bir tarih yazılarak atlatılamaz', async () => {
    await assertFails(updateDoc(doc(alice(), 'users', 'alice'), {
      lastReviewAt: Timestamp.fromMillis(Date.now() - 3_600_000),
    }));
  });
});

describe('Değerlendirme yazma ve ortalamalar (görev 10, 11)', () => {
  it('uygulamanın gönderdiği istek kabul edilir ve özetler doğru güncellenir', async () => {
    await assertSucceeds(submitBatch(alice(), 'alice'));

    const course = await adminGet(`courses/${COURSE}`);
    assert.equal(course.rating.count, 1);
    assert.deepEqual(course.rating.sums, { SATISFACTION: 6, DIFFICULTY: 4, WORKLOAD: 3, TEACHING: 7, GRADING: 5 });
    assert.equal(course.tagCounts.MIDTERM, 1);
    assert.equal(course.tagCounts.PROJECT, 1);
    assert.equal(course.tagCounts.QUIZ, 0);
    assert.equal(course.name, 'Software Engineering');

    const offering = await adminGet(`offerings/${OFFERING}`);
    assert.equal(offering.rating.count, 1);
    assert.equal(offering.rating.sums.TEACHING, 7);
  });

  it('ortalamalar güncellenmeden tek başına değerlendirme yazılamaz', async () => {
    await assertFails(submitBatch(alice(), 'alice', draft(), {
      tamper: ({ summary }) => { summary.skip = true; },
    }));
  });

  it('ortalama şişirilemez (yorumdaki puandan farklı artış)', async () => {
    await assertFails(submitBatch(alice(), 'alice', draft(), {
      tamper: ({ summary }) => { summary.scoreDelta.TEACHING = 70; },
    }));
    await assertFails(submitBatch(alice(), 'alice', draft(), {
      tamper: ({ summary }) => { summary.countDelta = 5; },
    }));
    await assertFails(submitBatch(alice(), 'alice', draft(), {
      tamper: ({ summary }) => { summary.tagDelta.QUIZ = 1; },
    }));
  });

  it('geçersiz puan, eksik kriter, uzun yorum ve bilinmeyen etiket reddedilir', async () => {
    const s = draft().scores;
    await assertFails(submitBatch(alice(), 'alice', draft({ scores: { ...s, TEACHING: 8 } })));
    await assertFails(submitBatch(alice(), 'alice', draft({ scores: { ...s, GRADING: 0 } })));
    const { GRADING, ...missing } = s;
    await assertFails(submitBatch(alice(), 'alice', draft({ scores: missing })));
    await assertFails(submitBatch(alice(), 'alice', draft({ comment: 'a'.repeat(1001) })));
    await assertFails(submitBatch(alice(), 'alice', draft({ tags: ['PROJECT', 'HOMEWORK'] })));
  });

  it('yorum yazmadan (yalnızca puanla) ve tam 1000 karakterle değerlendirme yazılabilir', async () => {
    await assertSucceeds(submitBatch(alice(), 'alice', draft({ comment: null })));
    await assertSucceeds(submitBatch(bob(), 'bob', draft({ comment: 'b'.repeat(1000) }), { reviewId: 'r2' }));
  });

  it('başlangıç sayaçları ve durum değiştirilemez', async () => {
    await assertFails(submitBatch(alice(), 'alice', draft(), {
      tamper: ({ review }) => { review.helpfulCount = 50; },
    }));
    await assertFails(submitBatch(alice(), 'alice', draft(), {
      tamper: ({ review }) => { review.status = 'REMOVED'; },
    }));
  });

  it('katalogda olmayan ders–hoca ikilisine değerlendirme yazılamaz', async () => {
    await assertFails(submitBatch(alice(), 'alice', draft({ instructorId: 'olmayan-hoca' })));
  });

  it('başkası adına değerlendirme yazılamaz', async () => {
    await assertFails(submitBatch(bob(), 'alice'));
  });

  it('doğrulanmamış öğrenci değerlendirme yazamaz', async () => {
    await adminSet('users/eve', { displayName: 'Eve', email: 'eve@std.yeditepe.edu.tr', createdAt: Timestamp.now() });
    await assertFails(submitBatch(student('eve', 'eve@std.yeditepe.edu.tr', false), 'eve'));
  });
});

describe('Kötüye kullanım sınırları (görev 27)', () => {
  it('aynı ders–hoca ikilisine ikinci değerlendirme yazılamaz', async () => {
    await assertSucceeds(submitBatch(alice(), 'alice'));
    // Bekleme süresi dolmuş olsa bile.
    await env.withSecurityRulesDisabled(async (ctx) => {
      await updateDoc(doc(ctx.firestore(), 'users', 'alice'), {
        lastReviewAt: Timestamp.fromMillis(Date.now() - 60_000),
      });
    });
    await assertFails(submitBatch(alice(), 'alice', draft(), { reviewId: 'r2' }));
  });

  it('30 saniye dolmadan ikinci değerlendirme yazılamaz', async () => {
    await assertSucceeds(submitBatch(alice(), 'alice'));
    await assertFails(submitBatch(alice(), 'alice', draft({ courseId: OTHER_COURSE }), { reviewId: 'r2' }));
  });

  it('30 saniye dolduktan sonra başka bir derse değerlendirme yazılabilir', async () => {
    await env.clearFirestore();
    await seed({ aliceLastReviewAt: Timestamp.fromMillis(Date.now() - 31_000) });
    await assertSucceeds(submitBatch(alice(), 'alice', draft({ courseId: OTHER_COURSE }), { reviewId: 'r2' }));
  });
});

describe('Anonimlik', () => {
  it('değerlendirmeye yazar bilgisi eklenemez', async () => {
    await assertFails(submitBatch(alice(), 'alice', draft(), {
      tamper: ({ review }) => { review.authorUid = 'alice'; },
    }));
  });

  it('başkasının yazarlık kayıtları (myReviews) okunamaz', async () => {
    await assertSucceeds(submitBatch(alice(), 'alice'));
    await assertFails(getDoc(doc(bob(), 'users', 'alice', 'myReviews', OFFERING)));
    await assertFails(getDocs(collection(bob(), 'users', 'alice', 'myReviews')));
    await assertSucceeds(getDocs(collection(alice(), 'users', 'alice', 'myReviews')));
  });

  it('yayındaki yorumlar uygulamanın sorgusuyla okunur; durum filtresi olmadan sorgu reddedilir', async () => {
    await assertSucceeds(submitBatch(alice(), 'alice'));
    const reviews = collection(bob(), 'reviews');
    const ok = await assertSucceeds(getDocs(query(reviews,
      where('courseId', '==', COURSE), where('status', '==', 'PUBLISHED'))));
    assert.equal(ok.size, 1);
    await assertFails(getDocs(query(reviews, where('courseId', '==', COURSE))));
  });

  it('kaldırılmış yorumu yalnızca yazarı görür', async () => {
    await assertSucceeds(submitBatch(alice(), 'alice'));
    await env.withSecurityRulesDisabled(async (ctx) => {
      await updateDoc(doc(ctx.firestore(), 'reviews', 'r1'), { status: 'REMOVED' });
    });
    await assertFails(getDoc(doc(bob(), 'reviews', 'r1')));
    await assertSucceeds(getDoc(doc(alice(), 'reviews', 'r1')));
  });
});

describe('Düzenleme ve silme', () => {
  const edited = () => draft({
    scores: { SATISFACTION: 3, DIFFICULTY: 6, WORKLOAD: 5, TEACHING: 4, GRADING: 2 },
    tags: ['FINAL'],
    comment: 'Fikrim değişti.',
  });

  it('yazar düzenler; ortalamalar farka göre güncellenir', async () => {
    await assertSucceeds(submitBatch(alice(), 'alice'));
    await assertSucceeds(editBatch(alice(), 'r1', draft(), edited()));
    const course = await adminGet(`courses/${COURSE}`);
    assert.equal(course.rating.count, 1);
    assert.equal(course.rating.sums.SATISFACTION, 3);
    assert.equal(course.rating.sums.GRADING, 2);
    assert.equal(course.tagCounts.PROJECT, 0);
    assert.equal(course.tagCounts.FINAL, 1);
  });

  it('başkası düzenleyemez ve silemez', async () => {
    await assertSucceeds(submitBatch(alice(), 'alice'));
    await assertFails(editBatch(bob(), 'r1', draft(), edited()));
    await assertFails(deleteBatch(bob(), 'bob', 'r1', draft()));
  });

  it('yazar dersi veya hocayı değiştiremez', async () => {
    await assertSucceeds(submitBatch(alice(), 'alice'));
    await assertFails(updateDoc(doc(alice(), 'reviews', 'r1'), {
      courseId: OTHER_COURSE, updatedAt: serverTimestamp(),
    }));
  });

  it('yazar siler; sayaçlar sıfıra döner ve aynı derse yeniden yazabilir', async () => {
    await assertSucceeds(submitBatch(alice(), 'alice'));
    await assertSucceeds(deleteBatch(alice(), 'alice', 'r1', draft()));
    const course = await adminGet(`courses/${COURSE}`);
    assert.equal(course.rating.count, 0);
    for (const c of CRITERIA) assert.equal(course.rating.sums[c], 0);
    assert.equal(course.tagCounts.MIDTERM, 0);

    await env.withSecurityRulesDisabled(async (ctx) => {
      await updateDoc(doc(ctx.firestore(), 'users', 'alice'), {
        lastReviewAt: Timestamp.fromMillis(Date.now() - 60_000),
      });
    });
    await assertSucceeds(submitBatch(alice(), 'alice', draft(), { reviewId: 'r2' }));
  });
});

describe('Faydalı oy (görev 30)', () => {
  beforeEach(async () => {
    await assertSucceeds(submitBatch(alice(), 'alice'));
  });

  it('başka öğrenci oy verir ve geri alır', async () => {
    await assertSucceeds(voteBatch(bob(), 'bob', 'r1', true));
    assert.equal((await adminGet('reviews/r1')).helpfulCount, 1);
    await assertSucceeds(voteBatch(bob(), 'bob', 'r1', false));
    assert.equal((await adminGet('reviews/r1')).helpfulCount, 0);
  });

  it('aynı kişi ikinci kez oy veremez', async () => {
    await assertSucceeds(voteBatch(bob(), 'bob', 'r1', true));
    await assertFails(voteBatch(bob(), 'bob', 'r1', true));
  });

  it('kendi yorumuna oy verilemez', async () => {
    await assertFails(voteBatch(alice(), 'alice', 'r1', true));
  });

  it('oy kaydı olmadan sayaç artırılamaz; başkası adına oy verilemez', async () => {
    await assertFails(updateDoc(doc(bob(), 'reviews', 'r1'), { helpfulCount: increment(5) }));
    await assertFails(voteBatch(bob(), 'carol', 'r1', true));
  });
});

describe('Bildirim (görev 25)', () => {
  beforeEach(async () => {
    await assertSucceeds(submitBatch(alice(), 'alice'));
  });

  it('öğrenci bir yorumu bir kez bildirir', async () => {
    await assertSucceeds(reportBatch(bob(), 'bob', 'r1', { note: 'Hocaya hakaret var.' }));
    assert.equal((await adminGet('reviews/r1')).reportCount, 1);
    await assertFails(reportBatch(bob(), 'bob', 'r1'));
  });

  it('bildirimler öğrencilerce okunamaz', async () => {
    await assertSucceeds(reportBatch(bob(), 'bob', 'r1'));
    await assertFails(getDoc(doc(bob(), 'reports', 'r1__bob')));
    await assertFails(getDoc(doc(alice(), 'reports', 'r1__bob')));
  });

  it('geçersiz neden, uzun not ve sahte sayaç artışı reddedilir', async () => {
    await assertFails(reportBatch(bob(), 'bob', 'r1', { reason: 'BORING' }));
    await assertFails(reportBatch(bob(), 'bob', 'r1', { note: 'x'.repeat(501) }));
    await assertFails(updateDoc(doc(bob(), 'reviews', 'r1'), { reportCount: increment(3) }));
  });
});

describe('Favoriler', () => {
  const fav = (db, uid, type, targetId, id = `${type}__${targetId}`) =>
    setDoc(doc(db, 'users', uid, 'favorites', id), { type, targetId, addedAt: serverTimestamp() });

  it('öğrenci kendi favorisini ekler, okur ve siler', async () => {
    await assertSucceeds(fav(alice(), 'alice', 'COURSE', COURSE));
    await assertSucceeds(getDocs(collection(alice(), 'users', 'alice', 'favorites')));
    await assertSucceeds(deleteDoc(doc(alice(), 'users', 'alice', 'favorites', `COURSE__${COURSE}`)));
  });

  it('başkasının favorileri okunamaz ve değiştirilemez; geçersiz kayıt reddedilir', async () => {
    await assertFails(getDocs(collection(bob(), 'users', 'alice', 'favorites')));
    await assertFails(fav(bob(), 'alice', 'COURSE', COURSE));
    await assertFails(fav(alice(), 'alice', 'STUDENT', 'bob'));
    await assertFails(fav(alice(), 'alice', 'COURSE', COURSE, 'yanlis-id'));
  });
});
