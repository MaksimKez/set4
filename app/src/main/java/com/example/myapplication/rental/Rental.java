package com.example.myapplication.rental;

import org.w3c.dom.*;
import javax.xml.parsers.*;
import javax.xml.transform.*;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Rental {
    private final List<Vehicle> vehicles;
    private final Garage[] garages;

    public Rental(int garageCount) {
        this.vehicles = new ArrayList<>();
        this.garages = new Garage[garageCount];
        for (int i = 0; i < garageCount; i++) {
            this.garages[i] = new Garage(i + 1);
        }
    }

    public List<Vehicle> getVehicles() {
        return vehicles;
    }

    public Garage[] getGarages() {
        return garages;
    }

    public void addVehicle(Vehicle vehicle) {
        vehicles.add(vehicle);
    }

    public Vehicle getVehicleById(int id) {
        for (Vehicle v : vehicles) {
            if (v.getId() == id) return v;
        }
        return null;
    }

    public boolean removeVehicle(int id) {
        Vehicle v = getVehicleById(id);
        if (v != null) {
            if (v instanceof Parkable) {
                ((Parkable) v).unpark();
            }
            vehicles.remove(v);
            return true;
        }
        return false;
    }

    public void sortVehicles() {
        Collections.sort(vehicles);
    }

    public void loadFromXml(String filePath) {
        try {
            File f = new File(filePath);
            if (!f.exists()) return;

            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(f);
            doc.getDocumentElement().normalize();

            NodeList nodeList = doc.getDocumentElement().getChildNodes();
            for (int i = 0; i < nodeList.getLength(); i++) {
                Node node = nodeList.item(i);
                if (node.getNodeType() == Node.ELEMENT_NODE) {
                    Element element = (Element) node;
                    String type = element.getTagName();
                    
                    NodeList nameNodes = element.getElementsByTagName("name");
                    if (nameNodes.getLength() == 0) continue;
                    String name = nameNodes.item(0).getTextContent();
                    
                    int fuelType = 0;
                    if (element.getElementsByTagName("fuelType").getLength() > 0) {
                        fuelType = Integer.parseInt(element.getElementsByTagName("fuelType").item(0).getTextContent());
                    }

                    Vehicle vehicle = null;
                    switch (type) {
                        case "car":
                            vehicle = new Car(name, fuelType);
                            break;
                        case "motorboat":
                            vehicle = new Motorboat(name, fuelType);
                            break;
                        case "bicycle":
                            vehicle = new Bicycle(name);
                            break;
                        case "scooter":
                            vehicle = new Scooter(name);
                            break;
                    }

                    if (vehicle != null) {
                        vehicles.add(vehicle);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void saveToXml(String filePath) {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.newDocument();

            Element rootElement = doc.createElement("vehicles");
            doc.appendChild(rootElement);

            for (Vehicle v : vehicles) {
                Element vehicleElem = null;
                if (v instanceof Car) vehicleElem = doc.createElement("car");
                else if (v instanceof Motorboat) vehicleElem = doc.createElement("motorboat");
                else if (v instanceof Bicycle) vehicleElem = doc.createElement("bicycle");
                else if (v instanceof Scooter) vehicleElem = doc.createElement("scooter");

                if (vehicleElem != null) {
                    Element nameElem = doc.createElement("name");
                    nameElem.appendChild(doc.createTextNode(v.getName()));
                    vehicleElem.appendChild(nameElem);

                    if (v instanceof CombustionVehicle) {
                        Element fuelElem = doc.createElement("fuelType");
                        fuelElem.appendChild(doc.createTextNode(String.valueOf(((CombustionVehicle) v).getSupportedFuelMask())));
                        vehicleElem.appendChild(fuelElem);
                    }

                    rootElement.appendChild(vehicleElem);
                }
            }

            TransformerFactory transformerFactory = TransformerFactory.newInstance();
            Transformer transformer = transformerFactory.newTransformer();
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            DOMSource source = new DOMSource(doc);
            StreamResult result = new StreamResult(new File(filePath));
            transformer.transform(source, result);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
