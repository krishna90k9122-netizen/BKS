require("dotenv").config();

const app = require("./app");
const { redispatchExpiredOrders } = require("./utils/riderDispatch");

const PORT = Number(process.env.PORT) || 5050;
const SWEEP_INTERVAL_MS = 15_000;

app.listen(PORT, "0.0.0.0", () => {
  console.log(`BKS Backend API running on http://localhost:${PORT}`);

  let sweeping = false;
  const sweepTimer = setInterval(async () => {
    if (sweeping) return;
    sweeping = true;
    try {
      const result = await redispatchExpiredOrders();
      if (result.expiredCount > 0 || result.redispatched > 0) {
        console.log(
          `[BKS DISPATCH SWEEP] expired=${result.expiredCount}, redispatched=${result.redispatched}`
        );
      }
    } catch (err) {
      console.warn("[BKS DISPATCH SWEEP ERROR]", err.message);
    } finally {
      sweeping = false;
    }
  }, SWEEP_INTERVAL_MS);
  if (sweepTimer.unref) sweepTimer.unref();
});
