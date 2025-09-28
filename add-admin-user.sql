-- ========================================
-- Add Admin User to MediSys Database
-- ========================================

-- Check if admin user already exists
SELECT COUNT(*) as existing_admin FROM Mitarbeiter WHERE Email = 'admin@medisys.ch';

-- Insert admin user (password: admin123)
INSERT INTO Mitarbeiter (Vorname, Nachname, Rolle, Fachbereich, Email, Telefon, Passwort)
VALUES ('Admin', 'System', 'Arzt', 'Administration', 'admin@medisys.ch', '031-000-0000',
'$2a$12$Z9O1z7S7mkYr9Pj632L46O/crcfuO63asfjgMv712I0/x2M6gWpSe');

-- Verify the admin user was created
SELECT MitarbeiterID, Vorname, Nachname, Rolle, Email FROM Mitarbeiter WHERE Email = 'admin@medisys.ch';

-- Show all users for confirmation
SELECT MitarbeiterID, Vorname, Nachname, Rolle, Email FROM Mitarbeiter ORDER BY MitarbeiterID;