import java.util.Scanner;

public class SpendControl {

    static float[] weeklyExpenses = {95.25f, 35.50f, 61.70f, 23.20f, 87.10f, 47.60f, 725.80f};
    static String[] weekdays = {"Monday", "Tuesday", "Wednesday","Thursday", "Friday", "Saturday", "Sunday"};
    static float budget = 650.70f;

    public static void main(String[] args){
        Scanner scan = new Scanner(System.in);
        System.out.println("Expense Control");
        System.out.println("Press Enter to read weekly resumen");
        scan.nextLine();

        System.out.println("Your weekly budget is " + budget);
        System.out.println();

        calculateAverage();
        lowerSpendingDay();
        highestSpendingDay();

        isOverBudget();

    }

    public static void calculateAverage(){

        float averageCost = 0;

        for(float costDay : weeklyExpenses){

            averageCost += costDay;

        }

        averageCost = averageCost/weeklyExpenses.length;

        System.out.println("Your average cost of the week is "+ averageCost);

    }

    public static void lowerSpendingDay(){

        float lowCost = weeklyExpenses[0];

        int index_day = 0;

        for(int i = 0; i < weeklyExpenses.length; i++){

            if(lowCost > weeklyExpenses[i]){
                lowCost = weeklyExpenses[i];
                index_day = i;
            }
        }

        System.out.println("Your lowest-spending day is " + weekdays[index_day] + " with cost of " + lowCost);
    }

    public static void highestSpendingDay(){

        float highCost = weeklyExpenses[0];
        int index_day = 0;

        for(int i=0; i < weeklyExpenses.length; i++){

            if(highCost < weeklyExpenses[i]){
                highCost = weeklyExpenses[i];
                index_day = i;
            }
        }

        System.out.println("Your highest-spending day is " + weekdays[index_day] + " with cost of " + highCost);
    }

    public static void isOverBudget(){

        float totalCosts = 0;

        for(float costDay : weeklyExpenses){

            totalCosts =+ costDay;

        }

        if(totalCosts > budget){

            System.out.println("You're OVER budget");

        }else if(totalCosts < budget){

            System.out.println("You're UNDER budget");

        }else if(totalCosts == budget){

            System.out.println("You're WITHIN budget");

        }

    }



}
