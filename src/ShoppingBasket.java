import java.util.HashSet;
import java.util.Set;

public class ShoppingBasket {
    private String name;
    private Set<ShoppingItem> items;

    public ShoppingBasket(String name) {
        this.name = name;
        this.items = new HashSet<ShoppingItem>();
    }

    public String getName() {
        return name;
    }

    public ShoppingItem searchItem(String itemName) {
        for (ShoppingItem item : items) {
            if (item.getName().equals(itemName)) {
                return item;
            }
        }

        return null;
    }

    public boolean addItem(String itemName, double price, int quantity) {
        ShoppingItem existingItem = searchItem(itemName);

        if (existingItem != null) {
            return false;
        }

        ShoppingItem item = new ShoppingItem(itemName, price, quantity);
        items.add(item);

        return true;
    }

    public Set<ShoppingItem> getAllItems() {
        return items;
    }
}