ALTER TABLE organizations
    ADD contact_info VARCHAR(255) NULL;

ALTER TABLE organizations
    ADD is_public BIT(1) NULL;

ALTER TABLE organizations
    MODIFY is_public BIT(1) NOT NULL;