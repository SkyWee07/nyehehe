<?php

ini_set('display_errors', '0');   // error PHP tidak boleh bocor ke layar / merusak JSON
ini_set('log_errors', '1');

const TOKEN_HARI      = 30;       // masa berlaku token
const BAYAR_MENIT     = 5;        // batas waktu bayar QRIS

// ------------------------------------------------------------------
// Koneksi: memakai koneksi.php yang sudah ada (harus menyediakan $pdo)
// ------------------------------------------------------------------
require_once __DIR__ . '/koneksi.php';

header('Content-Type: application/json; charset=utf-8');
header('X-Content-Type-Options: nosniff');

if (!isset($pdo) || !($pdo instanceof PDO)) {
    error_log('[api] koneksi.php tidak menyediakan $pdo');
    http_response_code(500);
    echo json_encode(['success' => false, 'error' => 'Terjadi kesalahan pada server']);
    exit;
}
$pdo->setAttribute(PDO::ATTR_ERRMODE, PDO::ERRMODE_EXCEPTION);
$pdo->setAttribute(PDO::ATTR_DEFAULT_FETCH_MODE, PDO::FETCH_ASSOC);

if (!defined('QRIS_GAMBAR_URL')) { define('QRIS_GAMBAR_URL', 'https://sabrina-juice.atwebpages.com/sabrina-juice/api/qris.php'); }// ------------------------------------------------------------------
// Fungsi respons
// ------------------------------------------------------------------
function kirim($kode, array $body)
{
    http_response_code($kode);
    echo json_encode($body, JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES);
    exit;
}

function sukses($data, $kode = 200)
{
    kirim($kode, ['success' => true, 'data' => $data]);
}

function gagal($kode, $pesan, array $errors = [])
{
    $body = ['success' => false, 'error' => $pesan];
    if ($errors) {
        $body['errors'] = $errors;
    }
    kirim($kode, $body);
}

// Error tak terduga: detail hanya ke log server, klien hanya dapat pesan umum.
set_exception_handler(function (Throwable $e) {
    error_log('[api] ' . $e->getMessage() . ' @ ' . $e->getFile() . ':' . $e->getLine());
    gagal(500, 'Terjadi kesalahan pada server');
});

// QRIS yang lewat batas bayar ditandai expired (dipanggil di setiap request).
function kadaluarsakan_qris(PDO $pdo)
{
    $pdo->exec(
        "UPDATE pesanan SET status_bayar = 'expired'
          WHERE metode_bayar = 'qris' AND status_bayar = 'unpaid'
            AND batas_bayar IS NOT NULL AND batas_bayar < NOW()"
    );
}

function wajib_metode($metode, $diizinkan)
{
    if ($metode !== $diizinkan) {
        header('Allow: ' . $diizinkan);
        gagal(405, 'Metode tidak diizinkan');
    }
}

function input_json()
{
    $b = json_decode(file_get_contents('php://input'), true);
    if (!is_array($b)) {
        gagal(400, 'Body harus berupa JSON yang valid');
    }
    return $b;
}

// ------------------------------------------------------------------
// Pembantu umum
// ------------------------------------------------------------------
function normalisasi_wa($wa, &$error)
{
    $wa = preg_replace('/[\s\-().]/', '', trim((string)$wa));
    if ($wa === '' || $wa === '-') {
        return '-';
    }
    if (!preg_match('/^\+?[0-9]{9,15}$/', $wa)) {
        $error = 'Nomor WhatsApp tidak valid';
        return '-';
    }
    return $wa;
}

function url_gambar($path)
{
    $path = (string)$path;
    if ($path === '') {
        return '';
    }
    if (preg_match('#^https?://#i', $path)) {
        return preg_replace('#^http://#i', 'https://', $path);   // Android memblokir HTTP polos
    }
    $skema = (!empty($_SERVER['HTTPS']) && $_SERVER['HTTPS'] !== 'off') ? 'https' : 'http';
    return 'https://' . $_SERVER['HTTP_HOST'] . '/' . ltrim($path, '/');
}

