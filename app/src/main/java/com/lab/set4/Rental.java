package com.lab.set4;

import android.content.Context;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserFactory;
import org.xmlpull.v1.XmlSerializer;
import android.util.Xml;
import java.io.*;
import java.util.ArrayList;
import java.util.Collections;

public class Rental {

    private ArrayList<Vehicle> vehicles = new ArrayList<>();
    private ArrayList<Garage> garages = new ArrayList<>();
    private static final String FILE_NAME = "vehicles.xml";

    public Rental(int garageCount) {
        for (int i = 1; i <= garageCount; i++) {
            garages.add(new Garage(i));
        }
    }

    public ArrayList<Vehicle> getVehicles() { return vehicles; }
    public ArrayList<Garage> getGarages() { return garages; }

    public void addVehicle(Vehicle v) { vehicles.add(v); }

    public boolean removeVehicle(int id) {
        Vehicle toRemove = findById(id);
        if (toRemove == null) return false;
        if (toRemove instanceof Parkable) {
            ((Parkable) toRemove).unpark();
        }
        vehicles.remove(toRemove);
        return true;
    }

    public Vehicle findById(int id) {
        for (Vehicle v : vehicles) {
            if (v.getId() == id) return v;
        }
        return null;
    }

    public Garage findGarage(int number) {
        for (Garage g : garages) {
            if (g.getNumber() == number) return g;
        }
        return null;
    }

    public boolean parkVehicle(int vehicleId, int garageNumber) {
        Vehicle v = findById(vehicleId);
        Garage g = findGarage(garageNumber);
        if (v == null || g == null) return false;
        if (!(v instanceof Parkable)) return false;
        return ((Parkable) v).park(g);
    }

    public boolean unparkVehicle(int vehicleId) {
        Vehicle v = findById(vehicleId);
        if (v == null || !(v instanceof Parkable)) return false;
        return ((Parkable) v).unpark();
    }

    public ArrayList<Vehicle> getSortedVehicles() {
        ArrayList<Vehicle> sorted = new ArrayList<>(vehicles);
        Collections.sort(sorted);
        return sorted;
    }

    public void loadFromXml(Context context) {
        try {
            FileInputStream fis = context.openFileInput(FILE_NAME);
            XmlPullParserFactory factory = XmlPullParserFactory.newInstance();
            XmlPullParser parser = factory.newPullParser();
            parser.setInput(fis, "UTF-8");

            int eventType = parser.getEventType();
            String currentTag = "";
            String name = "";
            int fuelType = 0;

            while (eventType != XmlPullParser.END_DOCUMENT) {
                if (eventType == XmlPullParser.START_TAG) {
                    currentTag = parser.getName();
                    name = "";
                    fuelType = 0;
                } else if (eventType == XmlPullParser.TEXT) {
                    String text = parser.getText().trim();
                    if (currentTag.equals("name")) name = text;
                    else if (currentTag.equals("fuelType")) fuelType = Integer.parseInt(text);
                } else if (eventType == XmlPullParser.END_TAG) {
                    switch (parser.getName()) {
                        case "car": vehicles.add(new Car(name, fuelType)); break;
                        case "motorboat": vehicles.add(new Motorboat(name, fuelType)); break;
                        case "bicycle": vehicles.add(new Bicycle(name)); break;
                        case "scooter": vehicles.add(new Scooter(name)); break;
                    }
                }
                eventType = parser.next();
            }
            fis.close();
        } catch (Exception e) {
            // File not found — load defaults
            loadDefaults();
        }
    }

    private void loadDefaults() {
        vehicles.add(new Car("Honda Civic", 3));
        vehicles.add(new Motorboat("Super motorboat", 0));
        vehicles.add(new Car("Mercedes CLK", 5));
        vehicles.add(new Bicycle("Giant"));
        vehicles.add(new Scooter("Cool scooter"));
    }

    public void saveToXml(Context context) {
        try {
            FileOutputStream fos = context.openFileOutput(FILE_NAME, Context.MODE_PRIVATE);
            XmlSerializer serializer = Xml.newSerializer();
            serializer.setOutput(fos, "UTF-8");
            serializer.startDocument("UTF-8", true);
            serializer.startTag("", "vehicles");

            for (Vehicle v : vehicles) {
                if (v instanceof Car) {
                    serializer.startTag("", "car");
                    serializer.startTag("", "name"); serializer.text(v.getName()); serializer.endTag("", "name");
                    serializer.startTag("", "fuelType"); serializer.text(String.valueOf(((Car)v).getSupportedFuelMask())); serializer.endTag("", "fuelType");
                    serializer.endTag("", "car");
                } else if (v instanceof Motorboat) {
                    serializer.startTag("", "motorboat");
                    serializer.startTag("", "name"); serializer.text(v.getName()); serializer.endTag("", "name");
                    serializer.startTag("", "fuelType"); serializer.text(String.valueOf(((Motorboat)v).getSupportedFuelMask())); serializer.endTag("", "fuelType");
                    serializer.endTag("", "motorboat");
                } else if (v instanceof Bicycle) {
                    serializer.startTag("", "bicycle");
                    serializer.startTag("", "name"); serializer.text(v.getName()); serializer.endTag("", "name");
                    serializer.endTag("", "bicycle");
                } else if (v instanceof Scooter) {
                    serializer.startTag("", "scooter");
                    serializer.startTag("", "name"); serializer.text(v.getName()); serializer.endTag("", "name");
                    serializer.endTag("", "scooter");
                }
            }

            serializer.endTag("", "vehicles");
            serializer.endDocument();
            fos.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}