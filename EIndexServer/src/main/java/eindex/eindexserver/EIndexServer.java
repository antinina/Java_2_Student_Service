/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package eindex.eindexserver;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Hashtable;
import java.util.logging.Level;
import java.util.logging.Logger;

public class EIndexServer {

    private ServerSocket ssocket;
    private int port;
    private ArrayList<ConnectedEIndexClient> clients;

    private ArrayList<Student> students;
    private ArrayList<Subject> subjects;
    
    
    //Rad sa fajlovima
    String sP = System.getProperty("file.separator");    
    File fUsers = new File("."+sP+"users.txt"); //ulazni fajl 
    
    File fStudents = new File("."+sP+"students.txt"); //cuva do sada dodate 
    File fSubjects = new File("."+sP+"subjects.txt"); //cuva do sada dodate

    
    
    public ServerSocket getSsocket() {
        return ssocket;
    }

    public void setSsocket(ServerSocket ssocket) {
        this.ssocket = ssocket;
    }

    public int getPort() {
        return port;
    }

    public void setPort(int port) {
        this.port = port;
    }

    //file
    public File getfUsers() {
        return fUsers;
    }

    public File getfStudents() {
        return fStudents;
    }

    public File getfSubjects() {
        return fSubjects;
    }

    
    
    /**
     * Prihvata u petlji klijente i za svakog novog klijenta kreira novu nit. Iz
     * petlje se moze izaci tako sto se na tastaturi otkuca Exit.
     */
    
    public void acceptClients() {
        Socket client = null;
        Thread thr;
    
        
        while (true) {
            try {
                System.out.println("Waiting for new clients...");
               
                client = this.ssocket.accept();
                }
            catch (IOException ex) {
               Logger.getLogger(EIndexServer.class.getName()).log(Level.SEVERE, null, ex);
                }
           
            if (client != null) {

                System.out.println("New client connected");
                ConnectedEIndexClient clnt = new ConnectedEIndexClient(client, clients, students, subjects);

                clients.add(clnt);
                //za svakog klijenta se kreira zaseban thread
                thr = new Thread(clnt);                
                thr.start();
            }
            else {
                break;
            }
            
        }
    }

