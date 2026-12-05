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
            System.out.println("Welcome Employee " + IDEmployee);
            System.out.println("Managing hall " + hall);

            System.out.println();

            printMap();

            System.out.println();

            System.out.println("1. Reserve seat");
            System.out.println("2. Release seat");
            System.out.println("0. Exit");


            System.out.print("Choose an option: ");
            opc =scan.nextInt();
            scan.nextLine();

            switch(opc){
                case 1:
                    reserveSeat();
                    break;
                case 2:
                    releaseSeat();
                    break;
                case 0:
                    System.out.println("Exiting...");
                     scan.close();
                     break;
                default:
                    System.out.println("Invalid option!");
                    break;
            }

        }while(opc != 0);
    }

    public static void printMap(){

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
    }

    public static void reserveSeat(){

        printMap();

        System.out.println("Enter the seat position to reserve (e.g., A1):");
        String pos = scan.nextLine();
        pos = pos.toUpperCase().strip();

        int[] pos_seat = findSeat(pos);

        if(!seatMap[pos_seat[0]][pos_seat[1]].equals("X")){

            seatMap[pos_seat[0]][pos_seat[1]] = "X";

            printMap();

            System.out.println("Seat reserve successfully");
            System.out.println("Press Enter to return to main menu");
            scan.nextLine();
        } else if (seatMap[pos_seat[0]][pos_seat[1]].equals("X")) {

            System.out.println("Seat already reserved! Please choose another seat");
            System.out.println("Press Enter to return to main menu");
            scan.nextLine();
        }


    }

    public static void releaseSeat(){

        printMap();

        System.out.println("Enter position of seat to release (Example - A1):");
        String pos = scan.nextLine();
        pos = pos.toUpperCase().strip();

        int[] pos_seat = findSeat(pos);

        if(!seatMap[pos_seat[0]][pos_seat[1]].equals("O")){
            
            seatMap[pos_seat[0]][pos_seat[1]] = "O";

            printMap();

            System.out.println("Seat released successfully");
            System.out.println("Press Enter to return to main menu");
            scan.nextLine();
        } else if (seatMap[pos_seat[0]][pos_seat[1]].equals("O")) {

            System.out.println("Seat is already free! Please choose another seat");
            System.out.println("Press Enter to return to main menu");
            scan.nextLine();
        }
    }

    public static int[] findSeat(String position){

        char row = position.charAt(0);
        int seat = Character.getNumericValue(position.charAt(1));

        int[] pos_seat = {0,0};

        for(int i = 0; i<setupMap.length;i++){

            if(row == setupMap[i+1][0].strip().charAt(0)){
                pos_seat[0] = i;
                break;
            }

        }
        if(0 < seat && seat <= 6){
            pos_seat[1] = seat - 1;
        }else {
            System.out.println("Invalid position! Please selected another position");
        }
        return pos_seat;

    }

}
