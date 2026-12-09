<?php
header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Methods: POST, OPTIONS");
header("Access-Control-Allow-Headers: Content-Type");
header("Content-Type: application/json; charset=utf-8");

if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    http_response_code(200); exit();
}

require_once 'koneksi.php';

// Fungsi bantu: hentikan dengan respons error yang seragam.
function tolak($kode, $pesan, $errors = []) {
    http_response_code($kode);
    $out = ['success' => false, 'error' => $pesan];
    if ($errors) { $out['errors'] = $errors; }
    echo json_encode($out);
    exit();
}

$body = json_decode(file_get_contents('php://input'), true);
if (!is_array($body)) {
    tolak(400, 'Data tidak lengkap');
}

// ---------- Validasi input (belum menyentuh database) ----------
$errors = [];

$nama = trim((string)($body['nama_pelanggan'] ?? ''));
if ($nama === '') {
    $errors['nama_pelanggan'] = 'Nama wajib diisi';
}

$wa = trim((string)($body['no_whatsapp'] ?? ''));
$wa = preg_replace('/[\s\-().]/', '', $wa); // hapus spasi, tanda hubung, kurung, titik
if ($wa !== '' && $wa !== '-' && !preg_match('/^\+?[0-9]{9,15}$/', $wa)) {
    $errors['no_whatsapp'] = 'Nomor WhatsApp tidak valid';
}
if ($wa === '') { $wa = '-'; }

$catatan = trim((string)($body['catatan'] ?? ''));

// Kumpulkan item: produk_id => jumlah (item kembar digabung)
$diminta = [];
$items = $body['items'] ?? null;
if (!is_array($items) || count($items) === 0) {
    $errors['items'] = 'Keranjang kosong';
} else {
    foreach ($items as $item) {
        $pid = is_array($item) ? filter_var($item['produk_id'] ?? null, FILTER_VALIDATE_INT) : false;
        $jml = is_array($item) ? filter_var($item['jumlah'] ?? null, FILTER_VALIDATE_INT) : false;
        if ($pid === false || $jml === false || $pid < 1 || $jml < 1 || $jml > 99) {
            $errors['items'] = 'Item pesanan tidak valid';
            break;
        }
        $diminta[$pid] = ($diminta[$pid] ?? 0) + $jml;
    }
}

if ($errors) {
    tolak(422, 'Data pesanan tidak valid', $errors);
}

try {
    // ---------- Ambil harga ASLI dari database ----------
    $ids = array_keys($diminta);
    $placeholder = implode(',', array_fill(0, count($ids), '?'));
    $stmtProduk = $pdo->prepare("SELECT id, nama, harga, tersedia FROM produk WHERE id IN ($placeholder)");
    $stmtProduk->execute($ids);

    $produk = [];
    foreach ($stmtProduk as $p) {
        $produk[(int)$p['id']] = $p;
    }

    $total = 0;
    foreach ($diminta as $pid => $jml) {
        if (!isset($produk[$pid]) || (int)$produk[$pid]['tersedia'] !== 1) {
            tolak(409, 'Ada produk yang tidak tersedia, muat ulang menu lalu coba lagi');
        }
        $total += (int)$produk[$pid]['harga'] * $jml;
    }

    // ---------- Simpan dalam satu transaksi ----------
    $pdo->beginTransaction();

    // Nomor antrean hari ini; FOR UPDATE mencegah dua pesanan mendapat nomor sama.
    $stmtAntrian = $pdo->prepare("
        SELECT COALESCE(MAX(nomor_antrian), 0) + 1
        FROM pesanan
        WHERE DATE(created_at) = CURDATE()
        FOR UPDATE
    ");
    $stmtAntrian->execute();
    $nomorAntrian = (int)$stmtAntrian->fetchColumn();

    $stmt = $pdo->prepare("
        INSERT INTO pesanan (nama_pelanggan, no_whatsapp, total_harga, nomor_antrian, status, catatan)
        VALUES (?, ?, ?, ?, 'pending', ?)
    ");
    $stmt->execute([$nama, $wa, $total, $nomorAntrian, $catatan]);
    $pesananId = $pdo->lastInsertId();

    $stmtDetail = $pdo->prepare("
        INSERT INTO detail_pesanan (pesanan_id, produk_id, jumlah, harga_satuan)
        VALUES (?, ?, ?, ?)
    ");
    foreach ($diminta as $pid => $jml) {
        // harga_satuan dari database, BUKAN dari klien
        $stmtDetail->execute([$pesananId, $pid, $jml, (int)$produk[$pid]['harga']]);
    }

    $pdo->commit();

    echo json_encode([
        'success'       => true,
        'pesanan_id'    => (int)$pesananId,
        'nomor_antrian' => $nomorAntrian,
        'total_harga'   => $total
    ]);

} catch (PDOException $e) {
    if ($pdo->inTransaction()) {
        $pdo->rollBack();
    }
    error_log('[pesanan] ' . $e->getMessage());
    tolak(500, 'Terjadi kesalahan pada server');
}
?>