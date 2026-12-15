// Route: menghubungkan method + URL ke fungsi controller.
import { Router } from "express";
import * as priceController from "../controllers/price.controller";

export const priceRouter = Router();

priceRouter.get("/", priceController.getAllPrices);
priceRouter.get("/:mealId", priceController.getPrice);
priceRouter.post("/", priceController.createPrice);
priceRouter.patch("/:mealId", priceController.updatePrice);
priceRouter.delete("/:mealId", priceController.deletePrice);
