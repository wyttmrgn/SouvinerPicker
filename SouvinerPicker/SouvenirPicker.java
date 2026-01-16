/*
   Date: 10/28/2024
   Course: CSCI3005-45476
   Description: The SouvenirPicker uses the 0/1 Knapsack utilizing a dynamic
   programming approach to determine which souvenirs are the best to purchase
   based on value that will fit inside the allotted plane weight.
   Name and CWID: Wyatt Morgan 30154533
*/

//Importing packages
import java.util.*;
import java.io.File;
import java.io.FileNotFoundException;

/**
   Main class of program
*/
public class SouvenirPicker
{
   /**
      Main program of program. This calls
      all data and displays it accordingly
      @param args cmd arguments
   */
   public static void main(String[] args)
   {
     Festival festival = new Festival("festival.txt");
     
     System.out.println(festival.getFestivalName());
     System.out.printf("$%.2f\n",festival.getTotalPrice());
     festival.getBestSouvenirNames();     
   }
}

/**
   Class that represents the souvenirs
*/
class Souvenir
{
   /**
      Variable for souvenir name
   */
   String name;

   /**
      Variable for souvenir price
   */
   double price;

   /**
      Variable for souvenir weight
   */
   int weight;

   /**
      Constructs a souvenir
      @param name Name of souvenir
      @param price Price of souvenir
      @param weight Weight of souvenir
   */
   public Souvenir(String name, double price, int weight)
   {
      this.name = name;
      this.price = price;
      this.weight = weight;
   }
   
   /**
      Getter for name
      @return The name of the souvenir
   */
   public String getName()
   {
      return name;
   }

   /**
      Getter for price
      @return The price of the souvenir
   */   
   public double getPrice()
   {
      return price;   
   }

   /**
      Getter for weight
      @return The weight of the souvenir
   */   
   public int getWeight()
   {
      return weight;
   }     
}
   
/**
   Class representing the festival. This class also holds the methods to 
   insure the best souvenires are picked.
*/      
class Festival
{
   /**
      Variable for souvenir name
   */
   String souvenirName;

   /**
      Variable for souvenir price
   */
   double souvenirPrice;

   /**
      Variable for souvenir weight
   */
   int souvenirWeight;
      
   /**
      Variable for festival name
   */
   String festivalName;
  
   /**
      Variable for plane weight
   */
   int planeWeight;
      
   /**
      Variable for building souvenir list
   */   
   ArrayList<Souvenir> souvenirList = new ArrayList<Souvenir>();
   
   /**
      Constructor for Festival. Gathers input from a file and
      places it into constructor.
      @param csvFile The name of the file with the festival and souvenir data
   */   
   public Festival(String csvFile)
   {      
      File file = new File(csvFile);
      
      try(Scanner infile = new Scanner(file))
      {
         planeWeight = Integer.parseInt(infile.nextLine());
         festivalName = infile.nextLine();
         
         while(infile.hasNextLine())
         {  
            String souvenirData = infile.nextLine();
            String[] souvenirParts = souvenirData.split(",", 3);
            
            souvenirName = souvenirParts[0];
            souvenirPrice = Double.parseDouble(souvenirParts[1]);
            souvenirWeight = Integer.parseInt(souvenirParts[2].trim());
            
            Souvenir souvenir = new Souvenir(souvenirName, souvenirPrice, souvenirWeight);
            
            souvenirList.add(souvenir);
         }
      }
      catch(FileNotFoundException obj)
      {
         System.out.print("File Not Found");  
      }   
   }

   /**
      Getter for Festival name
      @return The name of the festival
   */  
   public String getFestivalName()
   {
      return festivalName;
   }
   
   /**
      Getter for plane weight
      @return The plane's weight capacity
   */
   public int getPlaneWeight()
   {
      return planeWeight;
   }
  
   /**
      Getter for souvenir weight size
      @return The weight size of the souvenir
   */  
   public int getSize()
   {
      return souvenirList.size();
   }
   
   /**
      Getter for total price of best souvenirs to purchase
      @return The total price of the best souvenirs to purchase
   */
   public double getTotalPrice()
   {
      List<Souvenir> list = knapsack(planeWeight, souvenirList);
      double price = 0;
           
      for(int i = 0; i < list.size(); i++)
      {
         price += list.get(i).getPrice();
      }
      
      return price;      
   }

   /**
      Getter for the names of the best souvenirs to purchase
      Prints the names of the best souvenirs to purchase
   */
   public void getBestSouvenirNames()
   {
      List<Souvenir> list = knapsack(planeWeight, souvenirList);      
      
      for(int i = 0; i < list.size(); i++)
      {
         System.out.println(list.get(i).getName());
      }
   }

   /**
      Getter for the best souvenirs to purchase and their attributes
      @return a list of the best souvenirs to purchase with their attributes
   */
   public List<Souvenir> getBestSouvenirs()
   {
      return knapsack(planeWeight, souvenirList);
   }
   
   /**
      Method using 0/1 Knapsack Problem with dynamic programming to find
      the best souvenirs to purchase based on value that will fit within
      the plane's weight limit. This also sorts the selected souvenirs
      in order of highest value to lowest value.
      @param weightLimit The plane's weight limit
      @param souvenirs A list of all souvenirs at the festival
      @return The best souvenirs to purchase at the festival based on value
              weight capacity
   */
   List<Souvenir> knapsack(int weightLimit, ArrayList<Souvenir> souvenirs) 
   {
      int numOfSouvenirs = souvenirs.size();
      
      double[][] dp = new double[numOfSouvenirs + 1][weightLimit + 1];
        
      for (int i = 0; i < numOfSouvenirs; i++)
      {
         for (int w = 0; w <= weightLimit; w++)
         {
            if(i == 0 || w == 0)
               dp[i][w] = 0;            
            else if(souvenirs.get(i - 1).getWeight() <= w)
               dp[i][w] = Math.max(dp[i - 1][w], dp[i - 1][w - souvenirs.get(i - 1).getWeight()] + souvenirs.get(i - 1).getPrice());
            else
               dp[i][w] = dp[i - 1][w];
         }
      }
      
      List<Souvenir> items = new ArrayList<>();
      int limit = weightLimit;
      
      for (int i = numOfSouvenirs; i > 0 && limit > 0; i--)
      {
         if (dp[i][limit] != dp[i - 1][limit])
         {
            items.add(souvenirs.get(i - 1));
            limit -= souvenirs.get(i - 1).getWeight(); 
         }
      }
      
      
      return items; 
   }
}