    /*
        Pronalazi predmet iz liste, 
    
    */
    public Subject findSubjectByName(String name)
    {
        Subject subject = new Subject();
        for(Subject sub : subjects)
        {
            if(sub.getName().equals(name))
            {
                subject = sub;
                break;
            }
        }    
        
        return subject;
    }
   
    
    
    
    //Konstruktor servera, prosledi port na kom slusa
    public EIndexServer(int port) {
        
        this.clients = new ArrayList<>();
        this.students = new ArrayList<>();
        this.subjects = new ArrayList<>();
        
        
        //Provera users.txt fajla            
        if (!fUsers.exists() || !fUsers.isFile())
        {
            System.out.println("File 'users.txt' is not found.");
            System.exit(1);
        
        } 
                
        //Provera i pravljenje subjects.txt
        boolean subjectsLoaded = false;
        try {
                if (!fSubjects.exists() || !fSubjects.isFile())
                {
                       //Ako ne postoji fajl, napraviti
                        if (fSubjects.createNewFile()) {
                            System.out.println("File 'subjects.txt' was not found, so it has been created.");
                        } else {
                            System.out.println("Failed to create 'subjects.txt'.");
                            System.exit(1);
                        }
                
                }//Pravljenje fajla
                else if(fSubjects.exists() && fSubjects.isFile() && fSubjects.length()>0)
                {
                        //postoji nesto u fajlu, ucitaj predmete
                         try (BufferedReader br = new BufferedReader(new FileReader(fSubjects)))
                         {
                            String line;                            
                                                                                        
                            System.out.println("Ucitavanje predmeta...");
                            while ((line = br.readLine()) != null)
                            {
                                String subjectInfo[] = line.split(":");
                                Subject ldSubject = new Subject(subjectInfo[0]);
                                                                
                                if(subjectInfo.length > 1)//osim imena poseduje i rubrike
                                {
                                    for(int i = 1; i<subjectInfo.length; i++)//za svaki predmet popuni kategorije
                                    {
                                       String catMinMax[] = subjectInfo[i].split(" ");
                                       ldSubject.addCategory(catMinMax[0]);
                                       ldSubject.addMinMaxToCat(catMinMax[0], Integer.parseInt(catMinMax[1]), Integer.parseInt(catMinMax[2]));
                                    }


                                }   
                                //Add subject to list
                                subjects.add(ldSubject);
                            }
                             subjectsLoaded = true;
                             System.out.println("Predmeti ucitani!");
                        }//try - Ucitavanje
                        catch (IOException e) {
                            System.out.println("Error reading subjects.txt" + e.getMessage());
                        }//catch ucitavanje
    
                }
                } catch (IOException e) {
                    System.out.println("An error occurred" + e.getMessage());
                    System.exit(1);
                }        
        
        
        
                //Provera i pravljenje students.txt
                try {
                    
                    if (!fStudents.exists() || !fStudents.isFile()) {
                        if (fStudents.createNewFile()) {
                            System.out.println("File 'students.txt' was not found, so it has been created.");
                        } else {
                            System.out.println("Failed to create 'students.txt'.");
                            System.exit(1);
                        }
                    }
                                                                //dodat uslov da predmeti moraju prethodno biti dodati da bi ih dodali studentima
                    else if(fStudents.exists() && fStudents.isFile() && fStudents.length()>0 && subjectsLoaded)
                    {
                        //postoji nesto u fajlu ucitaj studente
                        try (BufferedReader br = new BufferedReader(new FileReader(fStudents)))
                        {
                            String line;                            
                    /*
                            Format:
                            username pass:name:surname:index:jmbg:sub_name1#cat1 points1 cat2 points2:sub_name2#cat1 points1 ...
                    */
                            
                            
                            System.out.println("Ucitavanje studenata...");
                            while ((line = br.readLine()) != null)
                            {
                                String studentInfo[] = line.split(":");                             
                                String login[] = studentInfo[0].split(" ");
                                Student ldStudent=new Student(login[0], login[1], studentInfo[1], studentInfo[2], studentInfo[3], studentInfo[4]);
                                
                                if(studentInfo.length > 6)//0->5 = 6, dodati su predmeti za studenta
                                    {
                                        //od indexa 5 pa nadalje
                                        for(int i = 5; i<studentInfo.length;i++)
                                        {
                                            //sub_name1#cat1 points1 cat2 points2:sub_name2#cat1 points1
                                            
                                            String subjectInfo[] = studentInfo[i].split("#"); //{sub_name, cat1 p1 cat2 p2}                    
                                            String categoryInfo[] = subjectInfo[1].split(" ");//{cat1, p1, cat2, p2...}
                                            
                                           
                                            Hashtable <String, Integer> catPoints = new Hashtable();
                                            //ucitava kategorije i poene
                                                for(int j = 0; j< categoryInfo.length; j+=2)//1 2
                                                    catPoints.put(categoryInfo[j], Integer.parseInt(categoryInfo[j+1]));
                                            
                                            //preuzme podatke prethodno ucitanog predmeta  + dodaje ono specificno za studenta - poene po kategoriji
                                            Subject ldSubject = new Subject(this.findSubjectByName(subjectInfo[0]), catPoints);                                            
                                            ldStudent.addSubject(ldSubject);//dodat predmet studentu
                                            
                                        }//ucitani predmeti

                                    }
                                  
                                  students.add(ldStudent);
                                  
                            }//ucitani studenti
                             System.out.println("Ucitani su studenti!");
                             //System.out.println("dodat " + students.getFirst());
                        }//try
                        catch (IOException e) {
                            System.out.println("Error reading students.txt: " + e.getMessage());
                        }                          
                         
                    }
                } catch (IOException e) {
                    System.out.println("An error occurred" + e.getMessage());
                    System.exit(1);
                }        
                
            //Def port i socket        
            try {
                this.port = port;
                this.ssocket = new ServerSocket(port);
            } catch (IOException ex) {
                Logger.getLogger(EIndexServer.class.getName()).log(Level.SEVERE, null, ex);
            }
    
    }
        
    
    
 /*  
    Main metoda - pokrece server, prijem klijenata, pravljenje objekta - threada za komunikaciju sa svakim
 */  
    public static void main(String[] args) {
    
        EIndexServer server = new EIndexServer(6001);

        System.out.println("Server pokrenut, slusam na portu 6001");

        //Prihvataj klijente u beskonacnoj petlji
        server.acceptClients();

    }

}
