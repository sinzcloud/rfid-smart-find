INSERT INTO station (station_id, label, x, y)
VALUES
  ('001', '入口基站', 160, 220),
  ('002', '仓库基站', 420, 180),
  ('003', '试验区', 320, 70)
ON DUPLICATE KEY UPDATE
  label = VALUES(label),
  x = VALUES(x),
  y = VALUES(y);

INSERT INTO rfid_tag (epc, station_fk)
VALUES
  ('E2000017221101441890A001', (SELECT id FROM station WHERE station_id = '001')),
  ('E2000017221101441890A002', (SELECT id FROM station WHERE station_id = '001')),
  ('E2000017221101441890A003', (SELECT id FROM station WHERE station_id = '001')),
  ('E2000017221101441890B001', (SELECT id FROM station WHERE station_id = '002')),
  ('E2000017221101441890B002', (SELECT id FROM station WHERE station_id = '002')),
  ('E2000017221101441890B003', (SELECT id FROM station WHERE station_id = '002')),
  ('E2000017221101441890C001', (SELECT id FROM station WHERE station_id = '003')),
  ('E2000017221101441890C002', (SELECT id FROM station WHERE station_id = '003')),
  ('E2000017221101441890C003', (SELECT id FROM station WHERE station_id = '003'))
ON DUPLICATE KEY UPDATE
  station_fk = VALUES(station_fk);

INSERT INTO product (product_code)
VALUES
  ('SKU-1001'),
  ('SKU-1002'),
  ('SKU-1003'),
  ('SKU-2001'),
  ('SKU-2002'),
  ('SKU-2003'),
  ('SKU-3001'),
  ('SKU-3002'),
  ('SKU-3003')
ON DUPLICATE KEY UPDATE
  product_code = VALUES(product_code);

INSERT INTO product_binding (product_fk, tag_fk, station_fk, updated_at)
VALUES
  (
    (SELECT id FROM product WHERE product_code = 'SKU-1001'),
    (SELECT id FROM rfid_tag WHERE epc = 'E2000017221101441890A001'),
    (SELECT id FROM station WHERE station_id = '001'),
    UNIX_TIMESTAMP(CURRENT_TIMESTAMP(3)) * 1000
  ),
  (
    (SELECT id FROM product WHERE product_code = 'SKU-1002'),
    (SELECT id FROM rfid_tag WHERE epc = 'E2000017221101441890A002'),
    (SELECT id FROM station WHERE station_id = '001'),
    UNIX_TIMESTAMP(CURRENT_TIMESTAMP(3)) * 1000
  ),
  (
    (SELECT id FROM product WHERE product_code = 'SKU-1003'),
    (SELECT id FROM rfid_tag WHERE epc = 'E2000017221101441890A003'),
    (SELECT id FROM station WHERE station_id = '001'),
    UNIX_TIMESTAMP(CURRENT_TIMESTAMP(3)) * 1000
  ),
  (
    (SELECT id FROM product WHERE product_code = 'SKU-2001'),
    (SELECT id FROM rfid_tag WHERE epc = 'E2000017221101441890B001'),
    (SELECT id FROM station WHERE station_id = '002'),
    UNIX_TIMESTAMP(CURRENT_TIMESTAMP(3)) * 1000
  ),
  (
    (SELECT id FROM product WHERE product_code = 'SKU-2002'),
    (SELECT id FROM rfid_tag WHERE epc = 'E2000017221101441890B002'),
    (SELECT id FROM station WHERE station_id = '002'),
    UNIX_TIMESTAMP(CURRENT_TIMESTAMP(3)) * 1000
  ),
  (
    (SELECT id FROM product WHERE product_code = 'SKU-2003'),
    (SELECT id FROM rfid_tag WHERE epc = 'E2000017221101441890B003'),
    (SELECT id FROM station WHERE station_id = '002'),
    UNIX_TIMESTAMP(CURRENT_TIMESTAMP(3)) * 1000
  ),
  (
    (SELECT id FROM product WHERE product_code = 'SKU-3001'),
    (SELECT id FROM rfid_tag WHERE epc = 'E2000017221101441890C001'),
    (SELECT id FROM station WHERE station_id = '003'),
    UNIX_TIMESTAMP(CURRENT_TIMESTAMP(3)) * 1000
  ),
  (
    (SELECT id FROM product WHERE product_code = 'SKU-3002'),
    (SELECT id FROM rfid_tag WHERE epc = 'E2000017221101441890C002'),
    (SELECT id FROM station WHERE station_id = '003'),
    UNIX_TIMESTAMP(CURRENT_TIMESTAMP(3)) * 1000
  ),
  (
    (SELECT id FROM product WHERE product_code = 'SKU-3003'),
    (SELECT id FROM rfid_tag WHERE epc = 'E2000017221101441890C003'),
    (SELECT id FROM station WHERE station_id = '003'),
    UNIX_TIMESTAMP(CURRENT_TIMESTAMP(3)) * 1000
  )
ON DUPLICATE KEY UPDATE
  tag_fk = VALUES(tag_fk),
  station_fk = VALUES(station_fk),
  updated_at = VALUES(updated_at);
