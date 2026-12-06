-- AlterTable
ALTER TABLE "otp_sessions" ADD COLUMN     "email" TEXT NOT NULL DEFAULT '',
ALTER COLUMN "phone" SET DEFAULT '';

-- AlterTable
ALTER TABLE "users" ADD COLUMN     "fcm_token" TEXT;

-- CreateIndex
CREATE INDEX "otp_sessions_email_created_at_idx" ON "otp_sessions"("email", "created_at");

-- CreateIndex
CREATE INDEX "users_email_idx" ON "users"("email");
