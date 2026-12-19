-- ReLoop Market (Material-Mitra) - representative sample data
-- All demo accounts use password: Demo@1234
-- This script is safe to run again: it removes old @reloop.local demo data
-- and inserts a fresh, consistent dataset. Original non-demo rows are kept.
--
-- Demo logins:
--   supplier@reloop.local  (SUPPLIER)
--   ravi@reloop.local      (SUPPLIER)
--   ananya@reloop.local    (SUPPLIER)
--   imran@reloop.local     (SUPPLIER)
--   buyer@reloop.local     (BUYER)
--   priya@reloop.local     (BUYER)
--   kiran@reloop.local     (BUYER)
--   verifier@reloop.local  (VERIFIER)

-- ---------- Remove previous demo data ----------

DELETE FROM handover_proofs
WHERE exchange_id IN (
    SELECT id FROM exchanges
    WHERE supplier_id IN (SELECT id FROM users WHERE email LIKE '%@reloop.local')
       OR buyer_id IN (SELECT id FROM users WHERE email LIKE '%@reloop.local')
);

DELETE FROM exchanges
WHERE supplier_id IN (SELECT id FROM users WHERE email LIKE '%@reloop.local')
   OR buyer_id IN (SELECT id FROM users WHERE email LIKE '%@reloop.local');

DELETE FROM request_events
WHERE actor_id IN (SELECT id FROM users WHERE email LIKE '%@reloop.local')
   OR request_id IN (
       SELECT id FROM exchange_requests
       WHERE buyer_id IN (SELECT id FROM users WHERE email LIKE '%@reloop.local')
          OR listing_id IN (
              SELECT id FROM materials
              WHERE user_id IN (SELECT id FROM users WHERE email LIKE '%@reloop.local')
          )
   );

DELETE FROM exchange_requests
WHERE buyer_id IN (SELECT id FROM users WHERE email LIKE '%@reloop.local')
   OR listing_id IN (
       SELECT id FROM materials
       WHERE user_id IN (SELECT id FROM users WHERE email LIKE '%@reloop.local')
   );

DELETE FROM listing_flags
WHERE reporter_id IN (SELECT id FROM users WHERE email LIKE '%@reloop.local')
   OR listing_id IN (
       SELECT id FROM materials
       WHERE user_id IN (SELECT id FROM users WHERE email LIKE '%@reloop.local')
   );

DELETE FROM notifications
WHERE user_id IN (SELECT id FROM users WHERE email LIKE '%@reloop.local');

DELETE FROM business_profiles
WHERE user_id IN (SELECT id FROM users WHERE email LIKE '%@reloop.local');

DELETE FROM materials
WHERE user_id IN (SELECT id FROM users WHERE email LIKE '%@reloop.local');

DELETE FROM users WHERE email LIKE '%@reloop.local';

-- ---------- Users ----------

SET @now = NOW(6);
SET @pw = '$2a$10$1m2FONx/WfFTzBnm/OmdQuTuwDbix0u/JEc0OswV6FTmMCM9WBrzm';

INSERT INTO users (name, email, password, role, created_at) VALUES
('Demo Supplier', 'supplier@reloop.local', @pw, 'SUPPLIER', DATE_SUB(@now, INTERVAL 60 DAY)),
('Ravi Kumar', 'ravi@reloop.local', @pw, 'SUPPLIER', DATE_SUB(@now, INTERVAL 58 DAY)),
('Ananya Rao', 'ananya@reloop.local', @pw, 'SUPPLIER', DATE_SUB(@now, INTERVAL 55 DAY)),
('Imran Shaikh', 'imran@reloop.local', @pw, 'SUPPLIER', DATE_SUB(@now, INTERVAL 52 DAY)),
('Demo Buyer', 'buyer@reloop.local', @pw, 'BUYER', DATE_SUB(@now, INTERVAL 57 DAY)),
('Priya Nair', 'priya@reloop.local', @pw, 'BUYER', DATE_SUB(@now, INTERVAL 54 DAY)),
('Kiran Das', 'kiran@reloop.local', @pw, 'BUYER', DATE_SUB(@now, INTERVAL 50 DAY)),
('Demo Verifier', 'verifier@reloop.local', @pw, 'VERIFIER', DATE_SUB(@now, INTERVAL 45 DAY));

