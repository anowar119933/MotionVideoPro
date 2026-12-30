<?php
declare(strict_types=1);

/**
 * Shared database, security, IP detection, and phone normalization helpers.
 */

function load_license_config(): array
{
    static $cfg = null;
    if ($cfg !== null) {
        return $cfg;
    }
    $path = __DIR__ . '/config.php';
    if (!is_file($path)) {
        http_response_code(500);
        header('Content-Type: application/json; charset=utf-8');
        echo json_encode([
            'ok' => false,
            'status' => 'server_not_configured',
            'message' => 'সার্ভার কনফিগার করা হয়নি। config.php ফাইলটি সেটআপ করুন।'
        ], JSON_UNESCAPED_UNICODE);
        exit;
    }
    $loaded = require $path;
    if (!is_array($loaded)) {
        http_response_code(500);
        exit('Invalid config.php');
    }
    $cfg = $loaded;
    return $cfg;
}

function db(): PDO
{
    static $pdo = null;
    if ($pdo instanceof PDO) {
        return $pdo;
    }
    $cfg = load_license_config();
    $charset = $cfg['db_charset'] ?? 'utf8mb4';
    $dsn = sprintf(
        'mysql:host=%s;dbname=%s;charset=%s',
        $cfg['db_host'],
        $cfg['db_name'],
        $charset
    );
    $pdo = new PDO($dsn, $cfg['db_user'], $cfg['db_pass'], [
        PDO::ATTR_ERRMODE => PDO::ERRMODE_EXCEPTION,
        PDO::ATTR_DEFAULT_FETCH_MODE => PDO::FETCH_ASSOC,
        PDO::ATTR_EMULATE_PREPARES => false,
    ]);
    return $pdo;
}

function json_response(array $payload, int $statusCode = 200): void
{
    http_response_code($statusCode);
    header('Content-Type: application/json; charset=utf-8');
    header('Cache-Control: no-store, no-cache, must-revalidate, max-age=0');
    header('X-Content-Type-Options: nosniff');
    echo json_encode($payload, JSON_UNESCAPED_UNICODE);
    exit;
}

function read_json_body(): array
{
    $raw = file_get_contents('php://input');
    if ($raw === false || trim($raw) === '') {
        return $_POST;
    }
    $decoded = json_decode($raw, true);
    return is_array($decoded) ? $decoded : [];
}

function get_client_ip(array $cfg): string
{
    $remote = trim((string)($_SERVER['REMOTE_ADDR'] ?? '0.0.0.0'));
    if (!empty($cfg['trust_proxy_headers'])) {
        $candidates = [
            $_SERVER['HTTP_CF_CONNECTING_IP'] ?? '',
            explode(',', (string)($_SERVER['HTTP_X_FORWARDED_FOR'] ?? ''))[0] ?? '',
        ];
        foreach ($candidates as $candidate) {
            $ip = trim($candidate);
            if ($ip !== '' && filter_var($ip, FILTER_VALIDATE_IP)) {
                return substr($ip, 0, 45);
            }
        }
    }
    if (filter_var($remote, FILTER_VALIDATE_IP)) {
        return substr($remote, 0, 45);
    }
    return '0.0.0.0';
}

function normalize_bd_phone(string $raw): string
{
    $bnDigits = ['০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯'];
    $enDigits = ['0', '1', '2', '3', '4', '5', '6', '7', '8', '9'];
    $clean = str_replace($bnDigits, $enDigits, $raw);
    $digits = preg_replace('/[^0-9]/', '', $clean) ?? '';
    if (substr($digits, 0, 4) === '8801' && strlen($digits) === 13) {
        $digits = substr($digits, 2);
    } elseif (substr($digits, 0, 2) === '88' && strlen($digits) === 13) {
        $digits = substr($digits, 2);
    } elseif (strlen($digits) === 10 && substr($digits, 0, 1) === '1') {
        $digits = '0' . $digits;
    }
    return $digits;
}

function is_valid_bd_phone(string $normalized): bool
{
    return (bool)preg_match('/^01[3-9][0-9]{8}$/', $normalized);
}

function sanitize_device_id(string $raw): string
{
    $clean = preg_replace('/[^a-zA-Z0-9._-]/', '', trim($raw)) ?? '';
    return substr($clean, 0, 120);
}

function sanitize_device_model(string $raw): string
{
    $clean = preg_replace('/[\x00-\x1F\x7F]/u', '', trim($raw)) ?? '';
    return substr($clean, 0, 110);
}

function log_attempt(
    PDO $pdo,
    string $phone,
    ?string $deviceId,
    ?string $deviceModel,
    string $ip,
    string $eventType,
    string $detail = ''
): void {
    $stmt = $pdo->prepare(
        'INSERT INTO attempt_logs (phone, device_id, device_model, ip_address, event_type, detail)
         VALUES (:phone, :device_id, :device_model, :ip, :event_type, :detail)'
    );
    $stmt->execute([
        ':phone' => substr($phone, 0, 20),
        ':device_id' => $deviceId !== null ? substr($deviceId, 0, 128) : null,
        ':device_model' => $deviceModel !== null ? substr($deviceModel, 0, 120) : null,
        ':ip' => substr($ip, 0, 45),
        ':event_type' => substr($eventType, 0, 40),
        ':detail' => substr($detail, 0, 255),
    ]);
}

function enforce_ip_rate_limit(PDO $pdo, string $ip, int $maxPerMinute): void
{
    if ($maxPerMinute <= 0) {
        return;
    }
    $stmt = $pdo->prepare(
        'SELECT COUNT(*) FROM attempt_logs
         WHERE ip_address = :ip AND created_at >= (NOW() - INTERVAL 60 SECOND)'
    );
    $stmt->execute([':ip' => $ip]);
    $count = (int)$stmt->fetchColumn();
    if ($count >= $maxPerMinute) {
        json_response([
            'ok' => false,
            'status' => 'rate_limited',
            'message' => 'অনেক দ্রুত চেষ্টা করা হচ্ছে। ১ মিনিট পর আবার চেষ্টা করুন।'
        ], 429);
    }
}

function generate_session_token(): string
{
    return bin2hex(random_bytes(32));
}

function hash_session_token(string $token): string
{
    return hash('sha256', $token);
}

function h(string $value): string
{
    return htmlspecialchars($value, ENT_QUOTES | ENT_SUBSTITUTE, 'UTF-8');
}
