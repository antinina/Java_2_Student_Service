/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package eindex.eindexclient;

/**
 *
 * @author ninx
 */
import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
//import java.util.Arrays;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JOptionPane;

//import javax.swing.JComboBox;
//import javax.swing.JOptionPane;

/**
 * Ova klasa se koristi za prijem poruka od strane servera jer ce one stizati
 * asinhrono (ne znamo u kom trenutku ce se novi korisnik ukljuciti u Chat room,
 * kao ni kada ce nam poslati poruku)
 *
 */
public class ReceiveMessageFromServer implements Runnable {

    EIndexClient parent;
    BufferedReader br;

    public ReceiveMessageFromServer(EIndexClient parent) {

        this.parent = parent;
        this.br = parent.getBr();
    }
    
    @Override
    public void run() {
        //Beskonacna petlja
        while (true) {
            String line;
            try {
                 line = this.br.readLine();
        //Kako se tumaci ako server posalje to i to
                System.out.println("primio client " + line);
                
                if (line.startsWith("Logged in")) 
                {
                    System.out.println("Korisnik je sad ulogovan");
                    //utice i na prikaz
                    parent.isLogedIn(true);
                    
                    if(parent.getRole().equalsIgnoreCase("admin"))                    
                    {   
                        
                        parent.getPw().println("Update combo");
                    
                    }
                    if(parent.getRole().equalsIgnoreCase("student"))                    
                    {    
                        
                        parent.getPw().println("Update student info");
                    }
                    
                }       
                else if(line.startsWith("Not logged in"))
                {    
                    parent.isLogedIn(false);            
                }
                else if(line.startsWith("Update combo"))
                {    
                    System.out.println("Tu sam");
                    //ucitaj vec postojece studente i predmete u combo boxeve
                    String res = line.replaceFirst("^Update combo:", "").trim();
                    //System.out.println("res "+res);
                    String stSub[] = res.split("#");
                    
                    for(int i = 0; i<stSub.length; i++)
                    {
                        
                        if(stSub[i].startsWith("Students"))
                        {
                                String studentInfo[] = stSub[i].split(":");
                                
                                for(int j=1; j<studentInfo.length;j++)
                                {
                                    System.out.println("student" + studentInfo[j]);
                                   // if(parent.adminFrame.studentExistInCB(studentInfo[j]))
                                         parent.adminFrame.updateCBStudents(studentInfo[j]);
                                
                                }    
                        
                        }    
                        System.out.println();
                        if(stSub[i].startsWith("Subjects"))
                        {
                                String subjectInfo[] = stSub[i].split(":");
                                
                                for(int j=1; j<subjectInfo.length;j++)
                                {
                                    //if(parent.adminFrame.studentExistInCB(subjectInfo[j]))
                                         parent.adminFrame.updateCBSubjects(subjectInfo[j]);
                                    //parent.adminFrame.updateCBSubjects(subjectInfo[j]);
                                    System.out.println("sub info "+ subjectInfo[j]);
                                }    
                        
                        }
                    
                    }    
                    
                    
                }

                else if(line.startsWith("Admin added"))
                {
                    JOptionPane.showMessageDialog(null, "Uspesno dodat novi admin!");
                    parent.adminFrame.clearTab(1);
                
                }
                else if(line.startsWith("Admin not added"))
                {
                
                    JOptionPane.showMessageDialog(null, "Nije moguce dodati admina sa datim podacima!");
                    parent.adminFrame.clearTab(1);
                }
                else if(line.startsWith("Student added"))
                {
                    JOptionPane.showMessageDialog(null, "Uspesno dodat novi student!");
                    
                    //Update Objects where students need to be shown
                    
                    parent.adminFrame.updateStudentList();
                    parent.adminFrame.clearTab(4);
                    
                }
                else if(line.startsWith("Student not added"))
                {
                
                    JOptionPane.showMessageDialog(null, "Nije moguce dodati studenta sa datim podacima!");
                }
                else if(line.startsWith("Subject added"))
                {
                    JOptionPane.showMessageDialog(null, "Uspesno dodat novi predmet!");
                    ///Update Objects where subjects need to be shown
                    
                    parent.adminFrame.updateSubjectList();
                    
                    parent.adminFrame.clearTab(3);
                }
                else if(line.startsWith("Subject not added"))
                {
                    JOptionPane.showMessageDialog(null, "Predmet ne moze biti dodat proveriti podatke!");
                    
                }
                else if(line.startsWith("Subject assigned"))
                {
                    JOptionPane.showMessageDialog(null, "Predmet uspesno dodeljhen studentu");
                    
                }
                else if(line.startsWith("Subject not assigned"))
                {
                    JOptionPane.showMessageDialog(null, "Student vec pohadja izabrani predmet!");
                
                }
                else if(line.startsWith("Student's subjects"))
                {
                    String st[] = line.split(":");
                    
                    for(int i= 1; i<st.length;i++)
                    {    
                        parent.adminFrame.updateCBSubjectAssign(st[i]);
                    }
                }
                else if(line.startsWith("Subject's categories"))
                {
                    String st[] = line.split(":");
                    String cat[] = st[1].split(" ");
                    for(int i= 0; i<cat.length;i++)
                    {    
                        parent.adminFrame.updateCBCategorytAssign(cat[i]);
                                
                    }
                } 
                else if(line.startsWith("Student's subjects"))
                {
                        String st[] = line.split(":");
                                  
                        String cat[] = st[1].split(" ");
               
                                   for(int i= 1; i<cat.length;i++)
                                   {    
                                       parent.adminFrame.updateCBCategorytAssign(cat[i]);
               
                                   }
                } 
                else if(line.startsWith("Student's info updated"))
                {
                    JOptionPane.showMessageDialog(null, "Poeni uspesno dodati!");
                    parent.adminFrame.clearTab(5);
                }
                else if(line.startsWith("Student's info not updated"))
                {
                    JOptionPane.showMessageDialog(null, "Nemoguce dodati zeljeni broj poena studentu!");
                    parent.adminFrame.clearTab(5);
                }
                  else if(line.startsWith("Student info"))
                {
                   //Ime Prezime Index:Predmet1#cat p cat p,grade:Predmet2#cat p,grade

                    ArrayList<String> subj = new ArrayList();
                    ArrayList<String> cat = new ArrayList();
                    ArrayList<Integer> grades = new ArrayList();
                    
                    String info[] = line.split(":");
                    
                    String name = info[1];
                    if(info.length == 2)
                    {
                        parent.studentFrame.justName(name);
                    }
                    else{
                        System.out.println("Student name " + name);
                        for(int i = 2; i<info.length;i++)
                        {
                            String subName [] = info[i].split("#"); 
                            subj.add(subName[0]);
                       //     System.out.println("prvo " + subName[0]);
                            String catPoint[]= subName[1].split(",");
                       //     System.out.println("drugo " + catPoint[0]);
                            cat.add(catPoint[0]);
                            grades.add(Integer.parseInt(catPoint[1]));
                       //     System.out.println("trece " + catPoint[1]);

                        }
                        parent.studentFrame.getInfoFromServer(name, subj, cat, grades);
                    }
                }
            
            }
          catch (IOException ex) {
                Logger.getLogger(ReceiveMessageFromServer.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
    }

}

