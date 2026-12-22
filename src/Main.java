import java.io.*;
import java.sql.SQLOutput;
import java.util.*;
import java.time.*;
import java.time.format.*;


abstract class User{
    protected String userID;

    public User(String userID){
        this.userID = userID;
    }
    public abstract void menu(Scanner sc, EventManager manager);

}

//Student classes

class Student extends User{
    public Student(String userID){
        super(userID);
    }

    public void menu(Scanner sc, EventManager manager){
        int choice;
        do{
            System.out.println("!STUDENT MENU!");
            System.out.println("1.View Events");
            System.out.println("2.Register for Event");
            System.out.println("3.Cancel registration");
            System.out.println("4.View My Status");
            System.out.println("5.Search Event");
            System.out.println("0.Exit");


            while(true){
                System.out.print("Enter number: ");
                if(sc.hasNextInt()){
                    choice = sc.nextInt();
                    sc.nextLine();
                    break;
                }
                else{
                    System.out.println("Invalid number! Please enter a correct number choice!");
                    sc.next();
                }
            }

            switch(choice) {
                case 1:
                    manager.displayEvents(sc);
                    break;

                case 2:
                    System.out.print("Enter Event ID: ");
                    int id = sc.nextInt();
                    Event e = manager.getEvent(id);
                    if (e != null) {
                        e.registerStudent(userID);
                    } else {
                        System.out.println("Event not found!");
                    }
                    break;

                case 3:
                    System.out.print("Enter Event ID: ");
                    id = sc.nextInt();
                    e = manager.getEvent(id);
                    if (e != null) {
                        e.cancelRegistration(userID);
                    } else {
                        System.out.println("Event not found!");
                    }
                    break;

                case 4:
                    manager.viewStudentStatus(userID);
                    break;
                case 5:
                    System.out.print("Enter event name: ");
                    String name = sc.nextLine();
                    manager.searchByName(name);
                    break;
            }
        }
        while(choice !=0);
    }

}

//staff classes
class Staff extends User{
    public Staff(String userID){
        super(userID);
    }

    public void menu(Scanner sc, EventManager manager){
        int choice;

        do{
            System.out.println("!STAFF MENU!");
            System.out.println("1.Create Event");
            System.out.println("2.Update Event");
            System.out.println("3.Cancel Event");
            System.out.println("4.View Events");
            System.out.println("5.View Participants");
            System.out.println("0.Exit");

            // validation for correct input
            while(true){
                System.out.print("Enter number: ");
                if(sc.hasNextInt()){
                    choice = sc.nextInt();
                    sc.nextLine();
                    break;
                }
                else{
                    System.out.println("Invalid number! Please enter a correct number choice!");
                    sc.next();
                }
            }

            switch(choice){
                case 1:
                    manager.createEvent(sc);
                    break;
                case 2:
                    manager.updateEvent(sc);
                    break;
                case 3:
                    manager.cancelEvent(sc);
                    break;
                case 4:
                    manager.displayEvents(sc);
                    break;
                case 5:
                    manager.viewParticipants(sc);
                    break;
            }
        }
        while(choice !=0);
    }

}

//Events classes
class Event{

    private int eventId;
    private String name, date, time, location;
    private int maxParticipants;

    private ArrayList<String> registered = new ArrayList<>();
    private Queue<String> waitlist = new LinkedList<>();

    public Event(int id, String name, String date, String time, String location, int max){
        this.eventId = id;
        this.name = name;
        this.date = date;
        this.time = time;
        this.location = location;
        this.maxParticipants = max;
    }

    public int getEventId(){
        return eventId;
    }

    public String getName(){
        return name;
    }

    public String getDate(){
        return date;
    }

    public void registerStudent(String studentID){
        if(registered.contains(studentID) || waitlist.contains(studentID)){
            System.out.println("Already registered or waitlisted");
            return;
        }

        if(registered.size() < maxParticipants){
            registered.add(studentID);
        }
        else{
            waitlist.add(studentID);
            System.out.println("Added to waitlist.");
        }
    }

