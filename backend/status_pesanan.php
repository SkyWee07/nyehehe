<?php
require_once __DIR__ . '/koneksi.php';

header('Content-Type: application/json; charset=utf-8');
header('Access-Control-Allow-Origin: https://sabrina-juice.vercel.app');
header('Access-Control-Allow-Credentials: true');

// Format error seragam. 'status' dan 'message' dipertahankan untuk website;
// aplikasi Android membaca 'success' dan 'error'.
function tolak($kode, $pesan) {
    http_response_code($kode);
    echo json_encode([
        'success' => false,
        'error'   => $pesan,
        'status'  => 'error',
        'message' => $pesan,
    ]);
    exit;
}

$id = isset($_GET['id']) ? (int)$_GET['id'] : 0;
if ($id < 1) {
    tolak(400, 'ID tidak valid');
}

try {
    $stmt = $pdo->prepare("SELECT id, nomor_antrian, status FROM pesanan WHERE id = ?");
    $stmt->execute([$id]);
    $row = $stmt->fetch(PDO::FETCH_ASSOC);

    if (!$row) {
        tolak(404, 'Pesanan tidak ditemukan');
    }

    echo json_encode([
        'success'       => true,
        'status'        => $row['status'],
        'pesanan_id'    => (int)$row['id'],
        'nomor_antrian' => (int)$row['nomor_antrian'],
    ]);
} catch (PDOException $e) {
    error_log('[status_pesanan] ' . $e->getMessage());
    tolak(500, 'Terjadi kesalahan pada server');
}