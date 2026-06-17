/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */

package com.mycompany.clinic_appointment_system;

/**
 *
 * @author Ezzat
 */
import java.util.ArrayList;
import java.util.Random;

 public class Patient{
    private String Name;
    private int Age;
    private String Contact_Info_Number;
    private String Contact_Info_Email;
    private int patientId;
    private String healthComment;
    //constructor
    public Patient(String Name, int Age, String Contact_Info_Number, String Contact_Info_Email){
        this.Name=Name;
        this.Age=Age;
        this.Contact_Info_Number=Contact_Info_Number;
        this.Contact_Info_Email=Contact_Info_Email;
        this.patientId = generateRandomId();
    }
    //Random ID
    private int generateRandomId() {
        Random rand = new Random();
        // Generates a random number between 10000000 and 99999999 (a 8-digit ID)
        return rand.nextInt(90000000) + 10000000;
    }
    
    
    //setterِِ
   /* public void setPatient(String Name){this.Name=Name;}
    public void setAge(int Age){this.Age=Age;}
    public void setContact_Info_Number(String Contact_Info_Number){this.Contact_Info_Number=Contact_Info_Number;}
    public void setContact_Info_Email(String Contact_Info_Email){this.Contact_Info_Email=Contact_Info_Email;}*/
    //getter
    public String getName(){return Name;}
    public int getAge(){return Age;}
    public String getContact_Info_Number(){return Contact_Info_Number;}
    public String getContact_Info_Email(){return Contact_Info_Email;}
    public int getPatientId() { return patientId;}
    public void setPatientId(int id) {
        this.patientId = id;
    }
    public void setHealthComment(String healthComment) {
    this.healthComment = healthComment;
}
    public String getHealthComment() {
    return healthComment;
}

    //ToString
    public String toString(){
        return "Name: "+Name+", Age: "+Age+" ,Phone Number "+Contact_Info_Number+" ,Email "+Contact_Info_Email+" ,Patient ID "+patientId;
    }
    
}
    

/*
public class Project
{
	public static void main(String[] args) {
		
		ArrayList<Patient> MyList=new ArrayList<>();
		MyList.add(new Patient ("Mohi El Sharkawy",23,"01001111002","M.ElSharkawy2154@Mogrem.com"));
		
		for(Patient p: MyList){
		    System.out.println(p.toString());
		    System.out.println("-------------------------");
		}
		
		
	}
}
*/