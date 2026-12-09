<?php
$pdo = new PDO(
    'mysql:host=127.0.0.1;dbname=sabrina_lokal;charset=utf8mb4',
    'root', '',
    [PDO::ATTR_ERRMODE => PDO::ERRMODE_EXCEPTION,
     PDO::ATTR_DEFAULT_FETCH_MODE => PDO::FETCH_ASSOC]
);
define('ADMIN_KEY', 'kunci-tes-lokal-123');