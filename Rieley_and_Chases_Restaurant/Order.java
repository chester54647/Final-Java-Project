import java.util.ArrayList;

public class Order {
    public static final int TAX_PERCENT = 15;
    public static final int MAX_QUANTITY = 99;

    private final ArrayList<OrderItem> items = new ArrayList<>();

    public boolean addItem(MenuItem menuItem, int quantity) {
        for (OrderItem item : items) {
            if (item.getMenuItem() == menuItem) {
                int newQuantity = item.getQuantity() + quantity;
                if (newQuantity > MAX_QUANTITY) {
                    return false;
                }
                item.setQuantity(newQuantity);
                return true;
            }
        }

        items.add(new OrderItem(menuItem, quantity));
        return true;
    }

    public void removeItem(int index) {
        items.remove(index);
    }

    public void changeQuantity(int index, int quantity) {
        items.get(index).setQuantity(quantity);
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public int getLineCount() {
        return items.size();
    }

    public OrderItem getLine(int index) {
        return items.get(index);
    }

    public int getSubtotalInCents() {
        int subtotal = 0;
        for (OrderItem item : items) {
            subtotal += item.getTotalInCents();
        }
        return subtotal;
    }

    public int getTaxInCents() {
        // Adding 50 before dividing rounds the tax to the nearest cent.
        return (getSubtotalInCents() * TAX_PERCENT + 50) / 100;
    }

    public int getTotalInCents() {
        return getSubtotalInCents() + getTaxInCents();
    }

    public int getCategorySubtotalInCents(String category) {
        int total = 0;
        for (OrderItem item : items) {
            if (item.getMenuItem().getCategory().equalsIgnoreCase(category)) {
                total += item.getTotalInCents();
            }
        }
        return total;
    }
}