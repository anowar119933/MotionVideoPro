<?php
declare(strict_types=1);

require_once dirname(__DIR__) . '/db.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    json_response(['ok' => false, 'status' => 'method_not_allowed', 'message' => 'Only POST is allowed.'], 405);
}

$cfg = load_license_config();
$rateLimit = (int)($cfg['rate_limit_per_minute'] ?? 30);
$ip = get_client_ip($cfg);

$body = read_json_body();
$phone = normalize_bd_phone((string)($body['phone'] ?? ''));
$deviceId = sanitize_device_id((string)($body['device_id'] ?? ''));
$sessionToken = trim((string)($body['session_token'] ?? ''));

if (!is_valid_bd_phone($phone) || strlen($deviceId) < 6) {
    json_response([
        'ok' => false,
        'status' => 'invalid_request',
        'message' => 'অ্যাক্টিভেশন তথ্য সঠিক নয়।'
    ], 400);
}

$pdo = db();
enforce_ip_rate_limit($pdo, $ip, $rateLimit);

$stmt = $pdo->prepare('SELECT status, device_id, session_token_hash, failed_attempts FROM license_requests WHERE phone = :phone LIMIT 1');
$stmt->execute([':phone' => $phone]);
$row = $stmt->fetch();

if (!$row) {
    json_response([
        'ok' => false,
        'status' => 'not_found',
        'message' => 'এই নাম্বারটি মুছে ফেলা হয়েছে বা পাওয়া যায়নি। আবার অ্যাক্টিভেশন রিকোয়েস্ট পাঠান।'
    ]);
}

$status = (string)$row['status'];
$boundDevice = (string)($row['device_id'] ?? '');
$storedHash = (string)($row['session_token_hash'] ?? '');

if ($status !== 'approved') {
    switch ($status) {
        case 'pending':
            $msg = 'আপনার রিকোয়েস্ট এখনো অ্যাডমিন অনুমোদনের অপেক্ষায় আছে।';
            break;
        case 'rejected':
            $msg = 'আপনার রিকোয়েস্টটি অ্যাডমিন রিজেক্ট করেছেন।';
            break;
        case 'blocked':
            $msg = 'নিরাপত্তার কারণে একাউন্টটি ব্লক করা হয়েছে। অ্যাডমিনের সাথে যোগাযোগ করুন।';
            break;
        default:
            $msg = 'অ্যাকাউন্টটি সক্রিয় নয়।';
            break;
    }
    json_response([
        'ok' => false,
        'status' => $status,
        'failed_attempts' => (int)$row['failed_attempts'],
        'message' => $msg
    ]);
}

if ($boundDevice === '' || !hash_equals($boundDevice, $deviceId)) {
    json_response([
        'ok' => false,
        'status' => 'device_mismatch',
        'message' => 'এই নাম্বারটি অন্য একটি ডিভাইসে লক করা আছে।'
    ], 403);
}

if ($sessionToken === '' || $storedHash === '' || !hash_equals($storedHash, hash_session_token($sessionToken))) {
    json_response([
        'ok' => false,
        'status' => 'reauth_required',
        'message' => 'নিরাপত্তার জন্য আবার Active বাটনে ক্লিক করুন।'
    ], 401);
}

$upd = $pdo->prepare('UPDATE license_requests SET last_ip = :ip WHERE phone = :phone');
$upd->execute([':ip' => $ip, ':phone' => $phone]);

json_response([
    'ok' => true,
    'status' => 'approved',
    'phone' => $phone,
    'message' => 'অ্যাক্টিভ আছে।'
]);
