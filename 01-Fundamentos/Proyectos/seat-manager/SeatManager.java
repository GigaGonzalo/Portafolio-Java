
import java.util.Scanner;

public class SeatManager {

    private static Scanner scan = new Scanner(System.in);
    private static String[][] seatMap = new String[6][5];
    private static int IDEmployee = 1001, hall = 01;

    public static void main(String[] args){



    }

    public static void mainMenu(){
        int opc = 0;

        do{
            System.out.println("Seat Manager");
            System.out.println("Walcome Employee " + IDEmployee);
            System.out.println("Managing the hall " + hall);

            System.out.println("1. View Seat Map");
            System.out.println("2. Reserve seat");
            System.out.println("3. Release seat");
            System.out.println("0. Exit");


            System.out.print("Choose an option ");
            opc =scan.nextInt();

            switch(opc){
                case 1:
                    //viewMap();
                case 2:
                    //reserveSeat();
                case 3:
                    //releaseSeat();
                case 0:
                    //System.out.println("Exiting...");
                    //scan.close();
                default:
                    System.out.println("Invalid option!");
            }

        }while(opc != 0);
    }

}
