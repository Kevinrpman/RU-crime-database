package crime;
import edu.rutgers.cs112.LL.LLNode;

import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;
import java.util.List;
import java.util.Collections;
import java.util.Comparator;
/**
 * Students will be analyzing cybercrime incident data using hash tables (with separate chaining) 
 * and linked lists to organize and query crime records efficiently. The theme revolves around 
 * parsing, storing, and analyzing real-world crime logs from Rutgers University’s public 
 * safety database: Daily Crime & Fire Safety Log.
 * 
 * @author Anna Lu
 * @author Krish Lenka
 */
public class RUCrimeDatabase {
    private LLNode<Incident>[] incidentTable; // Array of LLNodes
    private int totalIncidents;
    private static final double LOAD_FACTOR_THRESHOLD = 4.0;

    /**
     * Default constructor initializes the hash table with a size of 10.
     * The total number of incidents is set to zero.
     */
    public RUCrimeDatabase() {
        incidentTable = new LLNode[10];
        totalIncidents = 0;
    }

    /**
     * Adds a new incident to the hash table
     * @param incident An incident object which we will use to add to the hash table:
     */
    public void addIncident(Incident incident) {
        int index = hashFunction(incident.getIncidentNumber());
        
        LLNode<Incident> newNode = new LLNode<Incident>(incident);
        newNode.setNext(incidentTable[index]);
        incidentTable[index] = newNode;
        
        totalIncidents++;
        
        double loadFactor = (double) totalIncidents / incidentTable.length;
        if (loadFactor >= LOAD_FACTOR_THRESHOLD) {
            rehash();
        }

    }

    /**
     * Reads the csv file, creates an Incident object for each line, and calls addIncident().
     * @param filename Path to file containing incident data
     */
    public void buildIncidentTable(String inputfile) {
       StdIn.setFile(inputfile);
        
        while (!StdIn.isEmpty()) {
            String line = StdIn.readLine();
            if (line == null || line.trim().isEmpty()) {
                continue;
            }
            
            String[] parts = line.split(",");
            if (parts.length >= 7) {
                String incidentNumber = parts[0].trim();
                String nature = parts[1].trim();
                String reportDate = parts[2].trim();
                String occurrenceDate = parts[3].trim();
                String location = parts[4].trim();
                String disposition = parts[5].trim();
                String generalLocation = parts[6].trim();
                
                Category category = Category.fromString(nature);
                
                Incident incident = new Incident(incidentNumber, nature, reportDate, 
                                                 occurrenceDate, location, disposition, 
                                                 generalLocation, category);
                addIncident(incident);
            }
        }
        
    }
 

    /**
     * Rehashes the incident groups in the hash table.
     * This is called when the load factor exceeds a certain threshold.
     */
    public void rehash() {
        LLNode<Incident>[] oldTable = incidentTable;
        int oldSize = oldTable.length;
        
        incidentTable = new LLNode[oldSize * 2];
        totalIncidents = 0;
        
        for (int i = 0; i < oldSize; i++) {
            LLNode<Incident> current = oldTable[i];
            while (current != null) {
                Incident incident = current.getData();
                LLNode<Incident> next = current.getNext();
                
                int newIndex = hashFunction(incident.getIncidentNumber());
                
                LLNode<Incident> newNode = new LLNode<Incident>(incident);
                newNode.setNext(incidentTable[newIndex]);
                incidentTable[newIndex] = newNode;
                
                totalIncidents++;
                current = next;
            }
        }
        
    } 

    /**
     * Deletes an incident based on its incident number.
     * @param incidentNumber The incident number of the incident to delete 
     */
    public void deleteIncident(String incidentNumber) {
        int index = hashFunction(incidentNumber);
        
        if (incidentTable[index] == null) {
            return;
        }
        
        if (incidentTable[index].getData().getIncidentNumber().equals(incidentNumber)) {
            incidentTable[index] = incidentTable[index].getNext();
            totalIncidents--;
            return;
        }
        
        LLNode<Incident> current = incidentTable[index];
        while (current.getNext() != null) {
            if (current.getNext().getData().getIncidentNumber().equals(incidentNumber)) {
                current.setNext(current.getNext().getNext());
                totalIncidents--;
                return;
            }
            current = current.getNext();
        }
        
    }

