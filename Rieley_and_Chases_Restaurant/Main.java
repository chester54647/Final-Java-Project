import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Scanner;

public class Main {
    private static final String RESTAURANT_NAME = "Rieley and Chase's Restaurant";
    private static final MenuItem[] MENU = {
        new MenuItem("Cheeseburger", "Food", 899),
        new MenuItem("Chicken Wrap", "Food", 949),
        new MenuItem("Fish & Chips", "Food", 1299),
        new MenuItem("Poutine", "Food", 749),
        new MenuItem("Fries", "Food", 399),
        new MenuItem("Brownie", "Food", 325),
        new MenuItem("Soft Drink", "Drink", 249),
        new MenuItem("Iced Tea", "Drink", 279),
        new MenuItem("Coffee", "Drink", 219),
        new MenuItem("Milkshake", "Drink", 499)
    };

    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        ArrayList<Order> completedOrders = new ArrayList<>();
        Order currentOrder = new Order();

        System.out.println("Welcome to " + RESTAURANT_NAME + "!");
        while (true) {
            printOptions();
            int choice = readNumber(input, "Choose an option: ", 0, 7);
            if (choice <= 0) {
                break;
            }

            switch (choice) {
                case 1:
                    printFoodMenu();
                    break;
                case 2:
                    addItem(input, currentOrder);
                    break;
                case 3:
                    removeItem(input, currentOrder);
                    break;
                case 4:
                    changeQuantity(input, currentOrder);
                    break;
                case 5:
                    if (hasItems(currentOrder)) {
                        System.out.println("\nCurrent Order");
                        printOrder(currentOrder);
                    }
                    break;
                case 6:
                    if (hasItems(currentOrder)) {
                        completedOrders.add(currentOrder);
                        printReceipt(currentOrder, completedOrders.size());
                        currentOrder = new Order();
                    }
                    break;
                case 7:
                    printSalesSummary(completedOrders);
                    break;
            }
        }

