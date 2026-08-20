-- =============================================================================
-- Migration: V2__seed_initial_roles.sql
-- Description: Seed system roles into roles table
-- =============================================================================

INSERT INTO roles (id, name, description) VALUES 
    (1, 'ROLE_ADMIN', 'Administrator with full system access and user management privileges'),
    (2, 'ROLE_STAFF', 'Caregiver and staff member with access to authorized child records')
ON DUPLICATE KEY UPDATE description = VALUES(description);
