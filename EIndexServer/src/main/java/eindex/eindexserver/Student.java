/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package eindex.eindexserver;

import java.util.ArrayList;
//import java.util.Hashtable;

/**
 *
 * @author ninx
 */

public class Student {
    
    private String username;
    private String password;

    private String name;
    private String surname;
    private String index;//treba provera
    private String jmbg;//treba provera
    
    private ArrayList<Subject> subjects;
    
    
    
    //Vidi jos za ko nstruktor sto se tice subjects ? new

    public Student(String username, String password, String name, String surname, String index, String jmbg) {
        this.username = username;
        this.password = password;
        
        
        this.name = name;
        this.surname = surname;
        this.index = index;
        this.jmbg = jmbg;
        this.subjects = new ArrayList();
    }

    //copy
    
    public Student(Student other) {
        this.username = other.username;
        this.password = other.password;
        this.name = other.name;
        this.surname = other.surname;
        this.index = other.index;
        this.jmbg = other.jmbg;


        if (other.subjects != null) {
            this.subjects = new ArrayList<>(other.subjects);
        } else {
            this.subjects = new ArrayList<>();
        }
    }
    
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
    
   
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSurname() {
        return surname;
    }

    public void setSurname(String surname) {
        this.surname = surname;
    }

    public String getIndex() {
        return index;
    }

    public void setIndex(String index) {
        this.index = index;
    }

    public String getJmbg() {
        return jmbg;
    }

    public void setJmbg(String jmbg) {
        this.jmbg = jmbg;
    }

    public ArrayList<Subject> getSubjects() {
        return subjects;
    }
    
    public void setSubjects(ArrayList<Subject> subjects) {
        this.subjects = subjects;
    }

    /*
        Pretraga predmeta po imenu, vraca objekat
    */    
    public Subject getSubject(String name){
        Subject subject = new Subject();
        for(Subject sub : subjects )
        {
            if(sub.getName().equals(name))
                subject = sub;
        }
        return subject;
    }
   
    /*
        Proverava postojanje predmeta sa trazenim imenom u listi predmeta
    
    */
    public boolean subjectExist(String name){
        boolean exist  = false;
        for(Subject sub : subjects )
        {
            if(sub.getName().equals(name))
                exist = true;
        }
        return exist;
        
    }
    
    //Dodaje predmet u listu
    public void addSubject(Subject subject) {
        this.subjects.add(subject);
    }
    
    /*
    
        Poredjenje dva broja indexa prema pravilima:
        razliku prave samo broj pored 'e' ili 'E' i poslednja 4 broja
    
    */
    public boolean compareIndex(String idx)
    {
        boolean same = false;
        //Format E1/XXXX
        if(idx.substring(0,1).equalsIgnoreCase(this.index.substring(0,1))
            &&  idx.charAt(1)== this.index.charAt(1)
            &&  idx.substring(3).equalsIgnoreCase(this.index.substring(3))  )
            same = true;
    
        return same;
            
    }
    
  
    //Ispis studenta
    ////petar petrovic:Petar:Petrovic:e1/2021:0101000000003:sociologija tehnike#T1 0 T2 20:osnove elektrotehnike 1#T1 50 Z1 25 
    @Override
    public String toString()
    {
        String stInfo = this.username + " " + this.password 
                        + ":" + this.name + ":" + this.surname + ":" + this.index + ":" + this.jmbg ;
        
        for(Subject sub : subjects)
        {
            stInfo += ":" + sub.getName() + "#" + sub.printPointsPerCat() ;//# ide zbog toga sto ime predmeta sadrzati beli karakter            
             
        }    
    
        //System.out.println("Student info to string " + stInfo);
        return stInfo;
        
    }



}