SET @s1 = (SELECT id FROM users WHERE email = 'supplier@reloop.local');
SET @s2 = (SELECT id FROM users WHERE email = 'ravi@reloop.local');
SET @s3 = (SELECT id FROM users WHERE email = 'ananya@reloop.local');
SET @s4 = (SELECT id FROM users WHERE email = 'imran@reloop.local');
SET @b1 = (SELECT id FROM users WHERE email = 'buyer@reloop.local');
SET @b2 = (SELECT id FROM users WHERE email = 'priya@reloop.local');
SET @b3 = (SELECT id FROM users WHERE email = 'kiran@reloop.local');
SET @v1 = (SELECT id FROM users WHERE email = 'verifier@reloop.local');

-- ---------- Business profiles ----------

INSERT INTO business_profiles
    (user_id, organization_name, business_type, service_area, contact_phone, verification_status, created_at, updated_at)
VALUES
(@s1, 'Green Works Pvt Ltd', 'Small manufacturer', 'Vijayawada', '+91 98480 11001', 'VERIFIED', DATE_SUB(@now, INTERVAL 59 DAY), DATE_SUB(@now, INTERVAL 30 DAY)),
(@s2, 'Ravi Wood Works', 'Furniture workshop', 'Auto Nagar, Vijayawada', '+91 98480 11002', 'VERIFIED', DATE_SUB(@now, INTERVAL 57 DAY), DATE_SUB(@now, INTERVAL 25 DAY)),
(@s3, 'EcoWeave Textiles', 'Textile reprocessing', 'Bhavanipuram, Vijayawada', '+91 98480 11003', 'VERIFIED', DATE_SUB(@now, INTERVAL 54 DAY), DATE_SUB(@now, INTERVAL 22 DAY)),
(@s4, 'Imran Auto Reuse', 'Repair business', 'Benz Circle, Vijayawada', '+91 98480 11004', 'PENDING', DATE_SUB(@now, INTERVAL 51 DAY), DATE_SUB(@now, INTERVAL 18 DAY)),
(@b1, 'Demo Repairs', 'Repair shop', 'Vijayawada', '+91 98480 11005', 'VERIFIED', DATE_SUB(@now, INTERVAL 56 DAY), DATE_SUB(@now, INTERVAL 28 DAY)),
(@b2, 'Priya Repair Cafe', 'Community repair group', 'Governorpet, Vijayawada', '+91 98480 11006', 'VERIFIED', DATE_SUB(@now, INTERVAL 53 DAY), DATE_SUB(@now, INTERVAL 20 DAY)),
(@b3, 'Event Makers', 'Event organiser', 'MG Road, Vijayawada', '+91 98480 11007', 'PENDING', DATE_SUB(@now, INTERVAL 49 DAY), DATE_SUB(@now, INTERVAL 15 DAY)),
(@v1, 'ReLoop Network', 'Verification team', 'Andhra Pradesh', '+91 98480 11008', 'VERIFIED', DATE_SUB(@now, INTERVAL 44 DAY), DATE_SUB(@now, INTERVAL 10 DAY));

-- ---------- Material listings ----------

INSERT INTO materials
    (name, description, category, type, price, quantity, available_quantity, reserved_quantity,
     unit, material_condition, composition, dimensions, pickup_window, location, status,
     user_id, created_at, updated_at)
VALUES
('Clean Cardboard Offcuts', 'Dry, flattened cardboard sheets from packaging.', 'PACKAGING', 'DONATE', 0, 60, 48, 12,
 'kg', 'GOOD', 'Corrugated cardboard', '60cm x 40cm sheets', 'Mon-Sat 9:00-18:00', 'Auto Nagar', 'ACTIVE',
 @s1, DATE_SUB(@now, INTERVAL 35 DAY), DATE_SUB(@now, INTERVAL 2 DAY)),
('Timber Offcuts', 'Kiln-dried pine offcuts from furniture work.', 'WOOD', 'SELL', 18, 40, 34, 6,
 'kg', 'GOOD', 'Pine wood', '20cm - 80cm lengths', 'Weekdays 10:00-17:00', 'Auto Nagar', 'ACTIVE',
 @s1, DATE_SUB(@now, INTERVAL 28 DAY), DATE_SUB(@now, INTERVAL 1 DAY)),
('Used Display Shelving', 'Powder-coated steel retail shelving units, minor scratches.', 'FIXTURES', 'SELL', 850, 6, 6, 0,
 'units', 'FAIR', 'Steel', '100cm x 40cm x 180cm', 'Weekends 10:00-16:00', 'City Centre', 'ACTIVE',
 @s1, DATE_SUB(@now, INTERVAL 22 DAY), DATE_SUB(@now, INTERVAL 22 DAY)),
