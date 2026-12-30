/*
 * Course       : CSF3034 - Programming
 * Assignment   : Individual Assignment - Phase 3 (Final System)
 * Case Study   : Case Study 3 - ShopLite (Simple Inventory & Sales System)
 * Student Name : Adam Muqri bin Hasni Kusaidi
 * Matric No.   : S76957
 * Personal Parameters:
 *   P1 = 7 (Last digit of matric number -> Member Discount = (5 + 7)% = 12%)
 *   P2 = 5 (Second-last digit of matric number -> Buy X Free 1: X = 2 + (5 mod 3) = 4 on Beverages)
 * Output File  : receipt.txt
 * IDE          : Apache NetBeans
 */

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.Scanner;

public class ShopLite {

    static final int MAX_PRODUCTS = 15;
    static final int MAX_CART = 10;
    static final int P1 = 7;
    static final int P2 = 5;
    static final double MEMBER_DISC_RATE = (5 + P1) / 100.0; // 0.12 (12%)
    static final int BUY_X_THRESHOLD = 2 + (P2 % 3);          // 4 (Buy 4 Free 1)
    static final String PROMO_CATEGORY = "Beverages";
    static final double SST_RATE = 0.06;                      // 6%
    static final String RECEIPT_FILE = "receipt.txt";

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        String[] prodCodes = new String[MAX_PRODUCTS];
        String[] prodNames = new String[MAX_PRODUCTS];
        String[] prodCategories = new String[MAX_PRODUCTS];
        double[] prodPrices = new double[MAX_PRODUCTS];
        int[] prodStocks = new int[MAX_PRODUCTS];

        int productCount = 0;
        int receiptCounter = 1;

        productCount = preloadSampleProducts(prodCodes, prodNames, prodCategories, prodPrices, prodStocks);

        int choice;
        do {
            displayMenu();
            choice = readValidInt(sc, "Enter your choice (1-4): ", 1, 4);

            switch (choice) {
                case 1:
                    registerProduct(sc, prodCodes, prodNames, prodCategories, prodPrices, prodStocks, productCount);
                    productCount = countActiveProducts(prodCodes);
                    break;

                case 2:
                    if (productCount == 0) {
                        System.out.println("No products in inventory.");
                    } else {
                        displayInventory(prodCodes, prodNames, prodCategories, prodPrices, prodStocks, productCount);
                        System.out.print("\nEnter product code or name keyword to search (or press Enter to skip): ");
                        String keyword = sc.nextLine().trim();
                        if (!keyword.isEmpty()) {
                            searchProducts(prodCodes, prodNames, prodCategories, prodPrices, prodStocks, productCount, keyword);
                        }
                    }
                    break;

                case 3:
                    if (productCount == 0) {
                        System.out.println("No products available for sale.");
                    } else {
                        boolean completed = processCheckout(sc, receiptCounter, prodCodes, prodNames,
                                prodCategories, prodPrices, prodStocks, productCount);
                        if (completed) {
                            receiptCounter++;
                        }
                    }
                    break;

                case 4:
                    System.out.println("Exiting ShopLite. Thank you!");
                    break;
            }
        } while (choice != 4);

