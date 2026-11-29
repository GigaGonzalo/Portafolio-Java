import java.util.Scanner;
import java.lang.Math;

public class SecretNumber{

    static Scanner scan = new Scanner(System.in);

    public static void main(String[] args){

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
                    playSecretNumber();
                    break;
                case 0:
                    System.out.print("Exiting....");
                    scan.close();
                    break;
                default:
                    System.out.println("Invalid option! ");
                    break;
            }

        }while(opc != 0);


    }

    public static void playSecretNumber(){

        boolean is_end = false;
        int attempts = 5;
        int act_attempt = 0;
        int number;
        int magic_number = (int)(Math.random()*100);

        System.out.println(magic_number);

        System.out.println("You have 5 attempts to guess the secret number");
        System.out.println("Good Luck!");

        do{
            System.out.println("Attempt " + (act_attempt +1));
            System.out.print("Enter your number : ");
            number = scan.nextInt();

            if(number < magic_number){
                System.out.println("Too low");
                act_attempt++;
            }
            if (number > magic_number) {
                System.out.println("Too high");
                act_attempt++;
            }

            if(number == magic_number){
                System.out.println("VICTORY! Correct number!");
                is_end = true;

            }
            if(act_attempt == attempts){
                System.out.println("FAILED! Try again!");
                is_end= true;
            }

        }while(!is_end);

    }

}
