-- AlterTable
ALTER TABLE "orders" ADD COLUMN     "delivery_pin" TEXT,
ADD COLUMN     "drop_lat" DOUBLE PRECISION,
ADD COLUMN     "drop_lng" DOUBLE PRECISION,
ADD COLUMN     "parcel_photos" TEXT,
ADD COLUMN     "pickup_lat" DOUBLE PRECISION,
ADD COLUMN     "pickup_lng" DOUBLE PRECISION;
