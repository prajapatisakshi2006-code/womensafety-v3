-- Sample Demo Profile for offline testing
INSERT INTO profiles (id, full_name, phone, email, role)
VALUES ('00000000-0000-0000-0000-000000000001', 'Demo College Student', '+919876543210', 'demo@saferoute.edu', 'user');

-- Sample Safe Spots
INSERT INTO safe_spots (type, name, lat, lng, phone, details, active)
VALUES ('police', 'Central Women Safety Police Desk', 28.6194, 77.2132, '1091 / 112', '24/7 women police helpdesk', true);

INSERT INTO safe_spots (type, name, lat, lng, phone, details, active)
VALUES ('hospital', 'Apex 24/7 Emergency Care', 28.6209, 77.2030, '108', '24-hour emergency entrance', true);

INSERT INTO safe_spots (type, name, lat, lng, phone, details, active)
VALUES ('police', 'Metro Transit Police Post', 28.6250, 77.2180, '112', 'Rapid patrol unit & CCTV surveillance', true);

-- Sample Emergency Contact
INSERT INTO emergency_contacts (user_id, name, phone)
VALUES ('00000000-0000-0000-0000-000000000001', 'Mom (Emergency SOS)', '+919876543211');
