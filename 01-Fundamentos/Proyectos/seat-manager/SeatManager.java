
import java.util.Scanner;

public class SeatManager {

    private static Scanner scan = new Scanner(System.in);
    private static String[][] seatMap = new String[6][5];
    private static String[][] setupMap = {{"  ", "  1  ","  2  ","  3  ","  4  ","  5  "},{" A "},{" B "},{" C "},{" D "},{" E "}};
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

        for(int i = 0; i<seatMap.length; i++){

            for(int j = 0; j < setupMap[i].length; j++){

                System.out.print(setupMap[i][j]);

            }
            for(int k = 0; k < seatMap[i].length; k++){

                if(i == 0){
                    break;
                }
                if(seatMap[i-1][k] != null){
                    System.out.print("[" + seatMap[i-1][k]+ "]" + "  ");
                } else if(seatMap[i-1][k] == null){
                    seatMap[i-1][k] = "O";
                    System.out.print("[" + seatMap[i-1][k]+ "]" + "  ");
                }

            }

        System.out.println();


        }
        scan.nextLine();
    }

}