    public void cancelRegistration(String studentID){
        if(registered.remove(studentID)){
            System.out.println("Registration Cancelled.");
            new Thread(()-> promoteStudent()).start();
        }
        else if(waitlist.remove(studentID)){
            System.out.println("Removed from waitlist!");
        }
        else{
            System.out.println("Not found.");
        }
    }

    private void promoteStudent(){
        try{
            Thread.sleep(2000);
        }
        catch(Exception e){}

        if(!waitlist.isEmpty()){
            String s = waitlist.poll();
            registered.add(s);
            System.out.println("Student " + s + " promoted from waitlist!");
        }

    }

    public void display(){
        System.out.println(" \nID: " + eventId + " | Name: " + name + " | Date: " + date +
                " | Time : " + time + " | Location: " + location + " | Registered: " + registered.size() +
                " | Waitlist: " + waitlist.size());
    }


    public void update (String name, String time, String location){
        this.name = name;
        this.time = time;
        this.location = location;
    }

    public void showParticipants(){
        System.out.println("Registered: " + registered);
        System.out.println("Waitlist: " + waitlist);
    }

    public boolean hasStudent(String id){
        return registered.contains(id) || waitlist.contains(id);
    }

    public String getStatus(String id){
        if(registered.contains(id)){
            return ("Registered");
        }
        if(waitlist.contains(id)){
            return ("Waitlisted");
        }
        return null;

    }

    public String toFileString(){
        return eventId + "," + name + "," + date + "," + time + "," + location + "," + maxParticipants;
    }

    public static Event fromFileString(String line){
        String [] p = line.split(",");
        return new Event(Integer.parseInt(p[0]), p[1], p[2], p[3], p[4], Integer.parseInt(p[5]));
    }

}


//event manager classes
class EventManager{
    private Map<Integer, Event> events = new HashMap<>();

    public void createEvent(Scanner sc){
        try{
            System.out.println("ID: ");
            int id = sc.nextInt();
            sc.nextLine();

            if(events.containsKey(id)){
                System.out.println("Duplicate ID!");
                return;
            }

            System.out.print("Name: ");
            String name = sc.nextLine();

            String date;
            //while statemnts for correct inputs of dates and times
            while(true){
                System.out.print("Date (dd/MM/yyyy): ");
                date = sc.nextLine();
                try{
                    DateTimeFormatter df = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                    LocalDate.parse(date, df);
                    break;
                }
                catch(DateTimeParseException e){
                    System.out.println("Invalid date format, please re-enter, use format dd/MM/yyyy");
                }
            }

            String time;
            while(true){
                System.out.print("Time (HH:mm): ");
                time = sc.nextLine();
                try{
                    DateTimeFormatter tf = DateTimeFormatter.ofPattern("HH:mm");
                    LocalTime.parse(time, tf);
                    break;
                }
                catch(DateTimeParseException e){
                    System.out.println("Invalid time format, please re-enter using HH:mm format (24hour).");
                }
            }

            System.out.print("Location: ");
            String location = sc.nextLine();

            System.out.print("Max participants: ");
            int max = sc.nextInt();

            if(max <= 0){
                System.out.println("Invalid capacity!");
                return;
            }

            events.put(id, new Event(id, name, date, time, location, max));
            System.out.println("Event created!");
        }
        catch(Exception e){
            System.out.println("Invalid Input.");
        }

    }

    //updating events
    public void updateEvent(Scanner sc){
        System.out.print("Enter ID: ");
        int id = sc.nextInt();
        sc.nextLine();

        Event e = events.get(id);
        if(e == null){
            System.out.println("Not found!");
            return;
        }

        System.out.print("New name: ");
        String name = sc.nextLine();
        System.out.print("New time: ");
        String time = sc.nextLine();
        System.out.print("New location: ");
        String location = sc.nextLine();

        e.update(name, time, location);
        System.out.println("Updated!");

    }

