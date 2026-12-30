<?php
declare(strict_types=1);

require_once dirname(__DIR__) . '/db.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    json_response(['ok' => false, 'status' => 'method_not_allowed', 'message' => 'Only POST is allowed.'], 405);
}

$cfg = load_license_config();
$maxAttempts = max(1, (int)($cfg['max_other_device_attempts'] ?? 5));
$rateLimit = (int)($cfg['rate_limit_per_minute'] ?? 30);
$ip = get_client_ip($cfg);

$body = read_json_body();
$phone = normalize_bd_phone((string)($body['phone'] ?? ''));
$deviceId = sanitize_device_id((string)($body['device_id'] ?? ''));
$deviceModel = sanitize_device_model((string)($body['device_model'] ?? ''));

if (!is_valid_bd_phone($phone)) {
    json_response([
        'ok' => false,
        'status' => 'invalid_phone',
        'message' => 'সঠিক ১১ ডিজিটের মোবাইল নাম্বার দিন (যেমন: 017XXXXXXXX)।'
    ], 400);
}

if (strlen($deviceId) < 6) {
    json_response([
        'ok' => false,
        'status' => 'invalid_device',
        'message' => 'ডিভাইস আইডি পাওয়া যায়নি। অ্যাপটি রিস্টার্ট করে আবার চেষ্টা করুন।'
    ], 400);
}

$pdo = db();
enforce_ip_rate_limit($pdo, $ip, $rateLimit);

