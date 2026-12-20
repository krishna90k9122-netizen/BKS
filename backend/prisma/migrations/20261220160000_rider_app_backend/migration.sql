-- BKS Rider App Backend Upgrade Migration
-- Safe additive migration preserving all existing Customer App tables & rows.

-- 1. New Enums
DO $$ BEGIN
    CREATE TYPE "RiderKycStatus" AS ENUM ('PENDING', 'VERIFIED', 'REJECTED');
EXCEPTION WHEN duplicate_object THEN NULL; END $$;

DO $$ BEGIN
    CREATE TYPE "DispatchAttemptStatus" AS ENUM ('OFFERED', 'ACCEPTED', 'REJECTED', 'EXPIRED');
EXCEPTION WHEN duplicate_object THEN NULL; END $$;

DO $$ BEGIN
    CREATE TYPE "RiderWalletTxnType" AS ENUM ('TRIP_EARNING', 'COMMISSION_DEBIT', 'COD_COLLECTED', 'PAYOUT', 'BONUS', 'INCENTIVE');
EXCEPTION WHEN duplicate_object THEN NULL; END $$;

-- 2. Extend riders table
ALTER TABLE "riders"
    ADD COLUMN IF NOT EXISTS "rider_code" TEXT,
    ADD COLUMN IF NOT EXISTS "email" TEXT,
    ADD COLUMN IF NOT EXISTS "password_hash" TEXT,
    ADD COLUMN IF NOT EXISTS "fcm_token" TEXT,
    ADD COLUMN IF NOT EXISTS "push_notifications_enabled" BOOLEAN NOT NULL DEFAULT true,
    ADD COLUMN IF NOT EXISTS "vehicle_plate" TEXT,
    ADD COLUMN IF NOT EXISTS "vehicle_model" TEXT,
    ADD COLUMN IF NOT EXISTS "kyc_status" "RiderKycStatus" NOT NULL DEFAULT 'PENDING',
    ADD COLUMN IF NOT EXISTS "dl_number" TEXT,
    ADD COLUMN IF NOT EXISTS "rc_number" TEXT,
    ADD COLUMN IF NOT EXISTS "aadhaar_last4" TEXT,
    ADD COLUMN IF NOT EXISTS "dl_photo_url" TEXT,
    ADD COLUMN IF NOT EXISTS "rc_photo_url" TEXT,
    ADD COLUMN IF NOT EXISTS "aadhaar_photo_url" TEXT,
    ADD COLUMN IF NOT EXISTS "selfie_url" TEXT,
    ADD COLUMN IF NOT EXISTS "bank_account_number" TEXT,
    ADD COLUMN IF NOT EXISTS "bank_account_masked" TEXT,
    ADD COLUMN IF NOT EXISTS "bank_ifsc" TEXT,
    ADD COLUMN IF NOT EXISTS "is_online" BOOLEAN NOT NULL DEFAULT false,
    ADD COLUMN IF NOT EXISTS "active_order_id" TEXT,
    ADD COLUMN IF NOT EXISTS "last_location_at" TIMESTAMP(3),
    ADD COLUMN IF NOT EXISTS "wallet_balance" INTEGER NOT NULL DEFAULT 0,
    ADD COLUMN IF NOT EXISTS "cash_in_hand" INTEGER NOT NULL DEFAULT 0,
    ADD COLUMN IF NOT EXISTS "total_trips" INTEGER NOT NULL DEFAULT 0;

CREATE UNIQUE INDEX IF NOT EXISTS "riders_rider_code_key" ON "riders"("rider_code");
CREATE INDEX IF NOT EXISTS "riders_service_type_is_verified_is_online_idx" ON "riders"("service_type", "is_verified", "is_online");

-- Backfill existing verified riders so they stay VERIFIED & ready
UPDATE "riders" SET "kyc_status" = 'VERIFIED' WHERE "is_verified" = true AND "kyc_status" = 'PENDING';

-- 3. Extend orders table
ALTER TABLE "orders"
    ADD COLUMN IF NOT EXISTS "platform_commission" INTEGER NOT NULL DEFAULT 0,
    ADD COLUMN IF NOT EXISTS "rider_earning" INTEGER NOT NULL DEFAULT 0,
    ADD COLUMN IF NOT EXISTS "assigned_at" TIMESTAMP(3),
    ADD COLUMN IF NOT EXISTS "reached_pickup_at" TIMESTAMP(3),
    ADD COLUMN IF NOT EXISTS "picked_up_at" TIMESTAMP(3),
    ADD COLUMN IF NOT EXISTS "delivered_at" TIMESTAMP(3);

CREATE INDEX IF NOT EXISTS "orders_rider_id_status_idx" ON "orders"("rider_id", "status");

