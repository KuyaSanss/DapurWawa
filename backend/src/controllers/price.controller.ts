// Controller: membaca request, memvalidasi input, memanggil service,
// lalu mengirim response dengan status code yang tepat.
import { Request, Response } from "express";
import * as priceService from "../services/price.service";

// Harga harus bilangan bulat dan lebih dari 0
function isValidPrice(value: unknown): value is number {
  return typeof value === "number" && Number.isInteger(value) && value > 0;
}

function isFilledText(value: unknown): value is string {
  return typeof value === "string" && value.trim() !== "";
}

// GET /prices
export async function getAllPrices(req: Request, res: Response) {
  const prices = await priceService.getAllPrices();
  res.status(200).json(prices);
}

// GET /prices/:mealId
export async function getPrice(req: Request<{ mealId: string }>, res: Response) {
  const price = await priceService.getPriceByMealId(req.params.mealId);
  if (price === null) {
    res.status(404).json({ error: "Price not found" });
    return;
  }
  res.status(200).json(price);
}

// POST /prices   body: { mealId, mealName, price }
export async function createPrice(req: Request, res: Response) {
  const { mealId, mealName, price } = req.body ?? {};

  if (!isFilledText(mealId) || !isFilledText(mealName)) {
    res.status(400).json({ error: "mealId and mealName are required" });
    return;
  }
  if (!isValidPrice(price)) {
    res.status(400).json({ error: "price must be a whole number greater than 0" });
    return;
  }

  // Satu resep hanya boleh punya satu harga
  const existing = await priceService.getPriceByMealId(mealId);
  if (existing !== null) {
    res.status(409).json({ error: "This recipe already has a price. Use PATCH to change it." });
    return;
  }

  const created = await priceService.createPrice({
    mealId: mealId.trim(),
    mealName: mealName.trim(),
    price,
  });
  res.status(201).json(created);
}

// PATCH /prices/:mealId   body: { mealName?, price? }
export async function updatePrice(req: Request<{ mealId: string }>, res: Response) {
  const { mealName, price } = req.body ?? {};

  if (mealName === undefined && price === undefined) {
    res.status(400).json({ error: "Send mealName and/or price to update" });
    return;
  }
  if (mealName !== undefined && !isFilledText(mealName)) {
    res.status(400).json({ error: "mealName cannot be empty" });
    return;
  }
  if (price !== undefined && !isValidPrice(price)) {
    res.status(400).json({ error: "price must be a whole number greater than 0" });
    return;
  }

  const existing = await priceService.getPriceByMealId(req.params.mealId);
  if (existing === null) {
    res.status(404).json({ error: "Price not found" });
    return;
  }

  const updated = await priceService.updatePrice(req.params.mealId, {
    mealName: mealName?.trim(),
    price,
  });
  res.status(200).json(updated);
}

// DELETE /prices/:mealId
export async function deletePrice(req: Request<{ mealId: string }>, res: Response) {
  const existing = await priceService.getPriceByMealId(req.params.mealId);
  if (existing === null) {
    res.status(404).json({ error: "Price not found" });
    return;
  }

  await priceService.deletePrice(req.params.mealId);
  res.status(204).send();
}
