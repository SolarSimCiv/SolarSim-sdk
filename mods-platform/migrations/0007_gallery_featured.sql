-- Images the creator picked for the top of the mod's Overview (at most 3). With none picked, the newest 3 are shown.
ALTER TABLE mod_gallery ADD COLUMN featured INTEGER NOT NULL DEFAULT 0;
