// Service: satu-satunya tempat yang berbicara dengan database (lewat Prisma).
import { prisma } from "../prisma";

export interface CreatePriceInput {
  mealId: string;
  mealName: string;
  price: number;
}

export interface UpdatePriceInput {
  mealName?: string;
  price?: number;
}

export async function getAllPrices() {
  return prisma.recipePrice.findMany({ orderBy: { mealName: "asc" } });
}

// Mengembalikan null kalau resep belum punya harga
export async function getPriceByMealId(mealId: string) {
  return prisma.recipePrice.findUnique({ where: { mealId } });
}

export async function createPrice(input: CreatePriceInput) {
  return prisma.recipePrice.create({ data: input });
}

export async function updatePrice(mealId: string, input: UpdatePriceInput) {
  return prisma.recipePrice.update({ where: { mealId }, data: input });
}

export async function deletePrice(mealId: string) {
  await prisma.recipePrice.delete({ where: { mealId } });
}