-- 4. Create order_dispatch_attempts
CREATE TABLE IF NOT EXISTS "order_dispatch_attempts" (
    "id" TEXT NOT NULL,
    "order_id" TEXT NOT NULL,
    "rider_id" TEXT NOT NULL,
    "status" "DispatchAttemptStatus" NOT NULL DEFAULT 'OFFERED',
    "distance_km" DOUBLE PRECISION,
    "reason" TEXT,
    "offered_at" TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    "expires_at" TIMESTAMP(3) NOT NULL,
    "responded_at" TIMESTAMP(3),
    CONSTRAINT "order_dispatch_attempts_pkey" PRIMARY KEY ("id")
);

CREATE UNIQUE INDEX IF NOT EXISTS "order_dispatch_attempts_order_id_rider_id_key" ON "order_dispatch_attempts"("order_id", "rider_id");
CREATE INDEX IF NOT EXISTS "order_dispatch_attempts_rider_id_status_expires_at_idx" ON "order_dispatch_attempts"("rider_id", "status", "expires_at");
CREATE INDEX IF NOT EXISTS "order_dispatch_attempts_order_id_status_idx" ON "order_dispatch_attempts"("order_id", "status");

ALTER TABLE "order_dispatch_attempts"
    ADD CONSTRAINT "order_dispatch_attempts_order_id_fkey" FOREIGN KEY ("order_id") REFERENCES "orders"("id") ON DELETE CASCADE ON UPDATE CASCADE;
ALTER TABLE "order_dispatch_attempts"
    ADD CONSTRAINT "order_dispatch_attempts_rider_id_fkey" FOREIGN KEY ("rider_id") REFERENCES "riders"("id") ON DELETE CASCADE ON UPDATE CASCADE;

-- 5. Create rider_wallet_transactions
CREATE TABLE IF NOT EXISTS "rider_wallet_transactions" (
    "id" TEXT NOT NULL,
    "rider_id" TEXT NOT NULL,
    "order_id" TEXT,
    "type" "RiderWalletTxnType" NOT NULL,
    "amount" INTEGER NOT NULL,
    "balance_after" INTEGER NOT NULL,
    "description" TEXT NOT NULL,
    "created_at" TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT "rider_wallet_transactions_pkey" PRIMARY KEY ("id")
);

CREATE INDEX IF NOT EXISTS "rider_wallet_transactions_rider_id_created_at_idx" ON "rider_wallet_transactions"("rider_id", "created_at");
CREATE INDEX IF NOT EXISTS "rider_wallet_transactions_order_id_idx" ON "rider_wallet_transactions"("order_id");

ALTER TABLE "rider_wallet_transactions"
    ADD CONSTRAINT "rider_wallet_transactions_rider_id_fkey" FOREIGN KEY ("rider_id") REFERENCES "riders"("id") ON DELETE CASCADE ON UPDATE CASCADE;
ALTER TABLE "rider_wallet_transactions"
    ADD CONSTRAINT "rider_wallet_transactions_order_id_fkey" FOREIGN KEY ("order_id") REFERENCES "orders"("id") ON DELETE SET NULL ON UPDATE CASCADE;

-- 6. Create rider_support_tickets
CREATE TABLE IF NOT EXISTS "rider_support_tickets" (
    "id" TEXT NOT NULL,
    "ticket_code" TEXT NOT NULL,
    "rider_id" TEXT NOT NULL,
    "category" TEXT NOT NULL DEFAULT 'General',
    "subject" TEXT NOT NULL,
    "description" TEXT NOT NULL DEFAULT '',
    "status" "TicketStatus" NOT NULL DEFAULT 'OPEN',
    "created_at" TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    "resolved_at" TIMESTAMP(3),
    CONSTRAINT "rider_support_tickets_pkey" PRIMARY KEY ("id")
);

CREATE UNIQUE INDEX IF NOT EXISTS "rider_support_tickets_ticket_code_key" ON "rider_support_tickets"("ticket_code");
CREATE INDEX IF NOT EXISTS "rider_support_tickets_rider_id_created_at_idx" ON "rider_support_tickets"("rider_id", "created_at");

ALTER TABLE "rider_support_tickets"
    ADD CONSTRAINT "rider_support_tickets_rider_id_fkey" FOREIGN KEY ("rider_id") REFERENCES "riders"("id") ON DELETE CASCADE ON UPDATE CASCADE;

-- 7. Create rider_notifications
CREATE TABLE IF NOT EXISTS "rider_notifications" (
    "id" TEXT NOT NULL,
    "rider_id" TEXT NOT NULL,
    "title" TEXT NOT NULL,
    "message" TEXT NOT NULL,
    "type" TEXT NOT NULL DEFAULT 'SYSTEM',
    "is_unread" BOOLEAN NOT NULL DEFAULT true,
    "created_at" TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT "rider_notifications_pkey" PRIMARY KEY ("id")
);

CREATE INDEX IF NOT EXISTS "rider_notifications_rider_id_created_at_idx" ON "rider_notifications"("rider_id", "created_at");

ALTER TABLE "rider_notifications"
    ADD CONSTRAINT "rider_notifications_rider_id_fkey" FOREIGN KEY ("rider_id") REFERENCES "riders"("id") ON DELETE CASCADE ON UPDATE CASCADE;