    //cancelling of events
    public void cancelEvent(Scanner sc){
        System.out.print("Enter ID: ");
        int id = sc.nextInt();

        if(events.remove(id) != null){
            System.out.println("Event cancelled!");
        }
        else{
            System.out.println("Event not found!");
        }
    }

//displaying events
    public void displayEvents(Scanner sc){
        if(events.isEmpty()){
            System.out.println("No events available.");
            return;
        }

        System.out.println("Sort events by: 1. Name | 2. Date | 3.None ");

        int choice;
        while(true){
            System.out.print("Enter choice number: ");
            if(sc.hasNextInt()){
                choice = sc.nextInt();
                sc.nextLine();
                break;
            }
            else{
                System.out.println("Invalid choice, please enter 1,2 or 3.");
                sc.next();
            }
        }

        List<Event> eventList = new ArrayList<>(events.values());

        //switch statements for sorting events
        switch(choice) {
            case 1:
                eventList.sort(Comparator.comparing(Event::getName));
                break;
            case 2:
                eventList.sort(Comparator.comparing(e -> LocalDate.parse(e.getDate(), DateTimeFormatter.ofPattern("dd/mm/yyyy"))));
                break;

            case 3:
                break;

            default:
                System.out.println("Invalid choice entered. Displaying unsorted!");
        }

        for(Event e : eventList){
            e.display();
        }

    }

    public Event getEvent(int id){
        return events.get(id);
    }

    public void searchByName(String keyword){
        for(Event e : events.values()){
            if(e.getName().toLowerCase().contains(keyword.toLowerCase())){
                e.display();
            }
        }
    }

    public void viewParticipants(Scanner sc){
        System.out.print("Enter Event ID: ");
        int id = sc.nextInt();

        Event e = events.get(id);
        if(e != null){
            e.showParticipants();
        }
        else{
            System.out.println("Event not found!");
        }
    }

    public void viewStudentStatus(String studentId){
        boolean found = false;

        for(Event e: events.values()){
            String status = e.getStatus(studentId);
            if(status != null){
                System.out.println("Event " + e.getEventId() + ": " + status);
                found = true;
            }
        }
        if(!found){
            System.out.println("You are not registered or waitlisted for any events as yet.");
        }
    }

    public void saveToFile(){
        try(BufferedWriter bw = new BufferedWriter(new FileWriter("events.txt"))){
            for(Event e : events.values()){
                bw.write(e.toFileString());
                bw.newLine();
            }
        }
        catch(Exception e){
            System.out.println("Save error.");
        }
    }

    public void loadFromFile(){
        try (BufferedReader br = new BufferedReader(new FileReader("events.txt"))){
            String line;
            while((line = br.readLine()) !=null){
                Event e = Event.fromFileString(line);
                events.put(e.getEventId(), e);
            }
        }
        catch (Exception e){
            System.out.println("Error loading.");
        }
    }

}

public class Main {
    public static void main(String[] args) {

        System.out.println("RICHFIELD CAMPUS EVENT MANAGEMENT SYSTEM");
        System.out.println("WELCOME!");

        Scanner sc = new Scanner(System.in);

        EventManager manager = new EventManager();

        manager.loadFromFile();

        System.out.println("Select Role: ");
        System.out.println("1.Student");
        System.out.println("2.Staff");

        int role = sc.nextInt();
        sc.nextLine();

        User user;

        if(role == 1 ){
            System.out.print("Enter Student ID: ");
            user = new Student(sc.nextLine());
        }
        else{
            System.out.print("Enter Staff ID: ");
            user = new Staff(sc.nextLine());
        }

        user.menu(sc, manager);

        manager.saveToFile();
        System.out.println("Exiting....Thank you and Goodbye!");

    }
}
