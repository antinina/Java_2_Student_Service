/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package eindex.eindexserver;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
//import java.io.InputStream;
import java.io.InputStreamReader;
//import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
//import java.net.SocketException;
//import java.net.SocketException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ConnectedEIndexClient implements Runnable {

    //atributi koji se koriste za komunikaciju sa klijentom
    private Socket socket;
    
    //Login info
    private String userName;
    private String password;
    private String role;
    
    private BufferedReader br;
    private PrintWriter pw;
    
    //rad sa fajlovima

    String sP = System.getProperty("file.separator");    
    File fUsers = new File("."+sP+"users.txt"); //ulazni fajl 
    
    File fStudents = new File("."+sP+"students.txt"); //cuva do sada dodate 
    File fSubjects = new File("."+sP+"subjects.txt"); //cuva do sada dodate
    
  
    //povezani klijenti
    private ArrayList<ConnectedEIndexClient> allClients;
    
    //za lakse razlikovanje slucajeva
    private int state ; // 0 -> login, 1 -> admin as a client, 2 -> student as a client
    
    private ArrayList<Student> students ;
    private ArrayList<Subject> subjects;
           
   
    //getters and setters
    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

/*
    Pronalazi i vraca studenta za trazeni username
    
*/
     public Student findStudentByUsername(String username)
    {
        Student st = null;
        for(Student s : students)
        {
            if(s.getUsername().equals(username))
            {
                st = new Student(s);
                break;
            }
        }    
        
        return st;
    }
     
    /*
    
    KONSTRUKTOR:
    
    */
    public ConnectedEIndexClient(Socket socket, ArrayList<ConnectedEIndexClient> allClients, ArrayList<Student> students, ArrayList<Subject> subjects) {
        this.socket = socket;
        this.allClients = allClients;

        this.students = students;
        this.subjects = subjects;    
        
    
        try {
            
            //komunikacija sa klijentom
            
            this.br = new BufferedReader(new InputStreamReader(this.socket.getInputStream(), "UTF-8"));
            this.pw = new PrintWriter(new OutputStreamWriter(this.socket.getOutputStream()), true);
            
            //zasad ne znamo user name povezanog klijenta
            this.userName = "";
            this.password = "";
            this.role = "";
            this.state = 0;

            //Provera users.txt fajla            -> ovo ne treba vec se radi u okviru servera
                /*
                if (!fUsers.exists() || !fUsers.isFile()) {
                    System.out.println("File 'users.txt' is not found.");
                    System.exit(1);
                 }
                 */
            
            } catch (IOException ex) {
                Logger.getLogger(ConnectedEIndexClient.class.getName()).log(Level.SEVERE, null, ex);
            }
    
    }

    
    /*
        Za ispis trenutno ulogovanih
    
    */
    
    void connectedClientsUpdateStatus() {

      
      //prodji kroz sve klijente i svakom posalji info o novom stanju u sobi
        for (ConnectedEIndexClient infoKorisnici : this.allClients) {
            
            System.out.println("Ulogovani korisnici: " + 
                    infoKorisnici.getUserName() + " " + infoKorisnici.getRole());
            
        }

    }

    
    /*
        Pronalazi korisnika na osnovu logovanja, ako takav postoji vraca true
    */
    public boolean userExists(String username, String pass, String role) throws IOException
    {
        boolean found  = false;
        BufferedReader in = null;
        
        try {
            in = new BufferedReader(new FileReader(this.fUsers));
        } catch (FileNotFoundException ex) {
            System.getLogger(ConnectedEIndexClient.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
       
        String line;
        
        while((line = in.readLine()) != null)
        {
    
            
            String [] token = line.split(":");
            if(token.length==3){//zastita desilo se da ostane "\n"
                    if((username.equals(token[0]) || pass.equals(token[1])) && role.equals(token[2]))
                    {
                        found = true;
                        System.out.println("Pronadjen je korisnik!");
                        break;
                    }
            }
        }
               
                in.close();
        
        return found;        
    
    }        

    /*
        Proverava da li psotoji student sa trazenim brojem indeksa
    
    */
    
    public boolean studentExists(String idx)
    {
    
        boolean found = false;
        if(students != null){
            for(Student st : students)
            {
                if(st.compareIndex(idx))
                {    
                    found = true;
                    break;
                }
            }    
        }    
        return found;
    
    }        
    
    
    /*
        Proverava da li postoji predmet sa trazenim imenom
    
    */
    
    public boolean subjectNameExists(String name)
    {
        
        boolean found = false;
        if(subjects != null){
            for(Subject sub : subjects)
            {                
                if(sub.getName().equals(name))
                {    
                    found = true;
                    break;
                }
            }    
        }    
        return found;
    
    }
    
    /*
        Dodaje korisnika (username:password:role) u fajl user.txt
    
    */
    public void addUserToFile(String user, String pass, String role)
    {
        
        
        try{
            PrintWriter out = new PrintWriter(new FileWriter(fUsers,true));
            out.println(user + ":" + pass + ":" + role);
            System.out.println("New user added to users.txt");
            out.close();
            } 
        catch (IOException ex){
                Logger.getLogger(ConnectedEIndexClient.class.getName()).log(Level.SEVERE, null, ex);
            }
            
    }        
      
    //Metode za cuvanje podataka u fajlove:
     
    /*
        Cuva studente u fajl student.txt
            
    */
    public void saveStudentsToFile()
    {
        
        
    try{
            PrintWriter out = new PrintWriter(new FileWriter(fStudents,false)); // false -> overwrite the file
            
            for(Student st: this.students)
	            out.println(st);
            
            System.out.println("Students saved to students.txt");
            
            out.close();
            } 
        catch (IOException ex){
                Logger.getLogger(ConnectedEIndexClient.class.getName()).log(Level.SEVERE, null, ex);
            }
            
    }
    
    /*
        Cuva predmete u fajl subjects.txt
    */
    public void saveSubjectsToFile()
    {
        
        
    try{
            
            PrintWriter out = new PrintWriter(new FileWriter(fSubjects,false));  
            for(Subject sub : this.subjects)
	            out.println(sub);
            
            System.out.println("Subjects saved to subjects.txt");
            out.close();
            } 
        catch (IOException ex){
                Logger.getLogger(ConnectedEIndexClient.class.getName()).log(Level.SEVERE, null, ex);
            }
            
    }

 
    
  //  -------> Ovde je logika komunikacije sa clientima
    
 
    
    //Ukoliko dodje do prekida komunikacije sa klijentom, klijent se izlogovao
    
    private void removeClient() {
    //Sacuvaj podatke
    this.saveStudentsToFile();
    this.saveSubjectsToFile();
    
    //obrisi klijenta iz liste
    Iterator<ConnectedEIndexClient> it = this.allClients.iterator();
    while (it.hasNext()) {
        if (it.next().getUserName().equals(this.userName)) {
            it.remove();
        }
    }
    connectedClientsUpdateStatus();

    try {
        this.socket.close();
    } catch (IOException ex1) {
        System.getLogger(ConnectedEIndexClient.class.getName())
              .log(System.Logger.Level.ERROR, (String) null, ex1);
    }
}
    
//--------------->    
    @Override
    public void run() {
        
        
        while (true) {
            try {
                
                String clientMsg  = this.br.readLine();
                if (clientMsg == null)
                {
                // client closed connection
                System.out.println("Disconnected user: " + this.userName);
                removeClient();
                connectedClientsUpdateStatus();                    
                break;
                
                          
                }
                
                switch(state)
                {
 
                /*     
                   * Login *
                */                                        
                    case 0: 
              
                    if (this.userName.equals("") || this.password.equals("") || this.role.equals(""))
                    {

                        //String line  = this.br.readLine();
                        System.out.println("client msg "+ clientMsg);
                        String loginString[] = clientMsg.split(":");
               
                        if (loginString.length != 3 ) 
                        {

                            System.out.println("Wrong format!");
                            System.exit(0);
                        }
                        else if(loginString.length == 3 ) 
                        {
                            //Da li je korisnik registrovan - postoje podaci u users.txt
                            if(!this.userExists(loginString[0], loginString[1], loginString[2]))
                            {
                                System.out.println("Korisnik " + loginString[0] + "nije registrovan!");
                                this.pw.println("Not logged in");
                            }
                            else
                            {
                                //Uspesno logovanje
                                this.userName = loginString[0];
                                this.password = loginString[1];
                                this.role = loginString[2];
                                System.out.println("Konektovani korisnik: " + this.userName);
                                //obavesti klijenta da se uspesno ulogovao
                                this.pw.println("Logged in");
                                connectedClientsUpdateStatus();//ispis
                                
                                //odredi naredno stanje:
                                if(this.role.equalsIgnoreCase("admin"))
                                    state = 1;
                                else if(this.role.equalsIgnoreCase("student"))
                                    state = 2;
                                
                            }
                            
                            
                        }

                            
                    }
                    break; //kraj case 0   
                    
                /*
                    * ADMIN *
                */
                    case 1:
                                         
      
                        System.out.println("Poruka od admina " + clientMsg);
                       
           
                        String received[] = clientMsg.split(":");
                        
                        
//------------> Dodavanje novog admina
                        
                        if(received[0].equals("Add admin") &&  received.length == 4)   
                        { 
                          System.out.println("Dodavanje admina");
                            
                            //client_mess:user:password:admin
                            
                            if(!this.userExists(received[1], received[2], received[3]))
                            {        
                                this.addUserToFile(received[1], received[2], received[3]);
                                System.out.println("Dodat novi admin u users.txt");
                                this.pw.println("Admin added");
                            }
                            else
                            {
                                System.out.println("Vec postoji admin sa tim podacima");
                                this.pw.println("Admin not added");
                            
                            }
                        }
                        
//------------> Dodavanje novog studenta 
                        else if(received[0].equals("Add student") &&  received.length == 8)
                        {
                            System.out.println("Dodavanje studenta");
                            
                            //Add student:user:pass:role:name:surname:idx:jmbg []                
                            
                            if(!this.userExists(received[1], received[2], received[3]) &&
                                    !this.studentExists(received[6]))//dodata u uslovu funkcija koja trazi po indeksu
                            {        
                                this.addUserToFile(received[1], received[2], received[3]);
                                System.out.println("Student dodat");
                                this.students.add(new Student(received[1], received[2],received[4],received[5],received[6],received[7]));
                                this.pw.println("Student added");
                                
                            }
                            else
                            {
                                System.out.println("Vec postoji student sa tim podacima");//***
                                this.pw.println("Student not added");
                            
                            }
                            
                            
                            
                        }
                        
//------------> Dodavanje novog predmeta                         
                        else if(received[0].equals("Add subject") &&  received.length >= 3 &&  received.length <= 6)
                        {   
                            //Add subject:name:T1,min,max:T2 min max
                            
                            System.out.println("Dodavanje predmeta");
                            
                            
                            Subject newSub = new Subject(received[1]);
                            
                            boolean mistake = false;
                            for(int i = 2; i<received.length;i++)
                            {
                                String points [] = received[i].split(",");
                                if(points.length==3)
                                {
                                    newSub.addCategory(points[0]);
                                    newSub.addMinMaxToCat(points[0], Integer.parseInt(points[1]),Integer.parseInt(points[2]));
                                }        
                                else
                                    mistake = true;
                                
                            }
                            //checkRule: proverava da li je zbir unetih bodova 100, da li postoji vec takav predmet
                            if(newSub.checkRule() && !mistake  && !this.subjectNameExists(newSub.getName()))
                            {
                                    //okej su bodovi
                                    System.out.println("Validni bodovi za predmet, moze se dodati");
                                    subjects.add(newSub);
                                    System.out.println("Dodat predmet " + subjects.getLast().getName());
                                    this.pw.println("Subject added");
                                    
                                    
                                    
                            }
                            else
                                this.pw.println("Subject not added");
                            
                        }
      
//------------> Dodaj preedmet studentu Assign subj:student index:subject

                        else if(received[0].equals("Assign subj") &&  received.length == 3)
                        {
                            System.out.println("Dodeli predmet studentu");
                            
                            //student idx:predmet:cat:bodovi
                                                        
                            for(Student st : students)
                            {
                                System.out.println("Trazim " +received[1]);
                                if(st.getIndex().equals(received[1]))
                                {
                                    System.out.println(" " + received[2]);
                                    if(!(st.subjectExist(received[2])))//ima proveru kod dodele
                                    {
                                        //nadji info o predmetu
                                        for(Subject sub : subjects)
                                        {   if(sub.getName().equals(received[2]))
                                            {   
                                                st.addSubject(sub);
                                                System.out.println("Dodat predmet studentu!");
                                                this.pw.println("Subject assigned");
                                                
                                                break;
                                            }
                                        }
                                    
                                    }
                                    else
                                        this.pw.println("Subject not assigned");
                                break;//nasla sam ga
                                }    
                                
                            }    
                        
                        
                        
                        
                        }
//------------> zahtevaju se predmeti za izabranog studenta                        
                        else if(received[0].equals("Req student subjects") &&  received.length == 2)
                        {
                            //give info about subjects
                            System.out.println("Traze se informacije o predmetima koje pohadaj student:");
                            System.out.println(received[1]);//ok
                            String msg = "Student's subjects:";//msg:subj/T1 T2:subj2/
                            for(Student st : students)
                            {
                                
                                if(st.getIndex().equals(received[1]))
                                {
                                    //System.out.println("ima takav");
                                    //NASLI SMO STUDENTA
                                    if(st.getSubjects()!=null)
                                    {
                                        for(Subject sub : st.getSubjects())
                                        {
                                            msg += ":" + sub.getName();
                                            
                                            //System.out.println("categories  " + sub.getCategoriesString());
                                        }    
                                    
                                    }    
                                    break;     
                                }
                            }    
                        
                                        this.pw.println(msg);
                            
                        }    
//----------> Zahtevaju se kategorije za trazeni predmet
                            else if(received[0].equals("Req subject categories") &&  received.length == 2)
                        {
                            //give info about subjects
                            System.out.println("Subject categories");
                            String msg = "Subject's categories:";//msg:subj/T1 T2:subj2/
                            for(Subject sub : subjects)
                            {
                                System.out.println(received[1]);
                                if(sub.getName().equals(received[1]))
                                {
                                    //NASLI SMO PREDMET
                                   
                                    msg += sub.getCategoriesString();
                                    
                                    
                                        
                                break;     
                                }
                                
                            }
                            //
                            System.out.println(msg);        
                            this.pw.println(msg);
                        
                        }
//------------> Dodeli bodove studentu   
                        else if(received[0].equals("Update student") &&  received.length == 5)
                        {
                            //Update student:idx:subject:category:points
                            System.out.println("Dodeli bodove studentu");
                            boolean update = false;
                            
                            
                            for(Student st : students)
                            {
                                System.out.println("Trazim " + received[1]);
                                if(st.getIndex().equals(received[1]))
                                {
                                    //NADJEN STUDENT
                                    
                                        for(Subject sub : st.getSubjects())
                                        {
                                            if(sub.getName().equals(received[2]))
                                            {
                                                //NADJEN PREDMET
                                                
                                                System.out.println("Dodajem poene " + received[3] +" " +received[4]);
                                                
                                                update = sub.addPointsToCat(received[3], Integer.parseInt(received[4]));//
                                                
                                                if(update)
                                                {
                                                    System.out.println("Dodati poeni");
                                                    this.pw.println("Student's info updated");
                                                }
                                                else
                                                {   
                                                    System.out.println("Ne mogu biti dodati poeni"); 
                                                    this.pw.println("Student's info not updated");
                                                }
                                                
                                                break;
                                            }    
                                        }    
                                    
                                    
                                   break;  
                                }
                            }
                            
                        }
                        
//------------> Traze se informacije za azuriranje combo box-eva, kada su prethodno ucitani studenti i predmeti iz txt fajlova    
                        else if(received[0].equals("Update combo"))    
                        {
                            String msgToClient = ""; 
                            boolean send = false;
                            if(students != null)
                            {
                                msgToClient += "Update combo:Students";
                                for(Student st : students)
                                   msgToClient += ":" + st.getName() +" "+ st.getSurname()+" "+st.getIndex();
                                send = true;
                            }
                            if(subjects != null)
                            {   msgToClient += "#Subjects";
                                for(Subject sub : subjects)
                                   msgToClient += ":" + sub.getName();
                                send = true;
                            }
                            if(send)
                                this.pw.println(msgToClient);
                        
                        }
                        
                      
                    break;//kraj Admin dela
                    
                    /*
                        *STUDENT*
                    
                    */
                    case 2:
//--------> Traze se svi podaci za ulogovanog studenta
                    if(clientMsg.equals("Update student info"))    
                    {
                        
                        Student reqSt = this.findStudentByUsername(this.userName);
                        //posalji poruku
                        //Ime Prezime Index:Predmet1#cat p cat p,grade:Predmet2#cat p,grade
                        String msg = "Student info:" + reqSt.getName() + " " + reqSt.getSurname() + " " +reqSt.getIndex();
                        for(Subject sub : reqSt.getSubjects())
                        {
                            msg+=":"+ sub.getName()+ "#" + sub.printPointsPerCat();
                            msg+="," + sub.calculateGrade();
                        } 
                        
                        this.pw.println(msg);
                        
                    }    
                        
                    break;//
                    
                    default:
                        System.out.println("Greska");
                }   //kraj od sw case
                
                    

        
            }//kraj try
            catch (IOException ex)
            {
              //Sacuvaj sve korisnicke izmene
                
              System.out.println("Disconnected user (IOException): " + this.userName);
              removeClient();
              break; // exit loop
              
            }//kraj catch

        }//kraj while

    }//kraj run metode

    
    

//kraj klase
}