// Nilai status di database (versi website) -> kode status di PRD.
function peta_status($s)
{
    $k = strtolower(trim((string)$s));
    $peta = [
        'pending' => 'received', 'diterima' => 'received', 'received' => 'received',
        'diproses' => 'processing', 'proses' => 'processing', 'processing' => 'processing',
        'siap' => 'ready_for_pickup', 'siap_diambil' => 'ready_for_pickup',
        'ready_for_pickup' => 'ready_for_pickup',
        'selesai' => 'completed', 'completed' => 'completed',
        'batal' => 'cancelled', 'dibatalkan' => 'cancelled', 'cancelled' => 'cancelled',
    ];
    return isset($peta[$k]) ? $peta[$k] : $k;
}

// ------------------------------------------------------------------
// Autentikasi (token acak; yang disimpan di database hanya hash-nya)
// ------------------------------------------------------------------
function ambil_token()
{
    $h = '';
    if (!empty($_SERVER['HTTP_AUTHORIZATION'])) {
        $h = $_SERVER['HTTP_AUTHORIZATION'];
    } elseif (!empty($_SERVER['REDIRECT_HTTP_AUTHORIZATION'])) {
        $h = $_SERVER['REDIRECT_HTTP_AUTHORIZATION'];
    } elseif (function_exists('apache_request_headers')) {
        foreach (apache_request_headers() as $k => $v) {
            if (strtolower($k) === 'authorization') {
                $h = $v;
            }
        }
    }
    if (preg_match('/^Bearer\s+(\S+)$/i', trim($h), $m)) {
        return $m[1];
    }
    if (!empty($_SERVER['HTTP_X_AUTH_TOKEN'])) {
        return trim($_SERVER['HTTP_X_AUTH_TOKEN']);
    }
    return '';
}

function buat_token(PDO $pdo, $pelangganId)
{
    $token = bin2hex(random_bytes(32));
    $pdo->prepare(
        'INSERT INTO token_akses (pelanggan_id, token_hash, expires_at)
         VALUES (?, ?, DATE_ADD(NOW(), INTERVAL ' . (int)TOKEN_HARI . ' DAY))'
    )->execute([$pelangganId, hash('sha256', $token)]);
    return $token;
}

function pelanggan_login(PDO $pdo)
{
    $token = ambil_token();
    if ($token === '') {
        gagal(401, 'Autentikasi diperlukan');
    }
    $st = $pdo->prepare(
        'SELECT p.id, p.username, p.nama, p.no_whatsapp, t.id AS token_id
           FROM token_akses t
           JOIN pelanggan p ON p.id = t.pelanggan_id
          WHERE t.token_hash = ? AND t.expires_at > NOW()'
    );
    $st->execute([hash('sha256', $token)]);
    $p = $st->fetch();
    if (!$p) {
        gagal(401, 'Sesi tidak valid atau sudah berakhir, silakan login lagi');
    }
    return $p;
}

function format_profil(array $p)
{
    return [
        'id'          => (int)$p['id'],
        'username'    => $p['username'],
        'nama'        => $p['nama'],
        'no_whatsapp' => $p['no_whatsapp'],
    ];
}

