import { PrismaClient } from "@prisma/client";

// Satu PrismaClient untuk seluruh aplikasi
export const prisma = new PrismaClient();
