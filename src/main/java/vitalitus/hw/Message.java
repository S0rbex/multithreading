package vitalitus.hw;

class Message {
    CommandType type;
    String productName;
    String groupName;
    int quantity;
    double price;
    String responseStatus;


    public Message(CommandType type, String productName, int quantity) {
        this.type = type;
        this.productName = productName;
        this.quantity = quantity;
    }

    @Override
    public String toString() {
        return "Message{" + "type=" + type + ", product='" + productName + '\'' +
                ", qty=" + quantity + ", status='" + responseStatus + '\'' + '}';
    }
}
