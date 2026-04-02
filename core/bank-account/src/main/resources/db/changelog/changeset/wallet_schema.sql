-- liquibase formatted sql

-- changeset Vlasov_Artem:wallet_init
CREATE TABLE IF NOT EXISTS wallets (
    wallet_id UUID DEFAULT gen_random_uuid() PRIMARY KEY,
    amount NUMERIC(12, 2) NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0
);