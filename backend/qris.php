<?php
$f = __DIR__ . '/qris.jpeg';
if (!is_file($f)) { http_response_code(404); exit; }
header('Content-Type: image/jpeg');
header('Content-Length: ' . filesize($f));
header('Cache-Control: public, max-age=86400');
readfile($f);