package main;

public class Client {
    private String businessId; // לפחות 5 ספרות
    private String businessName;
    private int sunglassesQuantity;
    private int beltQuantity;
    private int scarfQuantity;

    public Client(String businessId, String businessName) {
        this.businessId = businessId;
        this.businessName = businessName;
        this.sunglassesQuantity = 0;
        this.beltQuantity = 0;
        this.scarfQuantity = 0;
    }

    public String getBusinessId() {
        return businessId;
    }

    public String getBusinessName() {
        return businessName;
    }

    public synchronized void updateQuantity(String item, int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be positive");
        switch (item.toLowerCase()) {
            case "sunglasses" -> sunglassesQuantity += quantity;
            case "belt" -> beltQuantity += quantity;
            case "scarf" -> scarfQuantity += quantity;
            default -> throw new IllegalArgumentException("Invalid item type");
        }
    }

    public String getInventory() {
        return "Business ID: " + businessId +
               "\nBusiness Name: " + businessName +
               "\nSunglasses: " + sunglassesQuantity +
               "\nBelts: " + beltQuantity +
               "\nScarves: " + scarfQuantity;
    }
}
