-- V3: prerequisites that are only "be a student in this college", with nothing about year (sophomore,
-- first-year, ...) or anything else. Being in that college meets them, so the app checks them automatically.
-- prereq_college = the college a student must be in; NULL = no college requirement the app checks.
ALTER TABLE course ADD COLUMN prereq_college VARCHAR(20) REFERENCES college(code);

-- "Carlson School student"
UPDATE course SET prereq_college = 'Carlson'
WHERE code IN ('BA 1011', 'BA 1021', 'BA 2005', 'BA 2021', 'BA 3001', 'BA 3051', 'BA 3551');

-- Left alone on purpose (they need more than being in the college):
--   MGMT 3004 "Carlson School student, sophomore or junior"; CSE 1001, CLA 1001, CLA 1002 "first-year student";
--   BA 3033W also needs First-Year Writing; CFAN 3096 also needs an internship and instructor consent;
--   ME 2011 "CSE pre-major or ME upper division".