    /**
     * Iterates over another RUCrimeDatabase's incident table, and adds its incidents
     * to this table IF they do not already exist.
     * @param other RUCrimeDatabase to copy new incidents from
     */
    public void join(RUCrimeDatabase other) {
        LLNode<Incident>[] otherTable = other.getIncidentTable();
        for (int i = 0; i < otherTable.length; i++) {
            LLNode<Incident> current = otherTable[i];
            while (current != null) {
                Incident incident = current.getData();
                
                boolean exists = false;
                int index = hashFunction(incident.getIncidentNumber());
                LLNode<Incident> checkNode = incidentTable[index];
                while (checkNode != null) {
                    if (checkNode.getData().getIncidentNumber().equals(incident.getIncidentNumber())) {
                        exists = true;
                        break;
                    }
                    checkNode = checkNode.getNext();
                }
                
                if (!exists) {
                    addIncident(incident);
                }
                
                current = current.getNext();
            }
        }
        
    } 
    
    /**
     * Returns a list of the top K locations with the most incidents 
     * If K > numLocations, return all locations
     * @return ArrayList<String> containing the top K locations
     */
    public ArrayList<String> topKLocations(int K) {
        String[] locations = {"ACADEMIC", "CAMPUS SERVICES", "OTHER", "PARKING LOT", 
                             "RECREATION", "RESIDENTIAL", "STREET/ROADWAY"};
        int[] counts = new int[locations.length];
        
        for (int i = 0; i < incidentTable.length; i++) {
            LLNode<Incident> current = incidentTable[i];
            while (current != null) {
                Incident incident = current.getData();
                String generalLocation = incident.getGeneralLocation();
                
                for (int j = 0; j < locations.length; j++) {
                    if (locations[j].equals(generalLocation)) {
                        counts[j]++;
                        break;
                    }
                }
                
                current = current.getNext();
            }
        }
        
        Integer[] indices = new Integer[locations.length];
        for (int i = 0; i < indices.length; i++) {
            indices[i] = i;
        }
        
        java.util.Arrays.sort(indices, new java.util.Comparator<Integer>() {
            @Override
            public int compare(Integer i1, Integer i2) {
                if (counts[i2] != counts[i1]) {
                    return counts[i2] - counts[i1];
                }
                return locations[i1].compareTo(locations[i2]);
            }
        });
        
        ArrayList<String> result = new ArrayList<String>();
        int numToAdd = Math.min(K, locations.length);
        for (int i = 0; i < numToAdd; i++) {
            result.add(locations[indices[i]]);
        }
        
        return result;
    }  

    /**
     * Returns the percentage of incidents for every category.
     * Categories: Property, Violent,
     *             Mischief, Trespass, or Other
     * @return A HashMap<Category, Double> with percentage of incidents of each category
     */
    public HashMap<Category, Double> natureBreakdown() { 
        HashMap<Category, Double> breakdown = new HashMap<Category, Double>();
        
        breakdown.put(Category.PROPERTY, 0.0);
        breakdown.put(Category.VIOLENT, 0.0);
        breakdown.put(Category.MISCHIEF, 0.0);
        breakdown.put(Category.TRESPASS, 0.0);
        breakdown.put(Category.OTHER, 0.0);
        
        for (int i = 0; i < incidentTable.length; i++) {
            LLNode<Incident> current = incidentTable[i];
            while (current != null) {
                Incident incident = current.getData();
                Category category = incident.getCategory();
                
                breakdown.put(category, breakdown.get(category) + 1);
                
                current = current.getNext();
            }
        }
        
        for (Category category : breakdown.keySet()) {
            double percentage = 100.0 * (breakdown.get(category) / totalIncidents);
            breakdown.put(category, percentage);
        }
        
        return breakdown;
    }

    //Given methods
    /**
     * DO NOT MODIFY THIS METHOD.
     * Returns the hash table array for inspection/testing
     * @return The array of LLNode<IncidentGroup> representing the hash table
     */
    public LLNode<Incident>[] getIncidentTable() {
        return incidentTable;
    }

    public void setIncidentTable(LLNode<Incident>[] incidentTable) {
        this.incidentTable = incidentTable;
    }

    public int numberOfIncidents() {
        return totalIncidents;
    }

    /**
     * DO NOT MODIFY THIS METHOD.
     * Returns the index in the hash table for a given incident number.
     * @return The index in the hash table for the incident number
     * @param incidentNumber The incident number to hash
     */
    private int hashFunction(String incidentNumber) {
        String last5Digits = incidentNumber.substring(Math.max(0, incidentNumber.length() - 5));
        int val = Integer.parseInt(last5Digits) % incidentTable.length;
        //System.out.println("Hashing incident number: " + last5Digits + " val: " + val);
        return val;
    }

}