        sc.close();
    }

    public static int preloadSampleProducts(String[] codes, String[] names, String[] cats, double[] prices, int[] stocks) {
        codes[0] = "FD01"; names[0] = "Chicken Sandwich";   cats[0] = "Food";       prices[0] = 10.00; stocks[0] = 20;
        codes[1] = "BV01"; names[1] = "Iced Lemon Tea";     cats[1] = "Beverages";  prices[1] = 5.00;  stocks[1] = 15;
        codes[2] = "ST01"; names[2] = "Gel Pen Set";        cats[2] = "Stationery"; prices[2] = 3.00;  stocks[2] = 6;
        codes[3] = "FD02"; names[3] = "Nasi Lemak Bungkus"; cats[3] = "Food";       prices[3] = 4.50;  stocks[3] = 12;
        codes[4] = "BV02"; names[4] = "Mineral Water";      cats[4] = "Beverages";  prices[4] = 2.00;  stocks[4] = 25;
        return 5;
    }

    public static int countActiveProducts(String[] codes) {
        int count = 0;
        for (int i = 0; i < codes.length; i++) {
            if (codes[i] != null) {
                count++;
            }
        }
        return count;
    }

    public static void displayMenu() {
        System.out.println("\n==========================================");
        System.out.println("   SHOPLITE KIOSK SYSTEM (P1=" + P1 + ", P2=" + P2 + ")");
        System.out.println("==========================================");
        System.out.println("1. Register New Product");
        System.out.println("2. View All Inventory / Search Product");
        System.out.println("3. Process Customer Purchase (Checkout)");
        System.out.println("4. Exit System");
        System.out.println("==========================================");
    }

    public static void registerProduct(Scanner sc, String[] codes, String[] names, String[] cats,
                                         double[] prices, int[] stocks, int currentCount) {
        if (currentCount >= MAX_PRODUCTS) {
            System.out.println("Error: Inventory capacity full (max " + MAX_PRODUCTS + " products).");
            return;
        }

        System.out.println("\n--- Register New Product ---");
        String code;
        while (true) {
            System.out.print("Enter Product Code (e.g., FD03, ST02): ");
            code = sc.nextLine().trim().toUpperCase();
            if (code.isEmpty()) {
                System.out.println("Invalid input! Product code cannot be empty.");
            } else if (findProductIndex(codes, currentCount, code) != -1) {
                System.out.println("Invalid input! Product code '" + code + "' already exists.");
            } else {
                break;
            }
        }

        String name;
        while (true) {
            System.out.print("Enter Product Name: ");
            name = sc.nextLine().trim();
            if (name.isEmpty()) {
                System.out.println("Invalid input! Product name cannot be empty.");
            } else {
                break;
            }
        }

        System.out.println("Select Category: 1. Food | 2. Beverages | 3. Stationery");
        int catChoice = readValidInt(sc, "Category (1-3): ", 1, 3);
        String category = (catChoice == 1) ? "Food" : (catChoice == 2) ? "Beverages" : "Stationery";

        double price = readValidDouble(sc, "Enter Unit Price (RM): ", 0.01);
        int stock = readValidInt(sc, "Enter Initial Stock Quantity: ", 0, 10000);

        codes[currentCount] = code;
        names[currentCount] = name;
        cats[currentCount] = category;
        prices[currentCount] = price;
        stocks[currentCount] = stock;

        System.out.println("Product '" + name + "' (" + code + ") registered successfully!");
    }

    public static int findProductIndex(String[] codes, int count, String targetCode) {
        for (int i = 0; i < count; i++) {
            if (codes[i] != null && codes[i].equalsIgnoreCase(targetCode)) {
                return i;
            }
        }
        return -1;
    }

    public static int readValidInt(Scanner sc, String prompt, int min, int max) {
        int value;
        while (true) {
            System.out.print(prompt);
            if (sc.hasNextInt()) {
                value = sc.nextInt();
                sc.nextLine(); // consume trailing newline
                if (value >= min && value <= max) {
                    return value;
                } else {
                    System.out.println("Invalid range! Please enter a whole number between " + min + " and " + max + ".");
                }
            } else {
                String badToken = sc.nextLine().trim();
                System.out.println("Invalid input ('" + badToken + "')! Please enter a valid integer.");
            }
        }
    }

    public static double readValidDouble(Scanner sc, String prompt, double minValue) {
        double value;
        while (true) {
            System.out.print(prompt);
            if (sc.hasNextDouble()) {
                value = sc.nextDouble();
                sc.nextLine(); // consume trailing newline
                if (value >= minValue) {
                    return value;
                } else {
                    System.out.println("Invalid value! Amount must be at least RM " + String.format("%.2f", minValue) + ".");
                }
            } else {
                String badToken = sc.nextLine().trim();
                System.out.println("Invalid input ('" + badToken + "')! Please enter a numeric value.");
            }
        }
    }

    public static boolean readValidYesNo(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = sc.nextLine().trim();
            if (input.equalsIgnoreCase("Y")) {
                return true;
            } else if (input.equalsIgnoreCase("N")) {
                return false;
            } else {
                System.out.println("Invalid input! Please enter Y or N.");
            }
        }
    }

    public static double calculateLineTotal(String category, double unitPrice, int qty, int buyX) {
        int freeUnits = 0;
        if (category.equalsIgnoreCase(PROMO_CATEGORY)) {
            freeUnits = qty / (buyX + 1); // Buy 4 Free 1 -> 1 free per 5 units
        }
        int paidUnits = qty - freeUnits;
        return paidUnits * unitPrice;
    }

    public static double calculateMemberDiscount(double netSubtotal, boolean isMember, double discRate) {
        if (isMember) {
            return netSubtotal * discRate;
        }
        return 0.0;
    }

    public static void displayInventory(String[] codes, String[] names, String[] cats, double[] prices, int[] stocks, int count) {
        System.out.println("\n--------------------------------------------------------------------------");
        System.out.printf("%-6s | %-20s | %-12s | %-10s | %-12s%n", "Code", "Product Name", "Category", "Price (RM)", "Stock");
        System.out.println("--------------------------------------------------------------------------");
        for (int i = 0; i < count; i++) {
            String alert = (stocks[i] <= 5) ? " [LOW]" : "";
            System.out.printf("%-6s | %-20s | %-12s | %10.2f | %3d%s%n",
                    codes[i], names[i], cats[i], prices[i], stocks[i], alert);
        }
        System.out.println("--------------------------------------------------------------------------");
    }

    public static void searchProducts(String[] codes, String[] names, String[] cats, double[] prices, int[] stocks, int count, String keyword) {
        boolean found = false;
        System.out.println("\nSearch Results for '" + keyword + "':");
        for (int i = 0; i < count; i++) {
            if (codes[i].toLowerCase().contains(keyword.toLowerCase())
                    || names[i].toLowerCase().contains(keyword.toLowerCase())) {
                System.out.printf("- %s | %s (%s) | RM %.2f | Stock: %d%n",
                        codes[i], names[i], cats[i], prices[i], stocks[i]);
                found = true;
            }
        }
        if (!found) {
            System.out.println("No matching products found.");
        }
    }

    public static boolean processCheckout(Scanner sc, int receiptNo, String[] prodCodes, String[] prodNames,
                                          String[] prodCategories, double[] prodPrices, int[] prodStocks, int productCount) {
        int[] cartProdIndex = new int[MAX_CART];
        int[] cartQuantities = new int[MAX_CART];
        double[] cartLineTotals = new double[MAX_CART];
        int cartCount = 0;

        System.out.println("\n--- Customer Checkout (Receipt #" + String.format("%04d", receiptNo) + ") ---");
        displayInventory(prodCodes, prodNames, prodCategories, prodPrices, prodStocks, productCount);

        while (cartCount < MAX_CART) {
            System.out.print("\nEnter Product Code to add (or type DONE to checkout): ");
            String targetCode = sc.nextLine().trim();

            if (targetCode.equalsIgnoreCase("DONE")) {
                break;
            }

            if (targetCode.isEmpty()) {
                System.out.println("Invalid input! Please enter a product code or type DONE.");
                continue;
            }

            int idx = findProductIndex(prodCodes, productCount, targetCode);
            if (idx == -1) {
                System.out.println("Error: Product code '" + targetCode + "' not found.");
            } else if (prodStocks[idx] <= 0) {
                System.out.println("Error: '" + prodNames[idx] + "' is out of stock (Stock = 0).");
            } else {
                System.out.println("Selected: " + prodNames[idx] + " (" + prodCategories[idx] + ") | Price: RM "
                        + String.format("%.2f", prodPrices[idx]) + " | Available Stock: " + prodStocks[idx]);
                int qty = readValidInt(sc, "Enter quantity to purchase (1 - " + prodStocks[idx] + "): ", 1, prodStocks[idx]);

                cartProdIndex[cartCount] = idx;
                cartQuantities[cartCount] = qty;
                cartLineTotals[cartCount] = calculateLineTotal(prodCategories[idx], prodPrices[idx], qty, BUY_X_THRESHOLD);
                prodStocks[idx] -= qty; // Immediate stock deduction
                cartCount++;

                System.out.println("Added to cart (" + cartCount + "/" + MAX_CART + " lines). Remaining stock for "
                        + prodCodes[idx] + ": " + prodStocks[idx]);
            }
        }

        if (cartCount == 0) {
            System.out.println("Checkout cancelled (no items purchased).");
            return false;
        }

        boolean isMember = readValidYesNo(sc, "\nIs customer a registered member? (Y/N): ");

        double grossSubtotal = 0.0;
        double netSubtotal = 0.0;
        for (int i = 0; i < cartCount; i++) {
            int pIdx = cartProdIndex[i];
            grossSubtotal += prodPrices[pIdx] * cartQuantities[i];
            netSubtotal += cartLineTotals[i];
        }

        double promoSavings = grossSubtotal - netSubtotal;
        double memberDiscount = calculateMemberDiscount(netSubtotal, isMember, MEMBER_DISC_RATE);
        double taxableAmount = netSubtotal - memberDiscount;
        double sstAmount = taxableAmount * SST_RATE;
        double grandTotal = taxableAmount + sstAmount;

        String receiptText = buildReceiptString(receiptNo, prodCodes, prodNames, prodCategories, prodPrices,
                cartProdIndex, cartQuantities, cartLineTotals, cartCount,
                isMember, netSubtotal, promoSavings, memberDiscount, taxableAmount, sstAmount, grandTotal);

        System.out.println(receiptText);
        writeReceiptToFile(RECEIPT_FILE, receiptText);
        return true;
    }

    public static String buildReceiptString(int receiptNo, String[] codes, String[] names, String[] cats, double[] prices,
                                            int[] cartIdx, int[] cartQty, double[] lineTotals, int cartCount,
                                            boolean isMember, double netSub, double promoSavings, double disc,
                                            double taxable, double sst, double total) {
        StringBuilder sb = new StringBuilder();
        sb.append("\n======================================================================\n");
        sb.append("                SHOPLITE KIOSK - OFFICIAL RECEIPT\n");
        sb.append("     Matric: S76957 | P1 = ").append(P1).append(" (12% Disc) | P2 = ").append(P2).append(" (Buy 4 Free 1)\n");
        sb.append("======================================================================\n");
        sb.append(String.format("Receipt No : #%04d%n", receiptNo));
        sb.append("Member     : ").append(isMember ? "YES (12% Discount Applied)" : "NO").append("\n");
        sb.append("----------------------------------------------------------------------\n");
        sb.append(String.format("%-6s %-20s %-12s %5s %8s %11s%n", "Code", "Item Name", "Category", "Qty", "Price", "Line Total"));
        sb.append("----------------------------------------------------------------------\n");

        for (int i = 0; i < cartCount; i++) {
            int idx = cartIdx[i];
            sb.append(String.format("%-6s %-20s %-12s %5d %8.2f %11.2f%n",
                    codes[idx], names[idx], cats[idx], cartQty[i], prices[idx], lineTotals[i]));
            if (cats[idx].equalsIgnoreCase(PROMO_CATEGORY) && cartQty[i] >= (BUY_X_THRESHOLD + 1)) {
                int freeUnits = cartQty[i] / (BUY_X_THRESHOLD + 1);
                double saved = freeUnits * prices[idx];
                sb.append(String.format("       * Promo Applied: Buy 4 Free 1 (%d Free Unit = -RM %.2f)%n", freeUnits, saved));
            }
        }

        sb.append("----------------------------------------------------------------------\n");
        if (promoSavings > 0) {
            sb.append(String.format("Promotional Savings (Buy 4 Free 1) : -RM %8.2f%n", promoSavings));
        }
        sb.append(String.format("Net Subtotal (After Promo)         :  RM %8.2f%n", netSub));
        sb.append(String.format("Member Discount (12%%)              : -RM %8.2f%n", disc));
        sb.append(String.format("Taxable Subtotal                   :  RM %8.2f%n", taxable));
        sb.append(String.format("Sales & Service Tax (6%%)           : +RM %8.2f%n", sst));
        sb.append("----------------------------------------------------------------------\n");
        sb.append(String.format("GRAND TOTAL                        :  RM %8.2f%n", total));
        sb.append("======================================================================\n");
        sb.append("            Thank you for shopping at ShopLite Kiosk!\n");
        sb.append("======================================================================\n");
        return sb.toString();
    }

    public static void writeReceiptToFile(String filename, String content) {
        File outFile = new File(filename);
        try (PrintWriter writer = new PrintWriter(outFile)) {
            writer.print(content.trim());
            System.out.println("Receipt saved to file: " + outFile.getAbsolutePath());
        } catch (FileNotFoundException e) {
            System.out.println("Error: Unable to write receipt file '" + filename + "' (" + e.getMessage() + ").");
        }
    }
}