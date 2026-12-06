-- AlterTable
ALTER TABLE "orders" ADD COLUMN     "rider_payable_amount" INTEGER NOT NULL DEFAULT 0,
ADD COLUMN     "wallet_used" INTEGER NOT NULL DEFAULT 0;