('Sawdust Bags', 'Clean sawdust collected in 10 kg bags.', 'WOOD', 'DONATE', 0, 30, 30, 0,
 'kg', 'GOOD', 'Sawdust', '10kg bags', 'Weekdays 9:00-17:00', 'Auto Nagar', 'ACTIVE',
 @s1, DATE_SUB(@now, INTERVAL 18 DAY), DATE_SUB(@now, INTERVAL 18 DAY)),
('Office Paper Scrap', 'Shredded mixed office paper for packaging and craft.', 'PAPER', 'DONATE', 0, 25, 25, 0,
 'kg', 'GOOD', 'Mixed office paper', 'A4 shredded', 'Weekdays 10:00-17:00', 'Auto Nagar', 'ACTIVE',
 @s1, DATE_SUB(@now, INTERVAL 15 DAY), DATE_SUB(@now, INTERVAL 15 DAY)),
('Wooden Pallets (Grade B)', 'Sturdy hardwood pallets, grade B with small repairs.', 'WOOD', 'SELL', 220, 25, 25, 0,
 'pieces', 'FAIR', 'Hardwood', '120cm x 100cm', 'Mon-Sat 9:00-18:00', 'Auto Nagar', 'ACTIVE',
 @s2, DATE_SUB(@now, INTERVAL 26 DAY), DATE_SUB(@now, INTERVAL 26 DAY)),
('Sawmill Wood Shavings', 'Softwood shavings from a planning machine.', 'WOOD', 'DONATE', 0, 50, 50, 0,
 'kg', 'GOOD', 'Softwood shavings', 'Bulk bags', 'Mon-Fri 8:00-16:00', 'Auto Nagar', 'ACTIVE',
 @s2, DATE_SUB(@now, INTERVAL 20 DAY), DATE_SUB(@now, INTERVAL 20 DAY)),
('Plywood Cut-offs', 'Plywood cut-offs from a carpentry workshop.', 'WOOD', 'SELL', 30, 45, 45, 0,
 'kg', 'GOOD', 'Plywood', '15cm - 50cm', 'Tue-Sat 10:00-17:00', 'Auto Nagar', 'ACTIVE',
 @s2, DATE_SUB(@now, INTERVAL 12 DAY), DATE_SUB(@now, INTERVAL 12 DAY)),
('Cotton Fabric Rolls', 'Unused cotton fabric rolls in natural white.', 'TEXTILE', 'SELL', 150, 35, 30, 5,
 'rolls', 'NEW', '100% cotton', '1.5m x 20m', 'Tue-Sat 10:00-16:00', 'Bhavanipuram', 'ACTIVE',
 @s3, DATE_SUB(@now, INTERVAL 24 DAY), DATE_SUB(@now, INTERVAL 2 DAY)),
('Denim Offcuts', 'Denim offcuts from garment trimming.', 'TEXTILE', 'DONATE', 0, 20, 20, 0,
 'kg', 'GOOD', 'Denim', 'Mixed sizes', 'Wed-Sat 11:00-17:00', 'Bhavanipuram', 'ACTIVE',
 @s3, DATE_SUB(@now, INTERVAL 19 DAY), DATE_SUB(@now, INTERVAL 19 DAY)),
('HDPE Plastic Granules', 'Recycled HDPE pellets, clean and dry.', 'PLASTIC', 'SELL', 65, 120, 120, 0,
 'kg', 'RECYCLED', 'HDPE', 'Pellets', 'Mon-Fri 9:00-17:00', 'Gollapudi', 'ACTIVE',
 @s3, DATE_SUB(@now, INTERVAL 14 DAY), DATE_SUB(@now, INTERVAL 14 DAY)),
('Used Garment Racks', 'Steel garment display racks in working condition.', 'FIXTURES', 'SELL', 1200, 8, 8, 0,
 'units', 'FAIR', 'Steel', '150cm x 60cm x 170cm', 'Weekdays 10:00-17:00', 'Bhavanipuram', 'ACTIVE',
 @s3, DATE_SUB(@now, INTERVAL 10 DAY), DATE_SUB(@now, INTERVAL 10 DAY)),
