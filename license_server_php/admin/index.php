<?php
declare(strict_types=1);

require_once dirname(__DIR__) . '/db.php';

$isHttps = (!empty($_SERVER['HTTPS']) && $_SERVER['HTTPS'] !== 'off')
    || (($_SERVER['SERVER_PORT'] ?? '') === '443');

session_set_cookie_params([
    'lifetime' => 0,
    'path' => '/',
    'secure' => $isHttps,
    'httponly' => true,
    'samesite' => 'Lax',
]);
session_start();

header('X-Content-Type-Options: nosniff');
header('X-Frame-Options: DENY');
header('Referrer-Policy: same-origin');

if (empty($_SESSION['csrf_token'])) {
    $_SESSION['csrf_token'] = bin2hex(random_bytes(32));
}
$csrf = (string)$_SESSION['csrf_token'];

$cfg = load_license_config();
$pdo = db();

$flash = '';
$flashType = 'info';

$adminCount = (int)$pdo->query('SELECT COUNT(*) FROM admins')->fetchColumn();

function verify_csrf(string $expected): void
{
    $provided = (string)($_POST['csrf_token'] ?? '');
    if ($provided === '' || !hash_equals($expected, $provided)) {
        http_response_code(403);
        exit('Invalid CSRF token. Please refresh the page.');
    }
}