$pdo->beginTransaction();
try {
    $stmt = $pdo->prepare('SELECT * FROM license_requests WHERE phone = :phone FOR UPDATE');
    $stmt->execute([':phone' => $phone]);
    $row = $stmt->fetch();

    // 1. Brand-new phone number -> create Pending Activation Request for Admin Panel notice
    if (!$row) {
        $ins = $pdo->prepare(
            'INSERT INTO license_requests (phone, device_id, device_model, first_ip, last_ip, status, failed_attempts)
             VALUES (:phone, :device_id, :device_model, :first_ip, :last_ip, :status, 0)'
        );
        $ins->execute([
            ':phone' => $phone,
            ':device_id' => $deviceId,
            ':device_model' => $deviceModel !== '' ? $deviceModel : null,
            ':first_ip' => $ip,
            ':last_ip' => $ip,
            ':status' => 'pending',
        ]);
        log_attempt($pdo, $phone, $deviceId, $deviceModel, $ip, 'new_request', 'New activation request created');
        $pdo->commit();

        json_response([
            'ok' => true,
            'status' => 'pending',
            'phone' => $phone,
            'message' => 'আপনার অ্যাক্টিভেশন রিকোয়েস্ট অ্যাডমিন প্যানেলে পাঠানো হয়েছে। অ্যাডমিন এপ্রুভ করলেই অ্যাপ চালু হয়ে যাবে।'
        ]);
    }

    $boundDevice = (string)($row['device_id'] ?? '');
    $status = (string)$row['status'];
    $failedAttempts = (int)$row['failed_attempts'];

    // 2. Rejected account
    if ($status === 'rejected') {
        $upd = $pdo->prepare('UPDATE license_requests SET last_ip = :ip WHERE id = :id');
        $upd->execute([':ip' => $ip, ':id' => $row['id']]);
        log_attempt($pdo, $phone, $deviceId, $deviceModel, $ip, 'rejected_retry', 'Retry on rejected number');
        $pdo->commit();

        json_response([
            'ok' => false,
            'status' => 'rejected',
            'phone' => $phone,
            'message' => 'আপনার রিকোয়েস্টটি অ্যাডমিন রিজেক্ট করেছেন। অর্ডার সংক্রান্ত সহায়তার জন্য অ্যাডমিনের সাথে যোগাযোগ করুন।'
        ]);
    }

    // 3. Already Blocked account
    if ($status === 'blocked') {
        $upd = $pdo->prepare('UPDATE license_requests SET last_ip = :ip WHERE id = :id');
        $upd->execute([':ip' => $ip, ':id' => $row['id']]);
        log_attempt($pdo, $phone, $deviceId, $deviceModel, $ip, 'blocked_retry', 'Retry on blocked account');
        $pdo->commit();

        json_response([
            'ok' => false,
            'status' => 'blocked',
            'phone' => $phone,
            'failed_attempts' => $failedAttempts,
            'message' => 'নিরাপত্তার কারণে এই একাউন্টটি ব্লক করা হয়েছে। আনব্লক করতে অ্যাডমিনের সাথে যোগাযোগ করুন।'
        ]);
    }

    // 4. Admin cleared device_id (Device Reset) or pre-approved phone -> bind to this first activating device
    if ($boundDevice === '') {
        $token = null;
        $tokenHash = $row['session_token_hash'];
        if ($status === 'approved') {
            $token = generate_session_token();
            $tokenHash = hash_session_token($token);
        }
        $upd = $pdo->prepare(
            'UPDATE license_requests
             SET device_id = :device_id,
                 device_model = :device_model,
                 first_ip = COALESCE(first_ip, :first_ip),
                 last_ip = :last_ip,
                 session_token_hash = :token_hash
             WHERE id = :id'
        );
        $upd->execute([
            ':device_id' => $deviceId,
            ':device_model' => $deviceModel !== '' ? $deviceModel : null,
            ':first_ip' => $ip,
            ':last_ip' => $ip,
            ':token_hash' => $tokenHash,
            ':id' => $row['id'],
        ]);
        log_attempt($pdo, $phone, $deviceId, $deviceModel, $ip, 'device_bound', "Device bound (status=$status)");
        $pdo->commit();

        if ($status === 'approved') {
            json_response([
                'ok' => true,
                'status' => 'approved',
                'phone' => $phone,
                'session_token' => $token,
                'message' => 'অভিনন্দন! আপনার অ্যাপ সফলভাবে অ্যাক্টিভ হয়েছে।'
            ]);
        }

        json_response([
            'ok' => true,
            'status' => 'pending',
            'phone' => $phone,
            'message' => 'আপনার রিকোয়েস্ট অ্যাডমিন অনুমোদনের অপেক্ষায় আছে।'
        ]);
    }

    // 5. Same bound device
    if (hash_equals($boundDevice, $deviceId)) {
        if ($status === 'approved') {
            $token = generate_session_token();
            $upd = $pdo->prepare(
                'UPDATE license_requests
                 SET last_ip = :ip,
                     device_model = COALESCE(NULLIF(:model, \'\'), device_model),
                     session_token_hash = :token_hash
                 WHERE id = :id'
            );
            $upd->execute([
                ':ip' => $ip,
                ':model' => $deviceModel,
                ':token_hash' => hash_session_token($token),
                ':id' => $row['id'],
            ]);
            log_attempt($pdo, $phone, $deviceId, $deviceModel, $ip, 'approved_login', 'Same device activated');
            $pdo->commit();

            json_response([
                'ok' => true,
                'status' => 'approved',
                'phone' => $phone,
                'session_token' => $token,
                'message' => 'অভিনন্দন! আপনার অ্যাপ সফলভাবে অ্যাক্টিভ হয়েছে।'
            ]);
        }

        // Still pending on same device
        $upd = $pdo->prepare('UPDATE license_requests SET last_ip = :ip WHERE id = :id');
        $upd->execute([':ip' => $ip, ':id' => $row['id']]);
        log_attempt($pdo, $phone, $deviceId, $deviceModel, $ip, 'pending_check', 'Checked while pending');
        $pdo->commit();

        json_response([
            'ok' => true,
            'status' => 'pending',
            'phone' => $phone,
            'message' => 'আপনার রিকোয়েস্ট অ্যাডমিন প্যানেলে পেন্ডিং আছে। অনুমোদনের পর আবার চেক করুন।'
        ]);
    }

    // 6. DIFFERENT DEVICE trying the same phone number -> increment failed attempts & auto-block at 5
    $newAttempts = $failedAttempts + 1;
    if ($newAttempts >= $maxAttempts) {
        $upd = $pdo->prepare(
            'UPDATE license_requests
             SET status = \'blocked\',
                 failed_attempts = :attempts,
                 last_ip = :ip,
                 session_token_hash = NULL,
                 blocked_at = NOW()
             WHERE id = :id'
        );
        $upd->execute([
            ':attempts' => $newAttempts,
            ':ip' => $ip,
            ':id' => $row['id'],
        ]);
        log_attempt(
            $pdo,
            $phone,
            $deviceId,
            $deviceModel,
            $ip,
            'auto_blocked',
            "Auto-blocked after $newAttempts attempts from another device (bound=$boundDevice)"
        );
        $pdo->commit();

        json_response([
            'ok' => false,
            'status' => 'blocked',
            'phone' => $phone,
            'failed_attempts' => $newAttempts,
            'remaining_attempts' => 0,
            'message' => "অন্য ডিভাইস থেকে {$maxAttempts} বার চেষ্টার কারণে একাউন্টটি অটো-ব্লক হয়ে গেছে। আনব্লক করতে অ্যাডমিনের সাথে যোগাযোগ করুন।"
        ], 403);
    }

    $remaining = $maxAttempts - $newAttempts;
    $upd = $pdo->prepare(
        'UPDATE license_requests
         SET failed_attempts = :attempts,
             last_ip = :ip
         WHERE id = :id'
    );
    $upd->execute([
        ':attempts' => $newAttempts,
        ':ip' => $ip,
        ':id' => $row['id'],
    ]);
    log_attempt(
        $pdo,
        $phone,
        $deviceId,
        $deviceModel,
        $ip,
        'device_mismatch',
        "Attempt $newAttempts/$maxAttempts from another device (bound=$boundDevice)"
    );
    $pdo->commit();

    json_response([
        'ok' => false,
        'status' => 'device_mismatch',
        'phone' => $phone,
        'failed_attempts' => $newAttempts,
        'remaining_attempts' => $remaining,
        'message' => "এই নাম্বারটি অন্য একটি ফোনে নিবন্ধিত। ১টি নাম্বার শুধু ১টি ডিভাইসে চলবে! আর {$remaining} বার চেষ্টা করলে একাউন্টটি অটো-ব্লক হয়ে যাবে।"
    ], 403);
} catch (Throwable $e) {
    if ($pdo->inTransaction()) {
        $pdo->rollBack();
    }
    json_response([
        'ok' => false,
        'status' => 'server_error',
        'message' => 'সার্ভারে সাময়িক সমস্যা হয়েছে। একটু পর আবার চেষ্টা করুন।'
    ], 500);
}