('Steel Scrap Offcuts', 'Mild steel offcuts from fabrication work.', 'METAL', 'SELL', 42, 80, 70, 10,
 'kg', 'GOOD', 'Mild steel', 'Mixed lengths', 'Weekdays 9:00-18:00', 'Benz Circle', 'ACTIVE',
 @s4, DATE_SUB(@now, INTERVAL 16 DAY), DATE_SUB(@now, INTERVAL 1 DAY)),
('Used Car Tyres', 'Used car tyres with legal tread depth.', 'OTHER', 'SELL', 350, 16, 16, 0,
 'pieces', 'FAIR', 'Rubber', '155/70 R13', 'Mon-Sat 9:00-19:00', 'Benz Circle', 'ACTIVE',
 @s4, DATE_SUB(@now, INTERVAL 11 DAY), DATE_SUB(@now, INTERVAL 11 DAY)),
('Clear Glass Jars', 'Clean clear glass jars with lids.', 'GLASS', 'DONATE', 0, 150, 150, 0,
 'pieces', 'GOOD', 'Clear glass', '300ml - 500ml', 'Mon-Sat 10:00-18:00', 'Benz Circle', 'ACTIVE',
 @s4, DATE_SUB(@now, INTERVAL 9 DAY), DATE_SUB(@now, INTERVAL 9 DAY)),
('Display Shelving Units', 'Powder-coated steel shelving units used for retail display.', 'FIXTURES', 'SELL', 850, 6, 6, 0,
 'units', 'FAIR', 'Powder-coated steel', '100cm x 40cm x 180cm', 'Weekends 10:00-16:00', 'City Centre', 'FLAGGED',
 @s4, DATE_SUB(@now, INTERVAL 7 DAY), DATE_SUB(@now, INTERVAL 1 DAY));

SET @l1 = (SELECT id FROM materials WHERE name = 'Clean Cardboard Offcuts' AND user_id = @s1 ORDER BY id DESC LIMIT 1);
SET @l2 = (SELECT id FROM materials WHERE name = 'Timber Offcuts' AND user_id = @s1 ORDER BY id DESC LIMIT 1);
SET @l4 = (SELECT id FROM materials WHERE name = 'Sawdust Bags' AND user_id = @s1 ORDER BY id DESC LIMIT 1);
SET @l6 = (SELECT id FROM materials WHERE name = 'Wooden Pallets (Grade B)' AND user_id = @s2 ORDER BY id DESC LIMIT 1);
SET @l9 = (SELECT id FROM materials WHERE name = 'Cotton Fabric Rolls' AND user_id = @s3 ORDER BY id DESC LIMIT 1);
SET @l10 = (SELECT id FROM materials WHERE name = 'Denim Offcuts' AND user_id = @s3 ORDER BY id DESC LIMIT 1);
SET @l11 = (SELECT id FROM materials WHERE name = 'HDPE Plastic Granules' AND user_id = @s3 ORDER BY id DESC LIMIT 1);
SET @l13 = (SELECT id FROM materials WHERE name = 'Steel Scrap Offcuts' AND user_id = @s4 ORDER BY id DESC LIMIT 1);
SET @l14 = (SELECT id FROM materials WHERE name = 'Used Car Tyres' AND user_id = @s4 ORDER BY id DESC LIMIT 1);
SET @l15 = (SELECT id FROM materials WHERE name = 'Clear Glass Jars' AND user_id = @s4 ORDER BY id DESC LIMIT 1);
SET @l16 = (SELECT id FROM materials WHERE name = 'Display Shelving Units' AND user_id = @s4 ORDER BY id DESC LIMIT 1);

-- ---------- Exchange requests ----------

-- R1: completed and verified exchange (cardboard, 12 kg)
INSERT INTO exchange_requests
    (listing_id, buyer_id, requested_qty, proposed_terms, status, created_at, updated_at)
VALUES (@l1, @b3, 12, 'Can collect Thursday morning', 'ACCEPTED',
        DATE_SUB(@now, INTERVAL 5 DAY), DATE_SUB(@now, INTERVAL 4 DAY));
SET @r1 = LAST_INSERT_ID();

-- R2: completed by both parties, not verifier-reviewed (timber, 6 kg)
INSERT INTO exchange_requests
    (listing_id, buyer_id, requested_qty, proposed_terms, status, created_at, updated_at)
VALUES (@l2, @b2, 6, 'Pickup Friday afternoon', 'ACCEPTED',
        DATE_SUB(@now, INTERVAL 3 DAY), DATE_SUB(@now, INTERVAL 3 DAY));
SET @r2 = LAST_INSERT_ID();

