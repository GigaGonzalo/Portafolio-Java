import java.util.Scanner;

public class atm {

    public static double balance = 1980.50;
    public static String nameUser = "Juan Perez";
    public static double[] recordSession;

    public static void main(String[] args){



    }

    public static void mainMenu(){

        int opc = 0;
        Scanner scan = new Scanner(System.in);

        do{

            System.out.println("---------ATM---------");
            System.out.println("Welcome back " + nameUser);

            System.out.println("Your balance is " + balance);

            System.out.println("Choose a operation");
            System.out.println("1. Transfer");
            System.out.println("2. Deposit");
            System.out.println("3. Consult record of operations");
            System.out.println("0. Exit");

            opc = scan.nextInt();
            scan.nextLine();

            switch(opc){

                opc = verifyBalance(opc);

                case 1:
                    tranferBalance();
                case 2:
                    depositBalance();

                case 3:
                    consultRecordSession();
                case 0:
                    System.out.println("Exiting...");
                    scan.close();

                default:
            }

        }while(opc != 0);


    }


}
