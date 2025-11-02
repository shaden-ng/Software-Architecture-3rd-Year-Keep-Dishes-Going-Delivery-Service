-- Clear existing data
TRUNCATE TABLE payouts CASCADE;
TRUNCATE TABLE orders CASCADE;
TRUNCATE TABLE couriers CASCADE;

-- Orders
INSERT INTO orders(id, name, description, total_price, active, picked_up, completed, courier_id) VALUES
                                                                                                     ('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa', 'Pizza Order', 'Deliver pizza to 123 Main St', 25.50, true, false, false, NULL),
                                                                                                     ('bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb', 'Sushi Order', 'Deliver sushi to 456 Elm St', 40.00, true, false, false, NULL),
                                                                                                     ('cccccccc-cccc-cccc-cccc-cccccccccccc', 'Coffee Order', 'Deliver coffee to 789 Oak St', 12.75, true, false, false, NULL);

-- Couriers
INSERT INTO couriers(id, name, total_payouts, active_order_id) VALUES
                                                                   ('11111111-1111-1111-1111-111111111111', 'John Doe', 0, NULL),
                                                                   ('22222222-2222-2222-2222-222222222222', 'Jane Smith', 0, NULL),
                                                                   ('33333333-3333-3333-3333-333333333333', 'Mike Johnson', 0, NULL);
-- Payouts
INSERT INTO payouts(id, courier_id, base_fee, duration_minutes, amount, payout_time) VALUES
                                                                                         ('dddddddd-dddd-dddd-dddd-dddddddddddd', '11111111-1111-1111-1111-111111111111', 5.00, 30, 10.00, '2025-10-29 12:00:00'),
                                                                                         ('eeeeeeee-eeee-eeee-eeee-eeeeeeeeeeee', '22222222-2222-2222-2222-222222222222', 6.00, 30, 15.00, '2025-10-29 13:00:00'),
                                                                                         ('ffffffff-ffff-ffff-ffff-ffffffffffff', '33333333-3333-3333-3333-333333333333', 4.50, 20, 8.00, '2025-10-29 14:00:00');