-- R3: counter offer accepted, pickup scheduled (cotton rolls, 5 rolls)
INSERT INTO exchange_requests
    (listing_id, buyer_id, requested_qty, proposed_terms, status, counter_qty, counter_terms, supplier_note, created_at, updated_at)
VALUES (@l9, @b3, 8, 'Need natural white rolls', 'ACCEPTED', 5,
        'Can supply 5 rolls this week', 'Limited stock this week',
        DATE_SUB(@now, INTERVAL 3 DAY), DATE_SUB(@now, INTERVAL 2 DAY));
SET @r3 = LAST_INSERT_ID();

-- R4: handover mismatch, disputed (steel scrap, supplier 10 kg, buyer 8 kg)
INSERT INTO exchange_requests
    (listing_id, buyer_id, requested_qty, proposed_terms, status, created_at, updated_at)
VALUES (@l13, @b2, 10, 'One-time pickup with weighing on site', 'ACCEPTED',
        DATE_SUB(@now, INTERVAL 4 DAY), DATE_SUB(@now, INTERVAL 3 DAY));
SET @r4 = LAST_INSERT_ID();

-- Open requests (no reservation yet)
INSERT INTO exchange_requests
    (listing_id, buyer_id, requested_qty, proposed_terms, status, created_at, updated_at)
VALUES (@l15, @b2, 40, 'Need jars for workshop storage', 'PENDING',
        DATE_SUB(@now, INTERVAL 1 DAY), DATE_SUB(@now, INTERVAL 1 DAY));
SET @r5 = LAST_INSERT_ID();

INSERT INTO exchange_requests
    (listing_id, buyer_id, requested_qty, proposed_terms, status, created_at, updated_at)
VALUES (@l15, @b3, 25, 'For event decoration', 'PENDING',
        DATE_SUB(@now, INTERVAL 1 DAY), DATE_SUB(@now, INTERVAL 1 DAY));
SET @r6 = LAST_INSERT_ID();

INSERT INTO exchange_requests
    (listing_id, buyer_id, requested_qty, proposed_terms, status, counter_qty, counter_terms, supplier_note, created_at, updated_at)
VALUES (@l11, @b3, 40, 'For packaging trial', 'COUNTERED', 30,
        'Can offer 30 kg now', 'Remaining stock is booked for next week',
        DATE_SUB(@now, INTERVAL 2 DAY), DATE_SUB(@now, INTERVAL 1 DAY));
SET @r7 = LAST_INSERT_ID();

INSERT INTO exchange_requests
    (listing_id, buyer_id, requested_qty, proposed_terms, status, created_at, updated_at)
VALUES (@l11, @b2, 25, 'For a repair cafe project', 'PENDING',
        DATE_SUB(@now, INTERVAL 1 DAY), DATE_SUB(@now, INTERVAL 1 DAY));
SET @r8 = LAST_INSERT_ID();

INSERT INTO exchange_requests
    (listing_id, buyer_id, requested_qty, proposed_terms, status, created_at, updated_at)
VALUES (@l6, @b3, 10, 'Pickup with a small truck', 'PENDING',
        DATE_SUB(@now, INTERVAL 1 DAY), DATE_SUB(@now, INTERVAL 1 DAY));
SET @r9 = LAST_INSERT_ID();

INSERT INTO exchange_requests
    (listing_id, buyer_id, requested_qty, proposed_terms, status, created_at, updated_at)
VALUES (@l14, @b2, 4, 'For a community garden project', 'PENDING',
        DATE_SUB(@now, INTERVAL 1 DAY), DATE_SUB(@now, INTERVAL 1 DAY));
SET @r10 = LAST_INSERT_ID();

INSERT INTO exchange_requests
    (listing_id, buyer_id, requested_qty, proposed_terms, status, created_at, updated_at)
VALUES (@l4, @b2, 15, 'Need for compost workshop', 'PENDING',
        DATE_SUB(@now, INTERVAL 1 DAY), DATE_SUB(@now, INTERVAL 1 DAY));
SET @r11 = LAST_INSERT_ID();

INSERT INTO exchange_requests
    (listing_id, buyer_id, requested_qty, proposed_terms, status, supplier_note, created_at, updated_at)
VALUES (@l10, @b2, 10, 'For a sewing class', 'REJECTED',
        'Already reserved for a regular partner',
        DATE_SUB(@now, INTERVAL 5 DAY), DATE_SUB(@now, INTERVAL 4 DAY));
SET @r12 = LAST_INSERT_ID();

