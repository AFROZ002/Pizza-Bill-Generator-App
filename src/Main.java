import java.util.*;
import java.text.DecimalFormat;

enum Size {
    SMALL(0.9), MEDIUM(1.0), LARGE(1.2);
    private double multiplier;
    Size(double m){ this.multiplier = m; }
    public double getMultiplier(){ return multiplier; }
}

enum Topping {
    EXTRA_CHEESE(30),
    PEPPERONI(50),
    MUSHROOMS(25),
    OLIVES(20),
    ONIONS(15),
    JALAPENOS(20);

    private final double price;
    Topping(double p){ this.price = p; }
    public double getPrice(){ return price; }
}

class Pizza {
    private String name;
    private double basePrice;
    public Pizza(String name, double basePrice){
        this.name = name; this.basePrice = basePrice;
    }
    public String getName(){ return name; }
    public double getBasePrice(){ return basePrice; }
    @Override
    public String toString(){ return name + " (₹" + basePrice + ")"; }
}

class OrderItem {
    private Pizza pizza;
    private Size size;
    private List<Topping> toppings;
    private int quantity;
    public OrderItem(Pizza pizza, Size size, List<Topping> toppings, int qty){
        this.pizza = pizza; this.size = size;
        this.toppings = toppings == null ? new ArrayList<>() : toppings;
        this.quantity = Math.max(1, qty);
    }
    public double getItemPriceSingle(){
        double price = pizza.getBasePrice() * size.getMultiplier();
        for(Topping t : toppings) price += t.getPrice();
        return price;
    }
    public double getTotalPrice(){
        return getItemPriceSingle() * quantity;
    }
    @Override
    public String toString(){
        StringBuilder sb = new StringBuilder();
        sb.append(quantity).append(" x ").append(pizza.getName())
                .append("[").append(size.name()).append("]");
        if(!toppings.isEmpty()){
            sb.append(" Toppings: ");
            for(int i=0;i<toppings.size();i++){
                sb.append(toppings.get(i).name());
                if(i<toppings.size()-1) sb.append(", ");
            }
        }
        sb.append(" -> ₹").append(round(getTotalPrice()));
        return sb.toString();
    }
    private String round(double v){
        DecimalFormat df = new DecimalFormat("#.##");
        return df.format(v);
    }
}

class Order {
    private List<OrderItem> items = new ArrayList<>();
    private double taxRate = 0.05; // 5% tax
    private double discount = 0.0; // flat discount or percent logic possible
    public void addItem(OrderItem it){ items.add(it); }
    public List<OrderItem> getItems(){ return items; }
    public double getSubtotal(){
        double s = 0;
        for(OrderItem it: items) s += it.getTotalPrice();
        return s;
    }
    public double getTax(){ return getSubtotal() * taxRate; }
    public double getDiscount(){ return discount; } // keep 0 or set via setter
    public double getTotal(){ return getSubtotal() + getTax() - getDiscount(); }
    public void setDiscount(double d){ discount = d; }
}

public class Main {
    private static Scanner sc = new Scanner(System.in);
    private static DecimalFormat df = new DecimalFormat("#.##");
    public static void main(String[] args){
        List<Pizza> menu = seedMenu();
        System.out.println("=== Welcome to Pizza Bill Generator ===");

        Order order = new Order();

        boolean ordering = true;
        while(ordering){
            System.out.println("\nMenu:");
            for(int i=0;i<menu.size();i++){
                System.out.println((i+1)+". " + menu.get(i));
            }
            System.out.print("Choose pizza (number) or 0 to finish: ");
            int choice = readInt();
            if(choice == 0) break;
            if(choice < 1 || choice > menu.size()){
                System.out.println("Invalid choice, try again."); continue;
            }
            Pizza chosen = menu.get(choice-1);

            System.out.println("Choose size: 1.SMALL 2.MEDIUM 3.LARGE");
            int s = readInt();
            Size size = Size.MEDIUM;
            if(s==1) size = Size.SMALL;
            else if(s==3) size = Size.LARGE;

            List<Topping> chosenToppings = new ArrayList<>();
            System.out.println("Available Toppings:");
            Topping[] allTops = Topping.values();
            for(int i=0;i<allTops.length;i++){
                System.out.println((i+1)+". " + allTops[i].name() + " (₹" + allTops[i].getPrice() + ")");
            }
            System.out.println("Enter topping numbers separated by comma (or 0 for none): ");
            sc.nextLine(); // consume newline
            String topsLine = sc.nextLine().trim();
            if(!topsLine.equals("0") && !topsLine.isEmpty()){
                String[] parts = topsLine.split(",");
                for(String p : parts){
                    try{
                        int idx = Integer.parseInt(p.trim());
                        if(idx>=1 && idx<=allTops.length) chosenToppings.add(allTops[idx-1]);
                    }catch(Exception ex){}
                }
            }

            System.out.print("Enter quantity: ");
            int qty = readInt();
            OrderItem item = new OrderItem(chosen, size, chosenToppings, qty);
            order.addItem(item);
            System.out.println("Added: " + item);

            System.out.print("Add more? (y/n): ");
            String yn = sc.next();
            if(!yn.equalsIgnoreCase("y")) ordering = false;
        }

        // Optionally set a discount (example)
        System.out.print("\nApply discount amount (flat rupees) or 0: ");
        double disc = readDouble();
        order.setDiscount(disc);

        printBill(order);
        System.out.println("Thank you! Order placed.");
    }

    private static List<Pizza> seedMenu(){
        List<Pizza> m = new ArrayList<>();
        m.add(new Pizza("Margherita", 200));
        m.add(new Pizza("Farmhouse", 300));
        m.add(new Pizza("Pepperoni", 350));
        m.add(new Pizza("Veggie Delight", 280));
        return m;
    }

    private static int readInt(){
        while(!sc.hasNextInt()){
            sc.next(); System.out.print("Enter number: ");
        }
        return sc.nextInt();
    }

    private static double readDouble(){
        while(!sc.hasNextDouble()){
            sc.next(); System.out.print("Enter number: ");
        }
        return sc.nextDouble();
    }

    private static void printBill(Order order){
        System.out.println("\n====== YOUR BILL ======");
        for(OrderItem oi : order.getItems()){
            System.out.println(oi);
        }
        double subtotal = order.getSubtotal();
        double tax = order.getTax();
        double disc = order.getDiscount();
        double total = order.getTotal();
        System.out.println("-----------------------");
        System.out.println("Subtotal: ₹" + df.format(subtotal));
        System.out.println("Tax (5%): ₹" + df.format(tax));
        System.out.println("Discount: -₹" + df.format(disc));
        System.out.println("Grand Total: ₹" + df.format(total));
        System.out.println("=======================");
    }
}
