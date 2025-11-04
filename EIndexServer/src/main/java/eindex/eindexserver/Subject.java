/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package eindex.eindexserver;

import java.util.ArrayList;
import java.util.Hashtable;
//import java.util.Set;

/**
 *
 * @author ninx
 */
public class Subject {
    
    private String name;
    private ArrayList <String> category;
    //skladisti minimalni i maximalini broj poena za datu kategoriju predmeta
    private Hashtable <String, MinMaxPoints> minMaxPoints;
    //skladisti broj poena za datu kategoriju
    private Hashtable <String, Integer> pointsPerCat;

        

    //Konstruktor
    public Subject(String name) {
        this.name = name;
        this.category = new ArrayList();
        this.minMaxPoints = new Hashtable();
        this.pointsPerCat = new Hashtable();           
  
    }

    
    
    
     //kao Copy constructor - koristi se samo kad ucitavam predmete za studente iz fajla 
    public Subject(Subject other, Hashtable points) {
        this.name = other.name;                
        
        this.category = new ArrayList<>(other.category);        
        this.minMaxPoints = new Hashtable<>();
        
        for (String key : other.minMaxPoints.keySet()) {
            MinMaxPoints original = other.minMaxPoints.get(key);
            this.minMaxPoints.put(key, new MinMaxPoints(original)); // assumes MinMaxPoints has its own copy constructor
        }

        //Poene dodajem na osnovu preuzetih podataka iz students.txt
        this.pointsPerCat = points;

    }

    
    
    public Subject()
    {
    }
            
    //Getter i Setter

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public ArrayList<String> getCategory() {
        return category;
    }

    public void setCategory(ArrayList<String> category) {
        this.category = category;
    }

    public Hashtable<String, MinMaxPoints> getMinMaxPoints() {
        return minMaxPoints;
    }

    public void setMinMaxPoints(Hashtable<String, MinMaxPoints> minMaxPoints) {
        this.minMaxPoints = minMaxPoints;
    }

    public Hashtable<String, Integer> getPointsPerCat() {
        return pointsPerCat;
    }

    public void setPointsPerCat(Hashtable<String, Integer> pointsPerCat) {
        this.pointsPerCat = pointsPerCat;
    }

    
     public void addCategory(String cat){
    
        boolean exist = false;
        
        //dodaj kategoriju ako vec prethodno ne postoji
        if(category!=null){
            for(String sm : category)
            {        
                if(cat.equals(sm)){
                    exist = true;
                    break;
                }    
            }
       }
        if(exist==false && (cat.equals("T1") || cat.equals("Z1")|| cat.equals("T2")|| cat.equals("Z2") ))
        {   
            category.add(cat);
            pointsPerCat.put(cat,0);
        }
        
        
    }

    public void addMinMaxToCat(String cat,int min, int max)
    {
        this.minMaxPoints.put(cat, new MinMaxPoints(min,max));
    
    }        
 
    /*
        ispisuje kategorije kao: T1 T2 Z1..
    */
    public String getCategoriesString()
    {
        String cat = "";
        for(int i=0; i< category.size(); i++)
        {
            cat+=category.get(i);
            if(i!=category.size()-1)
                cat+=" ";
        }
            
       return cat;     
    }        
    
    
    /*
        zbir max poena ne prelazi 100, min poeni nisu veci od max poena
    */
    public boolean checkRule()
    {
      boolean rule = true;  
      int sum = 0;
      int max = 0;
      for(String cat : minMaxPoints.keySet())  
      {
          max = minMaxPoints.get(cat).getMax();
          sum += max;
          if(minMaxPoints.get(cat).getMin() > max)
          {
              rule = false;
              break;
          }
      
      }
      
      //ako suma nije 100, a nismo ranije izasli iz petlje
      if(sum != 100 && rule )
          rule = false;
      
      return rule;
      
    }        
    
    /*
        dodaje poene za kategoriju ako je to moguce
    */
    public boolean addPointsToCat(String cat, int points){
        
        boolean canAddPoints = true;
        
        //System.out.println("Broj poena za:"+cat+"#" + points +" za max "+ this.minMaxPoints.get(cat).getMax());
        
        if(points <= this.minMaxPoints.get(cat).getMax() && points >= 0)
        {  
            this.pointsPerCat.put(cat, points);
        
        }
        else
        {
            canAddPoints = false;
            System.out.println("Invalid number of points!");
            
        }
    
        return canAddPoints;
    }
    
   /*   zakljucivanje ocene
        !ako nije polozena jedna kategorija nije polozen predmet
   */
    private boolean SubjPassed()
    {
        boolean passed = true;
        for(String cat : pointsPerCat.keySet())  
        {
            if(pointsPerCat.get(cat) < minMaxPoints.get(cat).getMin())
            passed = false;
            
        }
        return passed;
    
    }        
    
    public int calculateGrade()
    {
        int grade = 5;
        int sum = 0;
        for(String cat : pointsPerCat.keySet())  
        {
            sum += (pointsPerCat.get(cat));
            System.out.println("Category:" + cat + " " + pointsPerCat.get(cat));
        }
        
        //System.out.println("sum " + sum);
    
        if(sum <= 50 && this.SubjPassed())
            grade = 5;
        else if(sum <= 60 && sum>50 )
            grade = 6;
        else if(sum <= 70 && sum>60 )
            grade = 7;
        else if(sum <= 80 && sum>70 )
            grade = 8;
        else if(sum <= 90 && sum>80 )
            grade = 9;
        else if(sum <= 100 && sum>90 )
            grade = 10;
        
       
        //System.out.println("Grade " + grade);
        //System.out.println("______________________________________");
        
        return grade;
        
    }  
    
    //vraca string u formatu kategorija broj poena: T1 25 Z1 30 
    public String printPointsPerCat()
    {
        String ppCat = "";
        for(String key : pointsPerCat.keySet())
        {
            ppCat += key + " " + pointsPerCat.get(key) + "/" +minMaxPoints.get(key).getMax() + " ";
        }
        
        
        //ppCat += "#" + this.calculateGrade();
        return ppCat.substring(0, ppCat.length()-1);
    }        
    
     @Override
    public String toString()
    {
        //Subject name:category min max:category1 min max
        String subjectInfo = this.name ;
        
        for(String key : minMaxPoints.keySet())
            subjectInfo +=":" + key + " " + minMaxPoints.get(key);
        
        //ex."Algebra:T1 25 50:Z2 33 60"
        return subjectInfo;
    }
    
}

/*
        Dodatna klasa koja skladisti par podataka
*/
class MinMaxPoints{
    
    private int min;
    private int max;

    public MinMaxPoints(int min, int max) {
        this.min = min;
        this.max = max;
    }

// Copy constructor
    public MinMaxPoints(MinMaxPoints other) {
        this.min = other.min;
        this.max = other.max;
    }

    public int getMin() {
        return min;
    }

    public void setMin(int min) {
        this.min = min;
    }

    public int getMax() {
        return max;
    }

    public void setMax(int max) {
        this.max = max;
    }
    
    @Override
    public String toString()
    {
            return this.min + " " + this.max;
    }
}