// ------------------------------------------------------------------
// AUTH
// ------------------------------------------------------------------
function aksi_register(PDO $pdo)
{
    $b = input_json();
    $errors = [];

    $username = strtolower(trim((string)(isset($b['username']) ? $b['username'] : '')));
    if (!preg_match('/^[a-z0-9_.]{3,30}$/', $username)) {
        $errors['username'] = 'Username 3-30 karakter: huruf, angka, titik, atau garis bawah';
    }

    $password = (string)(isset($b['password']) ? $b['password'] : '');
    if (strlen($password) < 8 || strlen($password) > 72) {
        $errors['password'] = 'Password 8-72 karakter';
    }

    $nama = trim((string)(isset($b['nama']) ? $b['nama'] : ''));
    if ($nama === '') {
        $nama = $username;
    }
    if (strlen($nama) > 100) {
        $errors['nama'] = 'Nama terlalu panjang';
    }

    $errWa = '';
    $wa = normalisasi_wa(isset($b['no_whatsapp']) ? $b['no_whatsapp'] : '', $errWa);
    if ($errWa !== '') {
        $errors['no_whatsapp'] = $errWa;
    }

    if ($errors) {
        gagal(422, 'Data pendaftaran tidak valid', $errors);
    }

    try {
        $pdo->prepare('INSERT INTO pelanggan (username, password_hash, nama, no_whatsapp) VALUES (?, ?, ?, ?)')
            ->execute([$username, password_hash($password, PASSWORD_DEFAULT), $nama, $wa]);
    } catch (PDOException $e) {
        if ($e->getCode() === '23000') {   // pelanggaran UNIQUE
            gagal(409, 'Username sudah dipakai');
        }
        throw $e;
    }

    $id = (int)$pdo->lastInsertId();
    sukses([
        'token'     => buat_token($pdo, $id),
        'pelanggan' => ['id' => $id, 'username' => $username, 'nama' => $nama, 'no_whatsapp' => $wa],
    ], 201);
}

function aksi_login(PDO $pdo)
{
    $b = input_json();
    $username = strtolower(trim((string)(isset($b['username']) ? $b['username'] : '')));
    $password = (string)(isset($b['password']) ? $b['password'] : '');

    $st = $pdo->prepare('SELECT id, username, nama, no_whatsapp, password_hash FROM pelanggan WHERE username = ?');
    $st->execute([$username]);
    $p = $st->fetch();

    if (!$p || !password_verify($password, $p['password_hash'])) {
        usleep(400000);   // memperlambat tebak-tebakan password
        // Pesan sama untuk "username tidak ada" dan "password salah" agar akun tidak bisa ditebak.
        gagal(401, 'Username atau password salah');
    }

    sukses([
        'token'     => buat_token($pdo, (int)$p['id']),
        'pelanggan' => format_profil($p),
    ]);
}

function aksi_logout(PDO $pdo)
{
    $p = pelanggan_login($pdo);
    $pdo->prepare('DELETE FROM token_akses WHERE id = ?')->execute([$p['token_id']]);
    sukses(['pesan' => 'Berhasil keluar']);
}

// ------------------------------------------------------------------
// KATALOG
// ------------------------------------------------------------------
function aksi_kategori(PDO $pdo)
{
    $rows = $pdo->query(
        "SELECT DISTINCT kategori FROM produk WHERE kategori IS NOT NULL AND kategori <> '' ORDER BY kategori"
    )->fetchAll(PDO::FETCH_COLUMN);
    sukses($rows);
}

function aksi_produk(PDO $pdo)
{
    $where = [];
    $param = [];
    if (isset($_GET['kategori']) && $_GET['kategori'] !== '') {
        $where[] = 'kategori = ?';
        $param[] = $_GET['kategori'];
    }
    if (isset($_GET['q']) && trim($_GET['q']) !== '') {
        $where[] = 'nama LIKE ?';
        $param[] = '%' . trim($_GET['q']) . '%';
    }
    $sql = 'SELECT * FROM produk' . ($where ? ' WHERE ' . implode(' AND ', $where) : '') . ' ORDER BY kategori, nama';
    $st = $pdo->prepare($sql);
    $st->execute($param);

    $hasil = [];
    foreach ($st as $r) {
        // Nama kolom gambar belum pasti; dicoba beberapa kemungkinan.
        $gambar = '';
        foreach (['gambar_url', 'gambar', 'foto'] as $kol) {
            if (!empty($r[$kol])) { $gambar = $r[$kol]; break; }
        }
        $hasil[] = [
            'id'         => (int)$r['id'],
            'nama'       => $r['nama'],
            'deskripsi'  => isset($r['deskripsi']) && $r['deskripsi'] !== null ? $r['deskripsi'] : '',
            'harga'      => (int)$r['harga'],
            'kategori'   => isset($r['kategori']) ? $r['kategori'] : '',
            'label'      => !empty($r['label']) ? $r['label'] : null,
            'gambar_url' => url_gambar($gambar),
            'tersedia'   => (int)$r['tersedia'] === 1,
        ];
    }
    sukses($hasil);
}

