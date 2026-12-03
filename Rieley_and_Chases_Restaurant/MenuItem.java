public class MenuItem {
    private final String name;
    private final String category;
    private final int priceInCents;

    public MenuItem(String name, String category, int priceInCents) {
        this.name = name;
        this.category = category;
        this.priceInCents = priceInCents;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public int getPriceInCents() {
        return priceInCents;
    }
}
