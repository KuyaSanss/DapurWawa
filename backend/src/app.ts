import express, { NextFunction, Request, Response } from "express";
import cors from "cors";
import { priceRouter } from "./routes/price.routes";

export const app = express();

// Middleware
app.use(cors()); // izinkan diakses dari client lain (CORS)
app.use(express.json()); // baca body JSON

// Tampilkan setiap request di terminal, contoh: "GET /prices"
app.use((req: Request, res: Response, next: NextFunction) => {
  console.log(`${req.method} ${req.url}`);
  next();
});

// Cek cepat apakah server hidup
app.get("/", (req: Request, res: Response) => {
  res.json({ message: "DapurWawa API is running" });
});

app.use("/prices", priceRouter);

// URL yang tidak ada -> 404
app.use((req: Request, res: Response) => {
  res.status(404).json({ error: "Route not found" });
});

// Express 5 otomatis meneruskan error dari fungsi async ke sini.
// Error yang tidak tertangkap -> 400 (JSON rusak) atau 500
app.use((error: any, req: Request, res: Response, next: NextFunction) => {
  if (error.type === "entity.parse.failed") {
    res.status(400).json({ error: "Invalid JSON body" });
    return;
  }
  console.error(error);
  res.status(500).json({ error: "Internal server error" });
});