// ------------------------------------------------------------------
// PESANAN
// ------------------------------------------------------------------
function format_pesanan(array $r)
{
    return [
        'pesanan_id'    => (int)$r['id'],
        'nomor_antrian' => (int)$r['nomor_antrian'],
        'status'        => $r['status_bayar'] === 'expired' ? 'cancelled' : peta_status($r['status']),
        'metode_bayar'  => $r['metode_bayar'],
        'status_bayar'  => $r['status_bayar'],
        'batas_bayar'   => $r['batas_bayar'],
        'sisa_detik' => ($r['batas_bayar'] !== null && $r['status_bayar'] !== 'paid')
                ? (int)$r['sisa_detik'] : null,
        'total_harga'   => (int)$r['total_harga'],
        'catatan'       => $r['catatan'] === null ? '' : $r['catatan'],
        'dibuat_pada'   => $r['created_at'],
    ];
}

// Hanya mengembalikan pesanan milik pelanggan ini; milik orang lain dianggap "tidak ada".
function ambil_pesanan_milik(PDO $pdo, $id, $pelangganId)
{
    $st = $pdo->prepare('SELECT *, GREATEST(0, TIMESTAMPDIFF(SECOND, NOW(), batas_bayar)) AS sisa_detik FROM pesanan WHERE id = ? AND pelanggan_id = ?');
    $st->execute([$id, $pelangganId]);
    return $st->fetch();
}

function detail_lengkap(PDO $pdo, array $pesanan)
{
    $st = $pdo->prepare(
        'SELECT d.produk_id, d.jumlah, d.harga_satuan, p.nama
           FROM detail_pesanan d
           LEFT JOIN produk p ON p.id = d.produk_id
          WHERE d.pesanan_id = ?'
    );
    $st->execute([$pesanan['id']]);
    $items = [];
    foreach ($st as $d) {
        $items[] = [
            'produk_id'    => (int)$d['produk_id'],
            'nama'         => $d['nama'] === null ? '(produk dihapus)' : $d['nama'],
            'jumlah'       => (int)$d['jumlah'],
            'harga_satuan' => (int)$d['harga_satuan'],
            'subtotal'     => (int)$d['jumlah'] * (int)$d['harga_satuan'],
        ];
    }
    $out = format_pesanan($pesanan);
    $out['items'] = $items;
    return $out;
}

