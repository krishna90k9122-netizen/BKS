require("dotenv").config();

const app = require("./app");

const PORT = Number(process.env.PORT) || 5050;

app.listen(PORT, "0.0.0.0", () => {
  console.log(`BKS Backend API running on http://localhost:${PORT}`);
});
