<?php
header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Methods: GET, OPTIONS");
header("Access-Control-Allow-Headers: Content-Type");
header("Content-Type: application/json; charset=utf-8");

if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    http_response_code(200); exit();
}

require_once 'koneksi.php';

try {
    $stmt = $pdo->query("SELECT * FROM produk WHERE tersedia = 1 ORDER BY kategori, nama");
    $produk = $stmt->fetchAll();
    echo json_encode(['success' => true, 'data' => $produk]);
} catch (PDOException $e) {
    error_log('[produk] ' . $e->getMessage());
    http_response_code(500);
    echo json_encode(['success' => false, 'error' => 'Terjadi kesalahan pada server']);
}