function aksi_buat_pesanan(PDO $pdo)
{
    $user = pelanggan_login($pdo);
    $b = input_json();
    $errors = [];

    // Metode pembayaran: hanya dua yang disepakati.
    $metodeBayar = strtolower(trim((string)(isset($b['metode_bayar']) ? $b['metode_bayar'] : 'cash')));
    if (!in_array($metodeBayar, ['cash', 'qris'], true)) {
        $errors['metode_bayar'] = 'Metode pembayaran harus cash atau qris';
    }

    $catatan = trim((string)(isset($b['catatan']) ? $b['catatan'] : ''));
    if (strlen($catatan) > 255) {
        $errors['catatan'] = 'Catatan maksimal 255 karakter';
    }

    // Kunci anti-pesanan-ganda (body atau header Idempotency-Key).
    $idem = isset($b['idempotency_key']) ? (string)$b['idempotency_key'] : '';
    if ($idem === '' && !empty($_SERVER['HTTP_IDEMPOTENCY_KEY'])) {
        $idem = (string)$_SERVER['HTTP_IDEMPOTENCY_KEY'];
    }
    if ($idem !== '' && !preg_match('/^[A-Za-z0-9_-]{8,64}$/', $idem)) {
        $errors['idempotency_key'] = 'Format kunci tidak valid (8-64 karakter huruf/angka/_-)';
    }
    $idemDb = ($idem === '') ? null : $idem;

    // Item: produk_id => jumlah (item kembar digabung).
    $diminta = [];
    $items = isset($b['items']) ? $b['items'] : null;
    if (!is_array($items) || count($items) === 0) {
        $errors['items'] = 'Keranjang kosong';
    } else {
        foreach ($items as $item) {
            $pid = is_array($item) ? filter_var(isset($item['produk_id']) ? $item['produk_id'] : null, FILTER_VALIDATE_INT) : false;
            $jml = is_array($item) ? filter_var(isset($item['jumlah']) ? $item['jumlah'] : null, FILTER_VALIDATE_INT) : false;
            if ($pid === false || $jml === false || $pid < 1 || $jml < 1 || $jml > 99) {
                $errors['items'] = 'Item pesanan tidak valid';
                break;
            }
            $diminta[$pid] = (isset($diminta[$pid]) ? $diminta[$pid] : 0) + $jml;
        }
    }

    if ($errors) {
        gagal(422, 'Data pesanan tidak valid', $errors);
    }

    // Permintaan ulang dengan kunci yang sama -> kembalikan pesanan yang sudah ada.
    if ($idemDb !== null) {
        $st = $pdo->prepare('SELECT id FROM pesanan WHERE pelanggan_id = ? AND idempotency_key = ?');
        $st->execute([$user['id'], $idemDb]);
        $ada = $st->fetchColumn();
        if ($ada) {
            $data = detail_lengkap($pdo, ambil_pesanan_milik($pdo, $ada, $user['id']));
            $data['duplikat'] = true;
            sukses($data, 200);
        }
    }

    // Harga ASLI dari database, bukan dari klien.
    $ids = array_keys($diminta);
    $ph = implode(',', array_fill(0, count($ids), '?'));
    $st = $pdo->prepare("SELECT id, harga, tersedia FROM produk WHERE id IN ($ph)");
    $st->execute($ids);
    $produk = [];
    foreach ($st as $p) {
        $produk[(int)$p['id']] = $p;
    }

    $total = 0;
    foreach ($diminta as $pid => $jml) {
        if (!isset($produk[$pid]) || (int)$produk[$pid]['tersedia'] !== 1) {
            gagal(409, 'Ada produk yang tidak tersedia, muat ulang menu lalu coba lagi');
        }
        $total += (int)$produk[$pid]['harga'] * $jml;
    }

    try {
        $pdo->beginTransaction();

        // Nomor antrean hari ini; FOR UPDATE mencegah dua pesanan mendapat nomor sama.
        $st = $pdo->prepare(
            'SELECT COALESCE(MAX(nomor_antrian), 0) + 1 FROM pesanan WHERE DATE(created_at) = CURDATE() FOR UPDATE'
        );
        $st->execute();
        $nomor = (int)$st->fetchColumn();

        $pdo->prepare(
            "INSERT INTO pesanan
                (pelanggan_id, nama_pelanggan, no_whatsapp, total_harga, nomor_antrian,
                 status, catatan, metode_bayar, status_bayar, idempotency_key, batas_bayar)
             VALUES (?, ?, ?, ?, ?, 'pending', ?, ?, 'unpaid', ?, " .
             ($metodeBayar === 'qris' ? 'DATE_ADD(NOW(), INTERVAL ' . (int)BAYAR_MENIT . ' MINUTE)' : 'NULL') . ")"
        )->execute([
            $user['id'], $user['nama'], $user['no_whatsapp'], $total, $nomor,
            $catatan, $metodeBayar, $idemDb,
        ]);
        $pesananId = (int)$pdo->lastInsertId();

        $stD = $pdo->prepare(
            'INSERT INTO detail_pesanan (pesanan_id, produk_id, jumlah, harga_satuan) VALUES (?, ?, ?, ?)'
        );
        foreach ($diminta as $pid => $jml) {
            $stD->execute([$pesananId, $pid, $jml, (int)$produk[$pid]['harga']]);   // snapshot harga saat pesan
        }

        $pdo->commit();
    } catch (PDOException $e) {
        if ($pdo->inTransaction()) {
            $pdo->rollBack();
        }
        // Dua request dengan kunci sama masuk bersamaan: yang kalah mengambil pesanan yang menang.
        if ($e->getCode() === '23000' && $idemDb !== null) {
            $st = $pdo->prepare('SELECT id FROM pesanan WHERE pelanggan_id = ? AND idempotency_key = ?');
            $st->execute([$user['id'], $idemDb]);
            $ada = $st->fetchColumn();
            if ($ada) {
                $data = detail_lengkap($pdo, ambil_pesanan_milik($pdo, $ada, $user['id']));
                $data['duplikat'] = true;
                sukses($data, 200);
            }
        }
        throw $e;
    }

    sukses(detail_lengkap($pdo, ambil_pesanan_milik($pdo, $pesananId, $user['id'])), 201);
}

function aksi_riwayat(PDO $pdo)
{
    $user = pelanggan_login($pdo);
    $halaman = max(1, (int)(isset($_GET['halaman']) ? $_GET['halaman'] : 1));
    $per = (int)(isset($_GET['per_halaman']) ? $_GET['per_halaman'] : 20);
    $per = min(50, max(1, $per));
    $offset = ($halaman - 1) * $per;

    $st = $pdo->prepare('SELECT COUNT(*) FROM pesanan WHERE pelanggan_id = ?');
    $st->execute([$user['id']]);
    $total = (int)$st->fetchColumn();

    // LIMIT/OFFSET sudah dipastikan integer di atas.
    $st = $pdo->prepare("SELECT *, GREATEST(0, TIMESTAMPDIFF(SECOND, NOW(), batas_bayar)) AS sisa_detik FROM pesanan WHERE pelanggan_id = ? ORDER BY id DESC LIMIT $per OFFSET $offset");
    $st->execute([$user['id']]);
    $daftar = [];
    foreach ($st as $r) {
        $daftar[] = format_pesanan($r);
    }

    sukses([
        'pesanan'     => $daftar,
        'halaman'     => $halaman,
        'per_halaman' => $per,
        'total'       => $total,
    ]);
}

function aksi_detail_pesanan(PDO $pdo, $id)
{
    $user = pelanggan_login($pdo);
    $r = ambil_pesanan_milik($pdo, $id, $user['id']);
    if (!$r) {
        gagal(404, 'Pesanan tidak ditemukan');
    }
    sukses(detail_lengkap($pdo, $r));
}

function aksi_pembayaran(PDO $pdo, $id)
{
    $user = pelanggan_login($pdo);
    $r = ambil_pesanan_milik($pdo, $id, $user['id']);
    if (!$r) {
        gagal(404, 'Pesanan tidak ditemukan');
    }
    $data = [
        'pesanan_id'   => (int)$r['id'],
        'metode_bayar' => $r['metode_bayar'],
        'status_bayar' => $r['status_bayar'],
        'total_harga'  => (int)$r['total_harga'],
        'batas_bayar'  => $r['batas_bayar'],
        'sisa_detik' => ($r['batas_bayar'] !== null && $r['status_bayar'] !== 'paid')
                ? (int)$r['sisa_detik'] : null,
    ];
    if ($r['metode_bayar'] === 'qris') {
        if ($r['status_bayar'] === 'expired') {
            $data['petunjuk'] = 'Waktu pembayaran habis. Silakan buat pesanan baru.';
        } elseif ($r['status_bayar'] === 'paid') {
            $data['petunjuk'] = 'Pembayaran sudah diterima.';
        } else {
            $data['qris_gambar_url'] = QRIS_GAMBAR_URL;
            $data['petunjuk'] = 'Scan QRIS sebelum waktu habis, lalu tunjukkan bukti ke kasir; status berubah setelah kasir memverifikasi.';
        }
    } else {
        $data['petunjuk'] = 'Bayar tunai ke kasir saat mengambil pesanan.';
    }
    sukses($data);
}

// KASIR: tandai lunas. Dilindungi kunci rahasia (bukan token pelanggan).
function aksi_admin_lunas(PDO $pdo, $id)
{
    $kunci = isset($_SERVER['HTTP_X_ADMIN_KEY']) ? (string)$_SERVER['HTTP_X_ADMIN_KEY'] : '';
    if (ADMIN_KEY === '' || !hash_equals(ADMIN_KEY, $kunci)) {
        gagal(403, 'Akses ditolak');
    }
    // Atomik: hanya berhasil jika masih unpaid dan belum lewat batas waktu.
    $st = $pdo->prepare(
        "UPDATE pesanan SET status_bayar = 'paid'
          WHERE id = ? AND status_bayar = 'unpaid'
            AND (batas_bayar IS NULL OR batas_bayar >= NOW())"
    );
    $st->execute([$id]);
    if ($st->rowCount() === 1) {
        sukses(['pesanan_id' => $id, 'status_bayar' => 'paid']);
    }
    $st = $pdo->prepare('SELECT status_bayar FROM pesanan WHERE id = ?');
    $st->execute([$id]);
    $sb = $st->fetchColumn();
    if ($sb === false) {
        gagal(404, 'Pesanan tidak ditemukan');
    }
    if ($sb === 'paid') {
        sukses(['pesanan_id' => $id, 'status_bayar' => 'paid', 'catatan' => 'Sudah lunas sebelumnya']);
    }
    gagal(409, 'Waktu pembayaran sudah habis, pesanan kedaluwarsa');
}

// ------------------------------------------------------------------
// ROUTER
// ------------------------------------------------------------------
kadaluarsakan_qris($pdo);

$metode = $_SERVER['REQUEST_METHOD'];
$path = isset($_SERVER['PATH_INFO']) ? $_SERVER['PATH_INFO'] : (isset($_GET['r']) ? $_GET['r'] : '');
$path = '/' . trim($path, '/');

if ($path === '/') {
    sukses(['nama' => 'Sabrina Juice Mobile API', 'versi' => '1']);
}
if ($path === '/auth/register') { wajib_metode($metode, 'POST'); aksi_register($pdo); }
if ($path === '/auth/login')    { wajib_metode($metode, 'POST'); aksi_login($pdo); }
if ($path === '/auth/logout')   { wajib_metode($metode, 'POST'); aksi_logout($pdo); }
if ($path === '/me')            { wajib_metode($metode, 'GET');  sukses(format_profil(pelanggan_login($pdo))); }
if ($path === '/categories')    { wajib_metode($metode, 'GET');  aksi_kategori($pdo); }
if ($path === '/products')      { wajib_metode($metode, 'GET');  aksi_produk($pdo); }
if ($path === '/orders') {
    if ($metode === 'POST') { aksi_buat_pesanan($pdo); }
    wajib_metode($metode, 'GET');
    aksi_riwayat($pdo);
}
if (preg_match('#^/orders/(\d+)$#', $path, $m))         { wajib_metode($metode, 'GET'); aksi_detail_pesanan($pdo, (int)$m[1]); }
if (preg_match('#^/orders/(\d+)/payment$#', $path, $m)) { wajib_metode($metode, 'GET'); aksi_pembayaran($pdo, (int)$m[1]); }
if (preg_match('#^/admin/orders/(\d+)/paid$#', $path, $m)) { wajib_metode($metode, 'POST'); aksi_admin_lunas($pdo, (int)$m[1]); }

gagal(404, 'Rute tidak ditemukan');