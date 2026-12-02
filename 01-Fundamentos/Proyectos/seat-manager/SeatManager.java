
import java.util.Scanner;

public class SeatManager {

    private static Scanner scan = new Scanner(System.in);
    private static String[][] seatMap = new String[6][5];
    private static int IDEmployee = 1001, hall = 01;

    public static void main(String[] args){

        mainMenu();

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
            scan.nextLine();

            switch(opc){
                case 1:
                    viewMap();
                    break;
                case 2:
                    //reserveSeat();
                    break;
                case 3:
                    //releaseSeat();
                    break;
                case 0:
                    System.out.println("Exiting...");
                     scan.close();
                default:
                    System.out.println("Invalid option!");
                    break;
            }

        }while(opc != 0);
    }

    public static void viewMap(){
        for(String[] row : seatMap){

            for(int i = 0; i < row.length; i++){
                if(row[i] != null){
                    System.out.print("[" + row[i] + "]" + "  ");
                } else if(row[i]==null){
                    row[i] = "O";
                    System.out.print("[" + row[i] + "]" + "  ");
                }
            }
            System.out.println();
        }
        scan.nextLine();
    }

}
