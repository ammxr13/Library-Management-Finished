package model;

import java.io.*;


public class Admin {

    private String username;
    private String password;

    public Admin (String username, String password) {
        this.username = username;
        this.password = password;
    }

    public void saveToFile(){
       try (
               FileWriter fw = new FileWriter("src/Data/Admin.txt" , true);
               BufferedWriter bw = new BufferedWriter(fw);
               PrintWriter out = new PrintWriter(bw);
               ) {
           out.println(username + "," + password);
       } catch (Exception e) {
           System.out.println("Error saving admin: " + e.getMessage());
       }
    }

    public static boolean CheckLogin(String username, String password) {
        try (BufferedReader br = new BufferedReader(new FileReader("src/Data/Admin.txt"))){
            String line;
            while ((line = br.readLine())!= null) {
                String[] parts = line.split(",");
                if (parts.length == 2){
                    if (parts[0].equals(username) && parts[1].equals(password))
                        return true;
                }
            }
        } catch (Exception e) {
             System.out.println("Admin.txt file not found");
        }
        return false;
    }
}


