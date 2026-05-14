package model;

import javax.annotation.processing.Filer;
import java.io.*;
import java.util.ArrayList;
import java.util.List;


public class Books {

    private String bookID;
    private String title;
    private String author;
    private String category;
    private String status;
    private int quantity;

    public Books(String bookID, String title, String author, String category, int quantity){

        this.bookID = bookID;
        this.title = title;
        this.author = author;
        this.category = category;
        this.quantity = quantity;

    }

    // Getters
    public String getBookID(){ return bookID; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getCategory() { return category;}
    public int getQuantity() { return quantity; }

    //Save Book to File
    public void saveToFile() {
        try (
                FileWriter fw = new FileWriter("src/Data/Books.txt", true);
                BufferedWriter bw = new BufferedWriter(fw);
                PrintWriter out = new PrintWriter(bw);
                ) {
            out.println(bookID + "," + title + "," + author + "," + category + "," + quantity);
        } catch (IOException e) {
            System.out.println("Error saving book: " + e.getMessage());
        }

    }

    public static List<Books> loadBooksFromFile() {
        List<Books> books = new ArrayList<>();

        try(BufferedReader br = new BufferedReader(new FileReader("src/Data/Books.txt"))){
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 5){
                    books.add(new Books(
                            parts[0].trim(),
                            parts[1].trim(),
                            parts[2].trim(),
                            parts[3].trim(),
                            Integer.parseInt(parts[4].trim())
                    ));
                }
            }
        } catch (IOException e) {
            System.out.println("Books.txt file not found");
        }

        return books;
    }

    public static void updateBookQuantity(String bookID, int change) {
        File inputFile = new File("src/data/Books.txt");
        File tempFile = new File("src/data/TempBooks.txt");

        try (BufferedReader br = new BufferedReader(new FileReader(inputFile));
        BufferedWriter bw = new BufferedWriter(new FileWriter(tempFile))){

            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");

                if(data[0].equals(bookID)){
                    int qty =Integer.parseInt(data[4]);
                    qty += change;
                    data[4] = String.valueOf(qty);
                    line = String.join(",", data);
                }
                bw.write(line);
                bw.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        inputFile.delete();
        tempFile.renameTo(inputFile);
    }

}
