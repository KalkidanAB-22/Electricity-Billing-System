import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Scanner;

// Main class that controls user input and bill generation
public class ElectricBillingSystem {

    public static void main(String[] args) {

        // Scanner is used to take input from the user
        try (Scanner s = new Scanner(System.in)) {

            System.out.println("Ethiopian Electric Utility");
            System.out.println("Electricity Billing System");
            System.out.println("----------------------------------");

            // Taking customer information
            System.out.print("Customer Name: ");
            String name = s.nextLine();

            System.out.print("Customer ID: ");
            String id = s.nextLine();

            System.out.print("Account Number: ");
            String acc = s.nextLine();

            System.out.print("Address: ");
            String addr = s.nextLine();

            System.out.print("Meter Number: ");
            String meter = s.nextLine();

            // Taking meter readings
            System.out.print("\nPrevious Reading (kWh): ");
            double prev = s.nextDouble();

            System.out.print("Current Reading (kWh): ");
            double curr = s.nextDouble();

            s.nextLine(); // clears input buffer
            System.out.print("Reading Date (DD/MM/YYYY): ");
            String date = s.nextLine();

            // Simple validation to avoid wrong readings
            if (curr < prev) {
                System.out.println("\nError: Current reading cannot be less than previous reading.");
                return;
            }

            // Creating ElectricityBill object and displaying the bill
            ElectricityBill bill = new ElectricityBill(
                    name, id, acc, addr, meter, prev, curr, curr - prev, date
            );
            bill.displayBill();
        }
    }
}

// This class handles bill calculation and display
class ElectricityBill {

    // Customer and meter details
    private String name, id, acc, addr, meter, date;
    private double prev, curr, units;

    // Tariff rates and limits
    private static final double[] RATES = {0.50, 0.75, 1.00, 1.25};
    private static final double[] LIMITS = {50, 100, 200, Double.MAX_VALUE};

    private static final double SERVICE_CHARGE = 15.0;
    private static final double VAT_RATE = 0.15;

    // Constructor to initialize all values
    public ElectricityBill(String n, String i, String a, String ad, String m,
                           double p, double c, double u, String d) {
        name = n;
        id = i;
        acc = a;
        addr = ad;
        meter = m;
        prev = p;
        curr = c;
        units = u;
        date = d;
    }

    // Method to calculate energy charge based on usage
    private double calculateEnergyCharge() {
        double charge = 0;
        double remainingUnits = units;

        for (int i = 0; i < RATES.length && remainingUnits > 0; i++) {
            double tierUnits;

            if (i == 0) {
                tierUnits = Math.min(remainingUnits, LIMITS[i]);
            } else {
                tierUnits = Math.min(remainingUnits, LIMITS[i] - LIMITS[i - 1]);
            }

            charge += tierUnits * RATES[i];
            remainingUnits -= tierUnits;
        }
        return charge;
    }

    // Method to display the final bill
    public void displayBill() {

        double energyCharge = calculateEnergyCharge();
        double subtotal = energyCharge + SERVICE_CHARGE;
        double vatAmount = subtotal * VAT_RATE;
        double totalAmount = subtotal + vatAmount;

        String billDate = new SimpleDateFormat("dd/MM/yyyy").format(new Date());

        System.out.println("\n----------------------------------");
        System.out.println("Electricity Bill");
        System.out.println("----------------------------------");

        System.out.println("Bill Date   : " + billDate);
        System.out.println("Reading Date: " + date);

        System.out.println("\nCustomer Information");
        System.out.println("----------------------------------");
        System.out.println("Name          : " + name);
        System.out.println("Customer ID   : " + id);
        System.out.println("Account No    : " + acc);
        System.out.println("Address       : " + addr);
        System.out.println("Meter Number  : " + meter);

        System.out.println("\nMeter Details");
        System.out.println("----------------------------------");
        System.out.printf("Previous Reading : %.2f kWh\n", prev);
        System.out.printf("Current Reading  : %.2f kWh\n", curr);
        System.out.printf("Units Consumed   : %.2f kWh\n", units);

        System.out.println("\nBilling Summary");
        System.out.println("----------------------------------");
        System.out.printf("Energy Charge  : %.2f Birr\n", energyCharge);
        System.out.printf("Service Charge : %.2f Birr\n", SERVICE_CHARGE);
        System.out.printf("VAT (15%%)      : %.2f Birr\n", vatAmount);
        System.out.println("----------------------------------");
        System.out.printf("Total Amount   : %.2f Birr\n", totalAmount);

        System.out.println("\nThank you for using Ethiopian Electric Utility.");
        System.out.println("For help call: 955");
    }
}
