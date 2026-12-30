<?php
/**
 * Rename this file to config.php after uploading to your cPanel hosting.
 * Fill in your real MySQL database credentials and a strong random setup key.
 * NEVER commit config.php with real passwords to GitHub.
 */

return [
    'db_host' => 'localhost',
    'db_name' => 'YOUR_CPANEL_DB_NAME',
    'db_user' => 'YOUR_CPANEL_DB_USER',
    'db_pass' => 'YOUR_STRONG_DB_PASSWORD',
    'db_charset' => 'utf8mb4',

    // Required ONCE when creating the first admin account on /admin/index.php.
    // Change this to your own long secret text before opening the admin panel.
    'admin_setup_key' => 'CHANGE_THIS_TO_A_LONG_RANDOM_SETUP_KEY',

    // Number of unauthorized attempts from a different device before auto-blocking.
    'max_other_device_attempts' => 5,

    // Per-IP API rate limit (requests per 60 seconds).
    'rate_limit_per_minute' => 30,

    // Leave FALSE unless your hosting sits behind Cloudflare or a trusted reverse proxy.
    // Leaving this false prevents attackers from faking X-Forwarded-For IP headers.
    'trust_proxy_headers' => false,
];