// Handle POST actions
if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    verify_csrf($csrf);
    $action = (string)($_POST['action'] ?? '');

    // One-time admin account setup (locked forever once an admin exists)
    if ($action === 'setup_admin' && $adminCount === 0) {
        $setupKey = trim((string)($_POST['setup_key'] ?? ''));
        $username = trim((string)($_POST['username'] ?? ''));
        $password = (string)($_POST['password'] ?? '');
        $expectedKey = (string)($cfg['admin_setup_key'] ?? '');

        if ($expectedKey === '' || $expectedKey === 'CHANGE_THIS_TO_A_LONG_RANDOM_SETUP_KEY') {
            $flash = 'প্রথমে config.php ফাইলে একটি শক্তিশালী admin_setup_key সেট করুন।';
            $flashType = 'error';
        } elseif (!hash_equals($expectedKey, $setupKey)) {
            $flash = 'সেটআপ কি সঠিক নয়।';
            $flashType = 'error';
        } elseif (strlen($username) < 3 || strlen($password) < 8) {
            $flash = 'ইউজারনেম কমপক্ষে ৩ অক্ষর এবং পাসওয়ার্ড কমপক্ষে ৮ অক্ষরের হতে হবে।';
            $flashType = 'error';
        } else {
            $hash = password_hash($password, PASSWORD_DEFAULT);
            $ins = $pdo->prepare('INSERT INTO admins (username, password_hash) VALUES (:u, :p)');
            $ins->execute([':u' => $username, ':p' => $hash]);
            $adminCount = 1;
            $flash = 'অ্যাডমিন একাউন্ট তৈরি হয়েছে! এখন লগইন করুন।';
            $flashType = 'ok';
        }
    } elseif ($action === 'login') {
        $username = trim((string)($_POST['username'] ?? ''));
        $password = (string)($_POST['password'] ?? '');
        $stmt = $pdo->prepare('SELECT id, username, password_hash FROM admins WHERE username = :u LIMIT 1');
        $stmt->execute([':u' => $username]);
        $admin = $stmt->fetch();
        if ($admin && password_verify($password, (string)$admin['password_hash'])) {
            session_regenerate_id(true);
            $_SESSION['admin_id'] = (int)$admin['id'];
            $_SESSION['admin_user'] = (string)$admin['username'];
            header('Location: index.php');
            exit;
        }
        $flash = 'ইউজারনেম বা পাসওয়ার্ড ভুল হয়েছে।';
        $flashType = 'error';
    } elseif ($action === 'logout') {
        $_SESSION = [];
        session_destroy();
        header('Location: index.php');
        exit;
    } elseif (!empty($_SESSION['admin_id'])) {
        $id = (int)($_POST['id'] ?? 0);

        if ($action === 'approve' && $id > 0) {
            $upd = $pdo->prepare(
                'UPDATE license_requests
                 SET status = \'approved\', failed_attempts = 0, approved_at = NOW(), blocked_at = NULL
                 WHERE id = :id'
            );
            $upd->execute([':id' => $id]);
            $flash = 'একাউন্ট এপ্রুভ করা হয়েছে — ইউজার এখন অ্যাপটি ব্যবহার করতে পারবেন।';
            $flashType = 'ok';
        } elseif ($action === 'reject' && $id > 0) {
            $upd = $pdo->prepare(
                'UPDATE license_requests
                 SET status = \'rejected\', session_token_hash = NULL
                 WHERE id = :id'
            );
            $upd->execute([':id' => $id]);
            $flash = 'রিকোয়েস্টটি রিজেক্ট করা হয়েছে — একাউন্টটি চালু হবে না।';
            $flashType = 'warn';
        } elseif ($action === 'unblock' && $id > 0) {
            $upd = $pdo->prepare(
                'UPDATE license_requests
                 SET status = \'approved\', failed_attempts = 0, blocked_at = NULL
                 WHERE id = :id'
            );
            $upd->execute([':id' => $id]);
            $flash = 'একাউন্টটি আনব্লক করে আবার সচল করা হয়েছে।';
            $flashType = 'ok';
        } elseif ($action === 'reset_device' && $id > 0) {
            $upd = $pdo->prepare(
                'UPDATE license_requests
                 SET device_id = NULL, device_model = NULL, session_token_hash = NULL, failed_attempts = 0,
                     status = CASE WHEN status = \'blocked\' THEN \'approved\' ELSE status END
                 WHERE id = :id'
            );
            $upd->execute([':id' => $id]);
            $flash = 'ডিভাইস লক রিসেট হয়েছে — ইউজার এখন নতুন ১টি ফোনে Active করতে পারবেন।';
            $flashType = 'ok';
        } elseif ($action === 'delete' && $id > 0) {
            $find = $pdo->prepare('SELECT phone FROM license_requests WHERE id = :id');
            $find->execute([':id' => $id]);
            $phoneToDelete = $find->fetchColumn();
            if ($phoneToDelete !== false) {
                $delLogs = $pdo->prepare('DELETE FROM attempt_logs WHERE phone = :phone');
                $delLogs->execute([':phone' => (string)$phoneToDelete]);
            }
            $del = $pdo->prepare('DELETE FROM license_requests WHERE id = :id');
            $del->execute([':id' => $id]);
            $flash = 'রেকর্ডটি স্থায়ীভাবে ডিলিট করা হয়েছে।';
            $flashType = 'warn';
        } elseif ($action === 'add_phone') {
            $phone = normalize_bd_phone((string)($_POST['phone'] ?? ''));
            $name = trim((string)($_POST['customer_name'] ?? ''));
            $note = trim((string)($_POST['notes'] ?? ''));
            $status = (string)($_POST['initial_status'] ?? 'approved');
            if (!in_array($status, ['approved', 'pending'], true)) {
                $status = 'approved';
            }
            if (!is_valid_bd_phone($phone)) {
                $flash = 'সঠিক ১১ ডিজিটের মোবাইল নাম্বার দিন।';
                $flashType = 'error';
            } else {
                $ins = $pdo->prepare(
                    'INSERT INTO license_requests (phone, customer_name, status, notes, approved_at)
                     VALUES (:phone, :name, :status, :notes, CASE WHEN :status2 = \'approved\' THEN NOW() ELSE NULL END)
                     ON DUPLICATE KEY UPDATE
                       customer_name = COALESCE(NULLIF(VALUES(customer_name), \'\'), customer_name),
                       notes = COALESCE(NULLIF(VALUES(notes), \'\'), notes),
                       status = VALUES(status),
                       failed_attempts = 0,
                       blocked_at = NULL'
                );
                $ins->execute([
                    ':phone' => $phone,
                    ':name' => substr($name, 0, 120),
                    ':status' => $status,
                    ':status2' => $status,
                    ':notes' => substr($note, 0, 255),
                ]);
                $flash = "নাম্বার {$phone} সফলভাবে যোগ/আপডেট হয়েছে।";
                $flashType = 'ok';
            }
        }
    }
}

$isLoggedIn = !empty($_SESSION['admin_id']);
$counts = ['pending' => 0, 'approved' => 0, 'blocked' => 0, 'rejected' => 0];
$rows = [];
$logs = [];
$filterStatus = (string)($_GET['status'] ?? 'all');
$search = trim((string)($_GET['q'] ?? ''));

if ($isLoggedIn) {
    $statStmt = $pdo->query('SELECT status, COUNT(*) AS cnt FROM license_requests GROUP BY status');
    foreach ($statStmt->fetchAll() as $st) {
        $k = (string)$st['status'];
        if (isset($counts[$k])) {
            $counts[$k] = (int)$st['cnt'];
        }
    }

    $where = [];
    $params = [];
    if (in_array($filterStatus, ['pending', 'approved', 'blocked', 'rejected'], true)) {
        $where[] = 'status = :status';
        $params[':status'] = $filterStatus;
    }
    if ($search !== '') {
        $normSearch = normalize_bd_phone($search);
        $where[] = '(phone LIKE :q1 OR last_ip LIKE :q2 OR first_ip LIKE :q3 OR customer_name LIKE :q4)';
        $params[':q1'] = '%' . ($normSearch !== '' ? $normSearch : $search) . '%';
        $params[':q2'] = '%' . $search . '%';
        $params[':q3'] = '%' . $search . '%';
        $params[':q4'] = '%' . $search . '%';
    }
    $sql = 'SELECT * FROM license_requests';
    if ($where) {
        $sql .= ' WHERE ' . implode(' AND ', $where);
    }
    $sql .= " ORDER BY FIELD(status, 'pending', 'blocked', 'approved', 'rejected'), updated_at DESC LIMIT 300";
    $stmt = $pdo->prepare($sql);
    $stmt->execute($params);
    $rows = $stmt->fetchAll();

    $logStmt = $pdo->query('SELECT * FROM attempt_logs ORDER BY id DESC LIMIT 60');
    $logs = $logStmt->fetchAll();
}
?>
<!doctype html>
<html lang="bn">
<head>
  <meta charset="utf-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <?php if ($isLoggedIn && empty($_GET['no_refresh'])): ?>
    <meta http-equiv="refresh" content="20">
  <?php endif; ?>
  <title>অ্যাপ লাইসেন্স অ্যাডমিন প্যানেল</title>
  <style>
    :root {
      --bg: #071315; --card: #0e2024; --border: #1e3f45; --text: #f3f9f8; --muted: #98b4b0;
      --gold: #facc15; --ok: #10b981; --warn: #f59e0b; --err: #ef4444; --blue: #38bdf8;
    }
    * { box-sizing: border-box; }
    body { margin: 0; font-family: system-ui, -apple-system, "Noto Sans Bengali", sans-serif; background: var(--bg); color: var(--text); }
    .wrap { max-width: 1180px; margin: 0 auto; padding: 20px 16px 60px; }
    .top { display: flex; flex-wrap: wrap; justify-content: space-between; align-items: center; gap: 12px; margin-bottom: 18px; }
    .brand { font-size: 20px; font-weight: 800; color: var(--gold); }
    .notice { background: #1c2c12; border: 1px solid var(--gold); color: #fef08a; padding: 12px 14px; border-radius: 12px; margin-bottom: 14px; font-weight: 600; }
    .flash { padding: 12px 14px; border-radius: 12px; margin-bottom: 14px; font-weight: 600; border: 1px solid var(--border); background: var(--card); }
    .flash.ok { border-color: var(--ok); color: #a7f3d0; }
    .flash.warn { border-color: var(--warn); color: #fde68a; }
    .flash.error { border-color: var(--err); color: #fecaca; }
    .cards { display: grid; grid-template-columns: repeat(auto-fit, minmax(170px, 1fr)); gap: 12px; margin-bottom: 18px; }
    .stat { background: var(--card); border: 1px solid var(--border); border-radius: 14px; padding: 14px; }
    .stat .num { font-size: 28px; font-weight: 800; }
    .stat .lbl { color: var(--muted); font-size: 13px; }
    .panel { background: var(--card); border: 1px solid var(--border); border-radius: 14px; padding: 16px; margin-bottom: 18px; }
    .tabs { display: flex; flex-wrap: wrap; gap: 8px; align-items: center; justify-content: space-between; margin-bottom: 12px; }
    .tab-group { display: flex; flex-wrap: wrap; gap: 8px; }
    .tab { text-decoration: none; color: var(--text); border: 1px solid var(--border); padding: 7px 12px; border-radius: 999px; font-size: 13px; }
    .tab.active { background: var(--gold); color: #0b1416; border-color: var(--gold); font-weight: 700; }
    input, select, button { font-family: inherit; font-size: 14px; }
    input, select { background: #081619; color: var(--text); border: 1px solid var(--border); border-radius: 10px; padding: 9px 11px; }
    .btn { border: 0; border-radius: 10px; padding: 8px 12px; font-weight: 700; cursor: pointer; color: #081214; }
    .btn-ok { background: var(--ok); }
    .btn-warn { background: var(--warn); }
    .btn-err { background: var(--err); color: #fff; }
    .btn-blue { background: var(--blue); }
    .btn-ghost { background: transparent; color: var(--text); border: 1px solid var(--border); }
    .table-wrap { overflow-x: auto; }
    table { width: 100%; border-collapse: collapse; font-size: 13px; }
    th, td { text-align: left; padding: 10px 8px; border-bottom: 1px solid var(--border); vertical-align: top; }
    th { color: var(--muted); font-weight: 600; white-space: nowrap; }
    .badge { display: inline-block; padding: 3px 9px; border-radius: 999px; font-size: 12px; font-weight: 700; }
    .b-pending { background: #422006; color: #fde047; }
    .b-approved { background: #064e3b; color: #6ee7b7; }
    .b-blocked { background: #450a0a; color: #fca5a5; }
    .b-rejected { background: #1f2937; color: #d1d5db; }
    .actions { display: flex; flex-wrap: wrap; gap: 6px; }
    .mono { font-family: ui-monospace, SFMono-Regular, monospace; font-size: 12px; color: #bae6fd; word-break: break-all; }
    .auth-box { max-width: 420px; margin: 60px auto; background: var(--card); border: 1px solid var(--border); border-radius: 16px; padding: 24px; }
    .auth-box label { display: block; font-size: 13px; color: var(--muted); margin: 12px 0 4px; }
    .auth-box input { width: 100%; }
    .auth-box button { width: 100%; margin-top: 16px; padding: 11px; }
    .row-form { display: flex; flex-wrap: wrap; gap: 8px; align-items: center; }
  </style>
</head>
<body>
<div class="wrap">
  <?php if ($adminCount === 0): ?>
    <div class="auth-box">
      <div class="brand">অ্যাডমিন প্রথম সেটআপ</div>
      <p style="color:var(--muted);font-size:13px;">config.php ফাইলে দেওয়া setup key ব্যবহার করে অ্যাডমিন একাউন্ট তৈরি করুন।</p>
      <?php if ($flash !== ''): ?><div class="flash <?= h($flashType) ?>"><?= h($flash) ?></div><?php endif; ?>
      <form method="post">
        <input type="hidden" name="csrf_token" value="<?= h($csrf) ?>">
        <input type="hidden" name="action" value="setup_admin">
        <label>Setup Key (config.php থেকে)</label>
        <input type="password" name="setup_key" required>
        <label>Admin Username</label>
        <input type="text" name="username" minlength="3" required>
        <label>Admin Password (কমপক্ষে ৮ অক্ষর)</label>
        <input type="password" name="password" minlength="8" required>
        <button type="submit" class="btn btn-ok">অ্যাডমিন তৈরি করুন</button>
      </form>
    </div>
  <?php elseif (!$isLoggedIn): ?>
    <div class="auth-box">
      <div class="brand">অ্যাপ লাইসেন্স অ্যাডমিন লগইন</div>
      <?php if ($flash !== ''): ?><div class="flash <?= h($flashType) ?>"><?= h($flash) ?></div><?php endif; ?>
      <form method="post">
        <input type="hidden" name="csrf_token" value="<?= h($csrf) ?>">
        <input type="hidden" name="action" value="login">
        <label>Username</label>
        <input type="text" name="username" required>
        <label>Password</label>
        <input type="password" name="password" required>
        <button type="submit" class="btn btn-ok">লগইন করুন</button>
      </form>
    </div>
  <?php else: ?>
    <div class="top">
      <div>
        <div class="brand">অ্যাপ লাইসেন্স ও ডিভাইস কন্ট্রোল প্যানেল</div>
        <div style="color:var(--muted);font-size:13px;">স্বাগতম, <?= h((string)$_SESSION['admin_user']) ?> • প্রতি ২০ সেকেন্ডে অটো-রিফ্রেশ হয়</div>
      </div>
      <form method="post">
        <input type="hidden" name="csrf_token" value="<?= h($csrf) ?>">
        <input type="hidden" name="action" value="logout">
        <button type="submit" class="btn btn-ghost">লগআউট</button>
      </form>
    </div>

    <?php if ($flash !== ''): ?><div class="flash <?= h($flashType) ?>"><?= h($flash) ?></div><?php endif; ?>

    <?php if ($counts['pending'] > 0): ?>
      <div class="notice">
        🔔 নতুন নোটিশ: <?= (int)$counts['pending'] ?> টি অ্যাক্টিভেশন রিকোয়েস্ট আপনার অনুমোদনের (Approve / Reject) অপেক্ষায় আছে!
      </div>
    <?php endif; ?>

    <div class="cards">
      <div class="stat"><div class="num" style="color:var(--gold);"><?= (int)$counts['pending'] ?></div><div class="lbl">পেন্ডিং রিকোয়েস্ট</div></div>
      <div class="stat"><div class="num" style="color:var(--ok);"><?= (int)$counts['approved'] ?></div><div class="lbl">এক্টিভ (Approved)</div></div>
      <div class="stat"><div class="num" style="color:var(--err);"><?= (int)$counts['blocked'] ?></div><div class="lbl">অটো-ব্লকড</div></div>
      <div class="stat"><div class="num" style="color:var(--muted);"><?= (int)$counts['rejected'] ?></div><div class="lbl">রিজেক্টেড</div></div>
    </div>

    <div class="panel">
      <div style="font-weight:700;margin-bottom:10px;">নতুন নাম্বার ম্যানুয়ালি অ্যাড / প্রি-এপ্রুভ করুন (ল্যান্ডিং পেইজ অর্ডারের পর)</div>
      <form method="post" class="row-form">
        <input type="hidden" name="csrf_token" value="<?= h($csrf) ?>">
        <input type="hidden" name="action" value="add_phone">
        <input type="text" name="phone" placeholder="017XXXXXXXX" required>
        <input type="text" name="customer_name" placeholder="ক্রেতার নাম (ঐচ্ছিক)">
        <input type="text" name="notes" placeholder="অর্ডার নোট (ঐচ্ছিক)">
        <select name="initial_status">
          <option value="approved">এপ্রুভড হিসেবে রাখুন</option>
          <option value="pending">পেন্ডিং রাখুন</option>
        </select>
        <button type="submit" class="btn btn-ok">যোগ করুন</button>
      </form>
    </div>

    <div class="panel">
      <div class="tabs">
        <div class="tab-group">
          <?php
            $tabList = [
                'all' => 'সব',
                'pending' => 'পেন্ডিং (' . $counts['pending'] . ')',
                'approved' => 'এক্টিভ (' . $counts['approved'] . ')',
                'blocked' => 'ব্লকড (' . $counts['blocked'] . ')',
                'rejected' => 'রিজেক্টেড (' . $counts['rejected'] . ')',
            ];
            foreach ($tabList as $key => $label):
          ?>
            <a class="tab <?= $filterStatus === $key ? 'active' : '' ?>" href="?status=<?= h($key) ?>&q=<?= urlencode($search) ?>"><?= h($label) ?></a>
          <?php endforeach; ?>
        </div>
        <form method="get" class="row-form">
          <input type="hidden" name="status" value="<?= h($filterStatus) ?>">
          <input type="text" name="q" value="<?= h($search) ?>" placeholder="নাম্বার / IP / নাম খুঁজুন">
          <button type="submit" class="btn btn-blue">খুঁজুন</button>
        </form>
      </div>

      <div class="table-wrap">
        <table>
          <thead>
            <tr>
              <th>নাম্বার / নাম</th>
              <th>স্ট্যাটাস</th>
              <th>ডিভাইস আইডি ও মডেল</th>
              <th>IP অ্যাড্রেস</th>
              <th>অন্য ফোনে চেষ্টা</th>
              <th>অ্যাকশন</th>
            </tr>
          </thead>
          <tbody>
            <?php if (empty($rows)): ?>
              <tr><td colspan="6" style="color:var(--muted);text-align:center;padding:24px;">কোনো রিকোয়েস্ট পাওয়া যায়নি।</td></tr>
            <?php endif; ?>
            <?php foreach ($rows as $r): $st = (string)$r['status']; ?>
              <tr>
                <td>
                  <div style="font-weight:700;font-size:14px;"><?= h((string)$r['phone']) ?></div>
                  <?php if (!empty($r['customer_name'])): ?><div style="color:var(--muted);"><?= h((string)$r['customer_name']) ?></div><?php endif; ?>
                  <?php if (!empty($r['notes'])): ?><div style="color:#fde68a;font-size:12px;"><?= h((string)$r['notes']) ?></div><?php endif; ?>
                </td>
                <td><span class="badge b-<?= h($st) ?>"><?= h(strtoupper($st)) ?></span><div style="color:var(--muted);font-size:11px;margin-top:4px;"><?= h((string)$r['updated_at']) ?></div></td>
                <td>
                  <div class="mono"><?= h((string)($r['device_id'] ?: '— (রিসেট/নতুন)')) ?></div>
                  <div style="color:var(--muted);font-size:12px;"><?= h((string)($r['device_model'] ?? '')) ?></div>
                </td>
                <td>
                  <div>প্রথম: <span class="mono"><?= h((string)($r['first_ip'] ?? '—')) ?></span></div>
                  <div>শেষ: <span class="mono"><?= h((string)($r['last_ip'] ?? '—')) ?></span></div>
                </td>
                <td style="font-weight:700;color:<?= ((int)$r['failed_attempts'] >= 5) ? 'var(--err)' : 'var(--gold)' ?>;">
                  <?= (int)$r['failed_attempts'] ?> / <?= (int)($cfg['max_other_device_attempts'] ?? 5) ?>
                </td>
                <td>
                  <div class="actions">
                    <?php if ($st === 'pending' || $st === 'rejected'): ?>
                      <form method="post"><input type="hidden" name="csrf_token" value="<?= h($csrf) ?>"><input type="hidden" name="action" value="approve"><input type="hidden" name="id" value="<?= (int)$r['id'] ?>"><button class="btn btn-ok" type="submit">এপ্রুভ</button></form>
                    <?php endif; ?>
                    <?php if ($st === 'pending' || $st === 'approved'): ?>
                      <form method="post"><input type="hidden" name="csrf_token" value="<?= h($csrf) ?>"><input type="hidden" name="action" value="reject"><input type="hidden" name="id" value="<?= (int)$r['id'] ?>"><button class="btn btn-warn" type="submit">রিজেক্ট</button></form>
                    <?php endif; ?>
                    <?php if ($st === 'blocked'): ?>
                      <form method="post"><input type="hidden" name="csrf_token" value="<?= h($csrf) ?>"><input type="hidden" name="action" value="unblock"><input type="hidden" name="id" value="<?= (int)$r['id'] ?>"><button class="btn btn-ok" type="submit">আনব্লক</button></form>
                    <?php endif; ?>
                    <?php if (!empty($r['device_id'])): ?>
                      <form method="post" onsubmit="return confirm('এই নাম্বারের ডিভাইস লক রিসেট করতে চান?')"><input type="hidden" name="csrf_token" value="<?= h($csrf) ?>"><input type="hidden" name="action" value="reset_device"><input type="hidden" name="id" value="<?= (int)$r['id'] ?>"><button class="btn btn-blue" type="submit">ডিভাইস রিসেট</button></form>
                    <?php endif; ?>
                    <form method="post" onsubmit="return confirm('এই রেকর্ডটি স্থায়ীভাবে ডিলিট করতে চান?')"><input type="hidden" name="csrf_token" value="<?= h($csrf) ?>"><input type="hidden" name="action" value="delete"><input type="hidden" name="id" value="<?= (int)$r['id'] ?>"><button class="btn btn-err" type="submit">ডিলিট</button></form>
                  </div>
                </td>
              </tr>
            <?php endforeach; ?>
          </tbody>
        </table>
      </div>
    </div>

    <div class="panel">
      <div style="font-weight:700;margin-bottom:10px;">সর্বশেষ IP ও ডিভাইস লগ (সিকিউরিটি হিস্ট্রি)</div>
      <div class="table-wrap">
        <table>
          <thead>
            <tr><th>সময়</th><th>নাম্বার</th><th>ইভেন্ট</th><th>IP</th><th>ডিভাইস ও বিবরণ</th></tr>
          </thead>
          <tbody>
            <?php foreach ($logs as $lg): ?>
              <tr>
                <td style="white-space:nowrap;color:var(--muted);"><?= h((string)$lg['created_at']) ?></td>
                <td class="mono"><?= h((string)$lg['phone']) ?></td>
                <td><?= h((string)$lg['event_type']) ?></td>
                <td class="mono"><?= h((string)$lg['ip_address']) ?></td>
                <td><div class="mono"><?= h((string)($lg['device_id'] ?? '')) ?></div><div style="color:var(--muted);font-size:12px;"><?= h((string)($lg['detail'] ?? '')) ?></div></td>
              </tr>
            <?php endforeach; ?>
          </tbody>
        </table>
      </div>
    </div>
  <?php endif; ?>
</div>
</body>
</html>