INSERT INTO exchange_requests
    (listing_id, buyer_id, requested_qty, proposed_terms, status, created_at, updated_at)
VALUES (@l4, @b3, 5, 'For an art project', 'CANCELLED',
        DATE_SUB(@now, INTERVAL 3 DAY), DATE_SUB(@now, INTERVAL 2 DAY));
SET @r13 = LAST_INSERT_ID();

-- ---------- Request history (audit events) ----------

INSERT INTO request_events (request_id, actor_id, action, quantity, terms, note, created_at) VALUES
(@r1, @b3, 'CREATED', 12, 'Can collect Thursday morning', NULL, DATE_SUB(@now, INTERVAL 5 DAY)),
(@r1, @s1, 'ACCEPTED', 12, NULL, NULL, DATE_SUB(@now, INTERVAL 4 DAY)),
(@r1, @b3, 'SCHEDULED', 12, 'Thursday, 18 Dec · 11:00–13:00', NULL, DATE_SUB(@now, INTERVAL 4 DAY)),
(@r1, @b3, 'HANDOVER', 12, NULL, 'Both parties confirmed', DATE_SUB(@now, INTERVAL 2 DAY)),
(@r1, @v1, 'VERIFIED', 12, NULL, 'Count verified at collection', DATE_SUB(@now, INTERVAL 2 DAY)),

(@r2, @b2, 'CREATED', 6, 'Pickup Friday afternoon', NULL, DATE_SUB(@now, INTERVAL 3 DAY)),
(@r2, @s1, 'ACCEPTED', 6, NULL, NULL, DATE_SUB(@now, INTERVAL 3 DAY)),
(@r2, @b2, 'SCHEDULED', 6, 'Friday, 19 Dec · 15:00–16:00', NULL, DATE_SUB(@now, INTERVAL 3 DAY)),
(@r2, @b2, 'HANDOVER', 6, NULL, 'Both parties confirmed', DATE_SUB(@now, INTERVAL 1 DAY)),

(@r3, @b3, 'CREATED', 8, 'Need natural white rolls', NULL, DATE_SUB(@now, INTERVAL 3 DAY)),
(@r3, @s3, 'COUNTERED', 5, 'Can supply 5 rolls this week', 'Limited stock this week', DATE_SUB(@now, INTERVAL 2 DAY)),
(@r3, @b3, 'ACCEPTED', 5, 'Can supply 5 rolls this week', NULL, DATE_SUB(@now, INTERVAL 2 DAY)),
(@r3, @b3, 'SCHEDULED', 5, 'Saturday, 20 Dec · 10:00–12:00', NULL, DATE_SUB(@now, INTERVAL 1 DAY)),

(@r4, @b2, 'CREATED', 10, 'One-time pickup with weighing on site', NULL, DATE_SUB(@now, INTERVAL 4 DAY)),
(@r4, @s4, 'ACCEPTED', 10, NULL, NULL, DATE_SUB(@now, INTERVAL 3 DAY)),
(@r4, @b2, 'SCHEDULED', 10, 'Wednesday, 17 Dec · 09:00–11:00', NULL, DATE_SUB(@now, INTERVAL 3 DAY)),
(@r4, @s4, 'HANDOVER', NULL, NULL, 'Quantity mismatch: supplier confirmed 10, buyer confirmed 8', DATE_SUB(@now, INTERVAL 1 DAY)),

(@r5, @b2, 'CREATED', 40, 'Need jars for workshop storage', NULL, DATE_SUB(@now, INTERVAL 1 DAY)),
(@r6, @b3, 'CREATED', 25, 'For event decoration', NULL, DATE_SUB(@now, INTERVAL 1 DAY)),
(@r7, @b3, 'CREATED', 40, 'For packaging trial', NULL, DATE_SUB(@now, INTERVAL 2 DAY)),
(@r7, @s3, 'COUNTERED', 30, 'Can offer 30 kg now', 'Remaining stock is booked for next week', DATE_SUB(@now, INTERVAL 1 DAY)),
(@r8, @b2, 'CREATED', 25, 'For a repair cafe project', NULL, DATE_SUB(@now, INTERVAL 1 DAY)),
(@r9, @b3, 'CREATED', 10, 'Pickup with a small truck', NULL, DATE_SUB(@now, INTERVAL 1 DAY)),
(@r10, @b2, 'CREATED', 4, 'For a community garden project', NULL, DATE_SUB(@now, INTERVAL 1 DAY)),
(@r11, @b2, 'CREATED', 15, 'Need for compost workshop', NULL, DATE_SUB(@now, INTERVAL 1 DAY)),
(@r12, @b2, 'CREATED', 10, 'For a sewing class', NULL, DATE_SUB(@now, INTERVAL 5 DAY)),
(@r12, @s3, 'REJECTED', 10, NULL, 'Already reserved for a regular partner', DATE_SUB(@now, INTERVAL 4 DAY)),
(@r13, @b3, 'CREATED', 5, 'For an art project', NULL, DATE_SUB(@now, INTERVAL 3 DAY)),
(@r13, @b3, 'CANCELLED', 5, NULL, NULL, DATE_SUB(@now, INTERVAL 2 DAY));

