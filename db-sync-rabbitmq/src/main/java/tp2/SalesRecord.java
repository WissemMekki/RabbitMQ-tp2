package tp2;

public class SalesRecord {

    private String saleDate;
    private String product;
    private int    qty;
    private double cost;
    private double amt;
    private double tax;
    private double total;

    public SalesRecord(String saleDate, String product, int qty,
                       double cost, double amt, double tax, double total) {
        this.saleDate = saleDate;
        this.product  = product;
        this.qty      = qty;
        this.cost     = cost;
        this.amt      = amt;
        this.tax      = tax;
        this.total    = total;
    }

    // pipe-delimited string sent as the RabbitMQ message body
    public String toMessage() {
        return saleDate + "|" + product + "|" + qty + "|"
             + cost + "|" + amt + "|" + tax + "|" + total;
    }

    public static SalesRecord fromMessage(String message) {
        String[] p = message.split("\\|");
        return new SalesRecord(
            p[0], p[1],
            Integer.parseInt(p[2]),
            Double.parseDouble(p[3]),
            Double.parseDouble(p[4]),
            Double.parseDouble(p[5]),
            Double.parseDouble(p[6])
        );
    }

    public String getSaleDate() { return saleDate; }
    public String getProduct()  { return product;  }
    public int    getQty()      { return qty;      }
    public double getCost()     { return cost;     }
    public double getAmt()      { return amt;      }
    public double getTax()      { return tax;      }
    public double getTotal()    { return total;    }
}
