// Data awal: perkiraan harga beberapa resep TheMealDB (dalam Rupiah).
// Resep yang tidak ada di sini akan tampil "-" di aplikasi.
// Jalankan dengan: pnpm seed
import { PrismaClient } from "@prisma/client";

const prisma = new PrismaClient();

const prices = [
  { mealId: "53322", mealName: "Flan", price: 25000 },
  { mealId: "53254", mealName: "Ezme", price: 20000 },
  { mealId: "53220", mealName: "kabse", price: 55000 },
  { mealId: "53443", mealName: "Satee", price: 45000 },
  { mealId: "53436", mealName: "Jajek", price: 15000 },
  { mealId: "53133", mealName: "Asado", price: 90000 },
  { mealId: "53086", mealName: "Migas", price: 20000 },
  { mealId: "53065", mealName: "Sushi", price: 60000 },
  { mealId: "53256", mealName: "Cacik", price: 15000 },
  { mealId: "53450", mealName: "Grits", price: 18000 },
  { mealId: "53439", mealName: "Arepa", price: 22000 },
  { mealId: "52977", mealName: "Corba", price: 25000 },
  { mealId: "53269", mealName: "Hummus", price: 30000 },
  { mealId: "53151", mealName: "Paella", price: 85000 },
  { mealId: "53266", mealName: "Falafel", price: 28000 },
];

async function main() {
  for (const item of prices) {
    // upsert: kalau sudah ada diperbarui, kalau belum ada dibuat.
    // Jadi seed aman dijalankan berkali-kali.
    await prisma.recipePrice.upsert({
      where: { mealId: item.mealId },
      update: { mealName: item.mealName, price: item.price },
      create: item,
    });
  }
  console.log(`Seed selesai: ${prices.length} harga resep.`);
}

main()
  .catch((error) => {
    console.error(error);
    process.exit(1);
  })
  .finally(async () => {
    await prisma.$disconnect();
  });