-- ---------- Exchanges ----------

INSERT INTO exchanges
    (request_id, listing_id, buyer_id, supplier_id, agreed_qty, pickup_slot, status,
     supplier_confirmed, buyer_confirmed, supplier_qty, buyer_qty, created_at, updated_at)
VALUES
(@r1, @l1, @b3, @s1, 12, 'Thursday, 18 Dec · 11:00–13:00', 'COMPLETED',
 1, 1, 12, 12, DATE_SUB(@now, INTERVAL 4 DAY), DATE_SUB(@now, INTERVAL 2 DAY));
SET @e1 = LAST_INSERT_ID();

INSERT INTO exchanges
    (request_id, listing_id, buyer_id, supplier_id, agreed_qty, pickup_slot, status,
     supplier_confirmed, buyer_confirmed, supplier_qty, buyer_qty, created_at, updated_at)
VALUES
(@r2, @l2, @b2, @s1, 6, 'Friday, 19 Dec · 15:00–16:00', 'COMPLETED',
 1, 1, 6, 6, DATE_SUB(@now, INTERVAL 3 DAY), DATE_SUB(@now, INTERVAL 1 DAY));
SET @e2 = LAST_INSERT_ID();

INSERT INTO exchanges
    (request_id, listing_id, buyer_id, supplier_id, agreed_qty, pickup_slot, status,
     supplier_confirmed, buyer_confirmed, supplier_qty, buyer_qty, created_at, updated_at)
VALUES
(@r3, @l9, @b3, @s3, 5, 'Saturday, 20 Dec · 10:00–12:00', 'SCHEDULED',
 0, 0, NULL, NULL, DATE_SUB(@now, INTERVAL 2 DAY), DATE_SUB(@now, INTERVAL 1 DAY));
SET @e3 = LAST_INSERT_ID();

INSERT INTO exchanges
    (request_id, listing_id, buyer_id, supplier_id, agreed_qty, pickup_slot, status,
     supplier_confirmed, buyer_confirmed, supplier_qty, buyer_qty, created_at, updated_at)
VALUES
(@r4, @l13, @b2, @s4, 10, 'Wednesday, 17 Dec · 09:00–11:00', 'DISPUTED',
 1, 1, 10, 8, DATE_SUB(@now, INTERVAL 3 DAY), DATE_SUB(@now, INTERVAL 1 DAY));
SET @e4 = LAST_INSERT_ID();

-- ---------- Handover proofs ----------

INSERT INTO handover_proofs
    (exchange_id, supplier_qty, buyer_qty, final_qty, proof_url, note, confirmed_at, verified_by, verified_at)
VALUES
(@e1, 12, 12, 12, 'https://example.com/proofs/cardboard-handover.jpg',
 'Count verified at collection', DATE_SUB(@now, INTERVAL 2 DAY), @v1, DATE_SUB(@now, INTERVAL 2 DAY)),
(@e2, 6, 6, 6, 'https://example.com/proofs/timber-handover.jpg',
 'Both parties confirmed on site', DATE_SUB(@now, INTERVAL 1 DAY), NULL, NULL),
(@e4, 10, 8, NULL, NULL,
 'Buyer weighed 8 kg at pickup', DATE_SUB(@now, INTERVAL 1 DAY), NULL, NULL);

-- ---------- Listing flags ----------

INSERT INTO listing_flags
    (listing_id, reporter_id, reason, details, status, resolution_note, resolved_by, created_at, resolved_at)
VALUES
(@l16, @b2, 'Miscategorized listing',
 'This looks like a duplicate of shelving already listed by another supplier.',
 'OPEN', NULL, NULL, DATE_SUB(@now, INTERVAL 1 DAY), NULL),
