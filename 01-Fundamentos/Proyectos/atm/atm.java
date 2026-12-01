import java.util.Arrays;
import java.util.Scanner;

public class atm {

    private static double balance = 1980.50;
    private static String nameUser = "Juan Perez";
    public static String[] recordSession = new String[10];

    public static Scanner scan = new Scanner(System.in);

    public static void main(String[] args){

        mainMenu();

    }

    public static void mainMenu(){

        int opc = 0;

        do{

            System.out.println("---------ATM---------");
            System.out.println("Welcome back " + nameUser);

            System.out.println("Current balance: " + balance);

            System.out.println("Choose an operation");
            System.out.println("1. Transfer");
            System.out.println("2. Deposit");
            System.out.println("3. Consult record of operations");
            System.out.println("0. Exit");

            opc = scan.nextInt();
            scan.nextLine();

            switch(opc){

                case 1:
                    transferBalance();
                    break;
                case 2:
                    depositBalance();
                    break;
                case 3:
                    consultRecordSession();
                    break;
                case 0:
                    System.out.println("Exiting...");
                    scan.close();
                    break;

                default:
                    System.out.println("Invalid Option!");
                    break;
            }

        }while(opc != 0);

    }

    public static boolean verifyBalance(double amnt){
        if(amnt > 0) {
            if (amnt <= balance) {
                return true;
            } else {
                return false;
            }
        }
        System.out.println("Incorrect amount! Without negative numbers");
        System.out.println("Press Enter to return to main menu");
        scan.nextLine();
        mainMenu();
        return false;

    }

    public static void transferBalance(){

        System.out.print("Enter the amount : ");
        double amnt = scan.nextDouble();
        scan.nextLine();

        if(verifyBalance(amnt)){

            balance -= amnt;

            addMovementSession(amnt, "-");

            System.out.println("Transfer Completed!");
            System.out.println("Your new balance is " + balance);

            System.out.println("Press Enter to return to main menu");
            scan.nextLine();

        }
        else{

            System.out.println("Amount exceeds your current balance");
            System.out.println("Press Enter to return to main menu");
            scan.nextLine();

        }
    }

    public static void depositBalance(){

        System.out.print("Enter the amount : ");
        double amnt = scan.nextDouble();
        scan.nextLine();

        balance += amnt;

        addMovementSession(amnt, "+");

        System.out.println("Deposit Completed!");
        System.out.println("Your new balance is " + balance);

        System.out.println("Press Enter to return to main menu");
        scan.nextLine();
    }

    public static void consultRecordSession(){

        int nullCount = 0;

        System.out.println("Session Activity");

        for(String mov : recordSession){

            if(mov != null) {
                if (mov.startsWith("+")) {
                    System.out.println("Deposit: " + mov.replace('+', '$'));
                } else {
                    System.out.println("Transfer: " + mov.replace('-', '$'));
                }
            }
            else{
                nullCount++;
            }
        }
        if(nullCount == recordSession.length){
            System.out.println("Without movement in actual session");
        }

        System.out.println("Press Enter to return to main menu");
        scan.nextLine();

    }

    public static void addMovementSession(double amount, String operator){

        int notNull = 0;

        for(int i = 0;i <recordSession.length;i++){
            if(recordSession[i]==null){
                recordSession[i] = operator  + amount;
                break;
            }
            else {
                notNull++;
            }
        }
        if(notNull == recordSession.length){
            for(int i = 0; i < recordSession.length - 2; i++){
                recordSession[recordSession.length-(i+1)] = recordSession[recordSession.length-(i+2)];
            }
            recordSession[0] = operator + amount;
        }
        System.out.println(Arrays.toString(recordSession));
    }


}
