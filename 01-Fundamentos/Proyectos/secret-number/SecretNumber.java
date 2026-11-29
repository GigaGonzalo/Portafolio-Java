import java.util.Scanner;

public class SecretNumber{

    static Scanner scan = new Scanner(System.in);

    public static void main(String[] args){

        int attemps = 5;
        int act_attemp = 0;
        int opc = 0;

        do{

            System.out.println("Welcome Player");
            System.out.println("1. Play Secret Number");
            System.out.println("0. Exit");
            System.out.print("Choose an option:  ");

            opc = scan.nextInt();
            scan.nextLine();

            switch (opc){
                case 1:

                case 0:
                    System.out.print("Exiting....");
                    break;
                default:
                    System.out.println("Invalid option! ");
                    break;
            }


            //System.out.println("You have 5 attemps to guess the secret number");
            System.out.println("Good Luck!");



        }while(opc != 0 || act_attemp == 5);


    }

}