(@l10, @b3, 'Misleading quantity or condition',
 'Quantity seems high for a donation listing.',
 'DISMISSED', 'Quantity checked with supplier. Listing is correct.',
 @v1, DATE_SUB(@now, INTERVAL 6 DAY), DATE_SUB(@now, INTERVAL 5 DAY)),
(@l11, @b1, 'Misleading quantity or condition',
 'Photos show mixed plastic offcuts, not clean HDPE granules as listed.',
 'OPEN', NULL, NULL, DATE_SUB(@now, INTERVAL 2 DAY), NULL),
(@l14, @b3, 'Unsafe or prohibited storage',
 'Used tyres are stored outdoors next to an open drain.',
 'OPEN', NULL, NULL, DATE_SUB(@now, INTERVAL 3 DAY), NULL),
(@l4, @b2, 'Wrong pickup location',
 'Pickup address points to a unit that is closed on weekends.',
 'OPEN', NULL, NULL, DATE_SUB(@now, INTERVAL 1 DAY), NULL);

-- ---------- Notifications ----------

INSERT INTO notifications (user_id, message, type, link, is_read, created_at) VALUES
(@s1, 'Kiran Das requested 12 kg of ''Clean Cardboard Offcuts''.', 'REQUEST', '/orders', 1, DATE_SUB(@now, INTERVAL 5 DAY)),
(@s1, 'Priya Nair requested 15 kg of ''Sawdust Bags''.', 'REQUEST', '/orders', 0, DATE_SUB(@now, INTERVAL 1 DAY)),
(@s2, 'Kiran Das requested 10 pieces of ''Wooden Pallets (Grade B)''.', 'REQUEST', '/orders', 0, DATE_SUB(@now, INTERVAL 1 DAY)),
(@s3, 'Kiran Das accepted your counter offer for ''Cotton Fabric Rolls'' (5 rolls). Pickup can now be scheduled.', 'EXCHANGE', '/orders', 0, DATE_SUB(@now, INTERVAL 2 DAY)),
(@s3, 'Priya Nair requested 10 kg of ''Denim Offcuts''.', 'REQUEST', '/orders', 1, DATE_SUB(@now, INTERVAL 5 DAY)),
(@s4, 'Priya Nair requested 4 pieces of ''Used Car Tyres''.', 'REQUEST', '/orders', 0, DATE_SUB(@now, INTERVAL 1 DAY)),
(@s4, 'Kiran Das requested 25 pieces of ''Clear Glass Jars''.', 'REQUEST', '/orders', 1, DATE_SUB(@now, INTERVAL 1 DAY)),
(@b1, 'Welcome to ReLoop Market! Complete your business profile to get started.', 'INFO', '/profile', 0, DATE_SUB(@now, INTERVAL 2 DAY)),
(@b2, 'Your request for ''Timber Offcuts'' was accepted for 6 kg. Please schedule a pickup.', 'EXCHANGE', '/orders', 1, DATE_SUB(@now, INTERVAL 3 DAY)),
(@b2, 'The supplier proposed 30 kg for ''HDPE Plastic Granules''.', 'REQUEST', '/orders', 0, DATE_SUB(@now, INTERVAL 1 DAY)),
(@b2, 'Quantity mismatch on ''Steel Scrap Offcuts'': supplier confirmed 10, buyer confirmed 8. A verifier will review this exchange.', 'DISPUTE', '/orders', 0, DATE_SUB(@now, INTERVAL 1 DAY)),
(@b3, 'The supplier proposed 5 rolls for ''Cotton Fabric Rolls''.', 'REQUEST', '/orders', 1, DATE_SUB(@now, INTERVAL 2 DAY)),
(@b3, 'Your request for ''Clean Cardboard Offcuts'' was accepted for 12 kg. Please schedule a pickup.', 'EXCHANGE', '/orders', 1, DATE_SUB(@now, INTERVAL 4 DAY)),
(@b3, 'Verifier confirmed the exchange for ''Clean Cardboard Offcuts'': 12 kg.', 'VERIFIED', '/orders', 1, DATE_SUB(@now, INTERVAL 2 DAY)),
(@v1, 'New flag on listing ''Display Shelving Units'': Miscategorized listing', 'FLAG', '/moderation', 0, DATE_SUB(@now, INTERVAL 1 DAY)),
(@v1, 'Disputed handover on ''Steel Scrap Offcuts'' needs review.', 'DISPUTE', '/moderation', 0, DATE_SUB(@now, INTERVAL 1 DAY));