        System.out.println("Goodbye!");
        input.close();
    }

    private static void printOptions() {
        System.out.println("\nRestaurant Ordering System");
        System.out.println("1. View menu");
        System.out.println("2. Add an item");
        System.out.println("3. Remove an item");
        System.out.println("4. Change a quantity");
        System.out.println("5. View current order");
        System.out.println("6. Check out and print receipt");
        System.out.println("7. View session sales");
        System.out.println("0. Exit");
    }

    private static void printFoodMenu() {
        System.out.println("\n--- MENU ---");
        String currentCategory = "";
        for (int i = 0; i < MENU.length; i++) {
            MenuItem item = MENU[i];
            if (!item.getCategory().equals(currentCategory)) {
                currentCategory = item.getCategory();
                System.out.println("[" + currentCategory + "]");
            }
            System.out.printf("%2d. %-16s %s%n", i + 1, item.getName(), money(item.getPriceInCents()));
        }
    }

    private static void addItem(Scanner input, Order order) {
        printFoodMenu();
        int choice = readNumber(input, "Menu item (0 to go back): ", 0, MENU.length);
        if (choice <= 0) {
            return;
        }

        int quantity = readNumber(input, "Quantity (0 to go back): ", 0, Order.MAX_QUANTITY);
        if (quantity <= 0) {
            return;
        }

        if (order.addItem(MENU[choice - 1], quantity)) {
            System.out.println("Item added to the order.");
        } else {
            System.out.println("An order can have up to " + Order.MAX_QUANTITY + " of each item.");
        }
    }

    private static void removeItem(Scanner input, Order order) {
        int choice = chooseOrderLine(input, order);
        if (choice > 0) {
            order.removeItem(choice - 1);
            System.out.println("Item removed from the order.");
        }
    }

    private static void changeQuantity(Scanner input, Order order) {
        int choice = chooseOrderLine(input, order);
        if (choice <= 0) {
            return;
        }

        int quantity = readNumber(input, "New quantity (0 to go back): ", 0, Order.MAX_QUANTITY);
        if (quantity > 0) {
            order.changeQuantity(choice - 1, quantity);
            System.out.println("Quantity updated.");
        }
    }

    private static int chooseOrderLine(Scanner input, Order order) {
        if (!hasItems(order)) {
            return 0;
        }

        System.out.println("\nCurrent Order");
        printOrderLines(order);
        return readNumber(input, "Order item (0 to go back): ", 0, order.getLineCount());
    }

    private static boolean hasItems(Order order) {
        if (order.isEmpty()) {
            System.out.println("The current order is empty.");
            return false;
        }
        return true;
    }

    private static void printOrderLines(Order order) {
        for (int i = 0; i < order.getLineCount(); i++) {
            OrderItem line = order.getLine(i);
            MenuItem item = line.getMenuItem();
            System.out.printf("%d. %-16s x%-2d at %6s = %s%n", i + 1, item.getName(),
                    line.getQuantity(), money(item.getPriceInCents()), money(line.getTotalInCents()));
        }
    }

    private static void printOrder(Order order) {
        printOrderLines(order);
        System.out.println("Subtotal: " + money(order.getSubtotalInCents()));
        System.out.println("Tax (" + Order.TAX_PERCENT + "%): " + money(order.getTaxInCents()));
        System.out.println("Total: " + money(order.getTotalInCents()));
    }

    private static void printReceipt(Order order, int orderNumber) {
        String border = "+--------------------------------------------+";
        String textRow = "| %-42s |%n";
        String amountRow = "| %-32s %9s |%n";
        DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("MMM d, uuuu 'at' h:mm a", Locale.CANADA);
        String checkoutTime = LocalDateTime.now().format(dateFormat);

        System.out.println();
        System.out.println(border);
        System.out.printf(textRow, RESTAURANT_NAME);
        System.out.printf(textRow, "SALES RECEIPT");
        System.out.printf(textRow, "Order #" + orderNumber);
        System.out.printf(textRow, checkoutTime);
        System.out.println(border);
        System.out.printf("| %-18s %3s %9s %9s |%n", "Item", "Qty", "Each", "Total");

        int itemCount = 0;
        for (int i = 0; i < order.getLineCount(); i++) {
            OrderItem line = order.getLine(i);
            MenuItem item = line.getMenuItem();
            int quantity = line.getQuantity();
            itemCount += quantity;
            System.out.printf("| %-18s %3d %9s %9s |%n", item.getName(), quantity,
                    money(item.getPriceInCents()), money(line.getTotalInCents()));
        }

        System.out.println(border);
        System.out.printf(amountRow, "Items", itemCount);
        System.out.printf(amountRow, "Subtotal", money(order.getSubtotalInCents()));
        System.out.printf(amountRow, "Tax (" + Order.TAX_PERCENT + "%)", money(order.getTaxInCents()));
        System.out.printf(amountRow, "TOTAL (CAD)", money(order.getTotalInCents()));
        System.out.println(border);
        System.out.printf(textRow, "Thank you for dining with us!");
        System.out.println(border);
    }

    private static void printSalesSummary(ArrayList<Order> completedOrders) {
        long foodSales = 0;
        long drinkSales = 0;
        long subtotal = 0;
        long tax = 0;
        for (Order order : completedOrders) {
            foodSales += order.getCategorySubtotalInCents("Food");
            drinkSales += order.getCategorySubtotalInCents("Drink");
            subtotal += order.getSubtotalInCents();
            tax += order.getTaxInCents();
        }

        System.out.println("\nSession Sales");
        System.out.println("Completed orders: " + completedOrders.size());
        System.out.println("Food sales (gross): " + money(foodSales));
        System.out.println("Drink sales (gross): " + money(drinkSales));
        System.out.println("Sales before tax: " + money(subtotal));
        System.out.println("Tax collected: " + money(tax));
        System.out.println("Total collected: " + money(subtotal + tax));
    }

    private static int readNumber(Scanner input, String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            if (!input.hasNextLine()) {
                return -1;
            }

            String entry = input.nextLine().trim();
            try {
                int number = Integer.parseInt(entry);
                if (number >= min && number <= max) {
                    return number;
                }
            } catch (NumberFormatException e) {
                // Show the same message for non-numbers and out-of-range numbers.
            }
            System.out.printf("Enter a whole number from %d to %d.%n", min, max);
        }
    }

    private static String money(long cents) {
        return String.format(Locale.CANADA, "$%d.%02d", cents / 100, cents % 100);
    }
}