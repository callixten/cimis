-- =====================================================================================
-- V2: settings a System Administrator can change at runtime.
--
-- Only the knobs listed in the CHECK exist; SettingsService validates each value's type
-- and range. A new setting needs a migration that widens the CHECK and inserts its default.
-- The defaults equal app.progress.* in application.properties, which stay the fallback.
-- =====================================================================================

CREATE TABLE system_setting (
    setting_key   varchar(64)  NOT NULL PRIMARY KEY,
    setting_value varchar(200) NOT NULL,
    updated_at    timestamptz  NOT NULL DEFAULT now(),
    updated_by    uuid,
    CONSTRAINT ck_system_setting_key CHECK (setting_key IN ('progress.pace-window-weeks',
                                                            'progress.at-risk-margin'))
);

INSERT INTO system_setting (setting_key, setting_value) VALUES
    ('progress.pace-window-weeks', '4'),
    ('progress.at-risk-margin', '0.15');
