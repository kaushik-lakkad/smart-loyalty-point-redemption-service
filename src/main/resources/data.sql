-- Insert test users with loyalty points
INSERT INTO users (id, email, password, first_name, last_name, total_points, available_points, active, created_at, updated_at)
VALUES
    ('550e8400-e29b-41d4-a716-446655440000', 'john.doe@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'John', 'Doe', 2500, 2500, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('660e8400-e29b-41d4-a716-446655440001', 'jane.smith@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Jane', 'Smith', 250, 250, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('770e8400-e29b-41d4-a716-446655440002', 'bob.johnson@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Bob', 'Johnson', 500, 500, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('880e8400-e29b-41d4-a716-446655440003', 'alice.williams@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Alice', 'Williams', 10000, 10000, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('990e8400-e29b-41d4-a716-446655440004', 'charlie.brown@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Charlie', 'Brown', 1500, 1500, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Insert sample point transactions (earned points)
INSERT INTO point_transactions (id, user_id, type, points, dollar_value, description, order_id, timestamp, is_expired, expiration_date)
VALUES
    (RANDOM_UUID(), '550e8400-e29b-41d4-a716-446655440000', 'EARNED', 500, NULL, 'Points earned from purchase', RANDOM_UUID(), DATEADD('DAY', -30, CURRENT_TIMESTAMP), false, DATEADD('MONTH', 12, DATEADD('DAY', -30, CURRENT_TIMESTAMP))),
    (RANDOM_UUID(), '550e8400-e29b-41d4-a716-446655440000', 'EARNED', 2000, NULL, 'Points earned from purchase', RANDOM_UUID(), DATEADD('DAY', -60, CURRENT_TIMESTAMP), false, DATEADD('MONTH', 12, DATEADD('DAY', -60, CURRENT_TIMESTAMP))),
    (RANDOM_UUID(), '660e8400-e29b-41d4-a716-446655440001', 'EARNED', 250, NULL, 'Points earned from purchase', RANDOM_UUID(), DATEADD('DAY', -15, CURRENT_TIMESTAMP), false, DATEADD('MONTH', 12, DATEADD('DAY', -15, CURRENT_TIMESTAMP))),
    (RANDOM_UUID(), '770e8400-e29b-41d4-a716-446655440002', 'EARNED', 500, NULL, 'Points earned from purchase', RANDOM_UUID(), DATEADD('DAY', -45, CURRENT_TIMESTAMP), false, DATEADD('MONTH', 12, DATEADD('DAY', -45, CURRENT_TIMESTAMP))),
    (RANDOM_UUID(), '880e8400-e29b-41d4-a716-446655440003', 'EARNED', 5000, NULL, 'Points earned from purchase', RANDOM_UUID(), DATEADD('DAY', -90, CURRENT_TIMESTAMP), false, DATEADD('MONTH', 12, DATEADD('DAY', -90, CURRENT_TIMESTAMP))),
    (RANDOM_UUID(), '880e8400-e29b-41d4-a716-446655440003', 'EARNED', 5000, NULL, 'Points earned from purchase', RANDOM_UUID(), DATEADD('DAY', -120, CURRENT_TIMESTAMP), false, DATEADD('MONTH', 12, DATEADD('DAY', -120, CURRENT_TIMESTAMP))),
    (RANDOM_UUID(), '990e8400-e29b-41d4-a716-446655440004', 'EARNED', 1500, NULL, 'Points earned from purchase', RANDOM_UUID(), DATEADD('DAY', -20, CURRENT_TIMESTAMP), false, DATEADD('MONTH', 12, DATEADD('DAY', -20, CURRENT_TIMESTAMP)));